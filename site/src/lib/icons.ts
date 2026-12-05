// Item icons rendered at build time from item models and textures: the mod's own, and vanilla ones from the client jar.
// Flat items use their layer0 texture; block items with elements get a small isometric render,
// so icons always match the game without committing pictures of them.
import { existsSync, readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import sharp from 'sharp';
import { readVanilla } from './vanillaJar';

const REPO = resolve(process.cwd(), '..');
const ROOTS = ['src/main/generated/assets', 'src/main/resources/assets'].map((root) => resolve(REPO, root));

/** Output size of an isometric icon; a full block fills it exactly. */
const SIZE = 32;
/** Face brightness as in the game's GUI lighting. */
const SHADE: Record<Face, number> = { up: 1, down: 0.5, north: 0.8, south: 0.8, east: 0.6, west: 0.6 };
/** Samples per texel along each axis, so no output pixel is left between texels. */
const SAMPLES = 4;

type Face = 'up' | 'down' | 'north' | 'south' | 'east' | 'west';
type Vec3 = [number, number, number];

interface ModelFace {
    uv?: [number, number, number, number];
    texture: string;
    rotation?: number;
}

interface Element {
    from: Vec3;
    to: Vec3;
    rotation?: { origin: Vec3; axis: 'x' | 'y' | 'z'; angle: number };
    faces: Partial<Record<Face, ModelFace>>;
}

interface Model {
    textures: Record<string, string>;
    elements?: Element[];
}

interface Texture {
    width: number;
    height: number;
    data: Buffer;
}

/** The mod's file when it has one (also its additions to the minecraft namespace), else the game's. */
function readAsset(id: string, folder: string, extension: string): Buffer | null {
    const [ns, path] = id.includes(':') ? id.split(':') : ['minecraft', id];
    for (const root of ROOTS) {
        const file = resolve(root, ns, folder, `${path}${extension}`);
        if (existsSync(file)) return readFileSync(file);
    }
    return ns === 'minecraft' ? readVanilla(`assets/${ns}/${folder}/${path}${extension}`) : null;
}

/** Follows the parent chain, merging textures; code-made parents (builtin/generated) end it. */
function loadModel(id: string): Model {
    const file = readAsset(id, 'models', '.json');
    if (!file) return { textures: {} };
    const json = JSON.parse(file.toString('utf8'));
    const parent = json.parent ? loadModel(json.parent) : { textures: {} };
    // A texture is an id or, with render options such as force_translucent, an object holding it.
    const textures = Object.fromEntries(
        Object.entries(json.textures ?? {}).map(([key, value]: [string, any]) => [key, value.sprite ?? value]),
    );
    return {
        textures: { ...parent.textures, ...textures },
        elements: json.elements ?? parent.elements,
    };
}

function resolveTexture(model: Model, ref: string): string | null {
    let value = ref;
    for (let depth = 0; value.startsWith('#') && depth < 8; depth++) value = model.textures[value.slice(1)];
    return value && !value.startsWith('#') ? value : null;
}

const textureCache = new Map<string, Promise<Texture | null>>();

function loadTexture(id: string): Promise<Texture | null> {
    let cached = textureCache.get(id);
    if (!cached) {
        const file = readAsset(id, 'textures', '.png');
        cached = file
            ? sharp(file)
                  .ensureAlpha()
                  .raw()
                  .toBuffer({ resolveWithObject: true })
                  // Animated textures stack their frames top to bottom: keep the first (square) one
                  .then(({ data, info }) => {
                      const height = Math.min(info.height, info.width);
                      return { width: info.width, height, data: data.subarray(0, info.width * height * 4) };
                  })
            : Promise.resolve(null);
        textureCache.set(id, cached);
    }
    return cached;
}

interface ItemModelRef {
    model: string;
    /** Per layer colour multiplier as 0xAARRGGBB; non-constant tints (custom model data) use their white default. */
    tints: number[];
}

/** The item model an item renders with; strain-dependent items use the strain's case, by default the first (plains). */
function itemModelRef(id: string, strain?: string): ItemModelRef | null {
    const file = readAsset(id, 'items', '.json');
    if (!file) return null;
    const model = restModel(JSON.parse(file.toString('utf8')).model, strain);
    if (!model?.model) return null;
    const tints = (model.tints ?? []).map((tint: { type: string; value?: number }) =>
        tint.type === 'minecraft:constant' && typeof tint.value === 'number' ? tint.value : -1,
    );
    return { model: model.model, tints };
}

/**
 * Switches resolve to the look an item has in the inventory at rest: the GUI case of a display_context select,
 * the strain's case (or the fallback) of other selects, the fullest state of a range_dispatch (a charged battery),
 * the false branch of a condition (not in use, no component). Undefined when that look is empty.
 */
function restModel(model: any, strain?: string): any {
    while (model && model.type !== 'minecraft:model') {
        const gui = model.property === 'minecraft:display_context'
            && model.cases?.find((c: { when: string | string[] }) => [c.when].flat().includes('gui'));
        const match = strain && model.cases?.find((c: { when: string }) => c.when === strain);
        model = (gui || match)?.model ?? (model.cases ? model.fallback ?? model.cases[0]?.model : undefined)
            ?? model.entries?.at(-1)?.model ?? model.on_false ?? model.fallback;
    }
    return model;
}

/** Flat item: its layers (layer0, layer1, ...) drawn over each other, each multiplied by its tint. */
async function renderLayers(model: Model, tints: number[]): Promise<Buffer | null> {
    let out: Buffer | null = null;
    let size = 16;
    for (let layer = 0; model.textures[`layer${layer}`]; layer++) {
        const texture = await loadTexture(resolveTexture(model, `#layer${layer}`) ?? model.textures[`layer${layer}`]);
        if (!texture) continue;
        if (!out) {
            size = texture.width;
            out = Buffer.alloc(size * size * 4);
        }
        const tint = tints[layer] ?? -1;
        const factor = [(tint >> 16) & 255, (tint >> 8) & 255, tint & 255].map((c) => c / 255);
        for (let i = 0; i < size * size; i++) {
            const a = texture.data[i * 4 + 3] / 255;
            if (a === 0) continue;
            const below = out[i * 4 + 3] / 255;
            const outAlpha = a + below * (1 - a);
            for (let c = 0; c < 3; c++) {
                const color = texture.data[i * 4 + c] * factor[c];
                out[i * 4 + c] = Math.round((color * a + out[i * 4 + c] * below * (1 - a)) / outAlpha);
            }
            out[i * 4 + 3] = Math.round(outAlpha * 255);
        }
    }
    return out && sharp(out, { raw: { width: size, height: size, channels: 4 } }).png().toBuffer();
}

/** Point on a face for texture coordinates s, t in 0..1 (u and v directions as the game maps them). */
function facePoint(face: Face, from: Vec3, to: Vec3, s: number, t: number): Vec3 {
    const [x1, y1, z1] = from;
    const [x2, y2, z2] = to;
    const lerp = (a: number, b: number, k: number) => a + (b - a) * k;
    switch (face) {
        case 'up':
            return [lerp(x1, x2, s), y2, lerp(z1, z2, t)];
        case 'down':
            return [lerp(x1, x2, s), y1, lerp(z2, z1, t)];
        case 'north':
            return [lerp(x2, x1, s), lerp(y2, y1, t), z1];
        case 'south':
            return [lerp(x1, x2, s), lerp(y2, y1, t), z2];
        case 'east':
            return [x2, lerp(y2, y1, t), lerp(z2, z1, s)];
        case 'west':
            return [x1, lerp(y2, y1, t), lerp(z1, z2, s)];
    }
}

function defaultUv(face: Face, [x1, y1, z1]: Vec3, [x2, y2, z2]: Vec3): [number, number, number, number] {
    switch (face) {
        case 'up':
            return [x1, z1, x2, z2];
        case 'down':
            return [x1, 16 - z2, x2, 16 - z1];
        case 'north':
            return [16 - x2, 16 - y2, 16 - x1, 16 - y1];
        case 'south':
            return [x1, 16 - y2, x2, 16 - y1];
        case 'east':
            return [16 - z2, 16 - y2, 16 - z1, 16 - y1];
        case 'west':
            return [z1, 16 - y2, z2, 16 - y1];
    }
}

function rotatePoint(point: Vec3, rotation: Element['rotation']): Vec3 {
    if (!rotation || !rotation.angle) return point;
    const angle = (rotation.angle * Math.PI) / 180;
    const [cos, sin] = [Math.cos(angle), Math.sin(angle)];
    const [ox, oy, oz] = rotation.origin;
    const [x, y, z] = [point[0] - ox, point[1] - oy, point[2] - oz];
    switch (rotation.axis) {
        case 'x':
            return [x + ox, y * cos - z * sin + oy, y * sin + z * cos + oz];
        case 'y':
            return [x * cos + z * sin + ox, y + oy, -x * sin + z * cos + oz];
        case 'z':
            return [x * cos - y * sin + ox, x * sin + y * cos + oy, z + oz];
    }
}

/** Isometric view from the north-east, like the game's inventory: top, north face left, east face right. */
function project([x, y, z]: Vec3): [sx: number, sy: number, depth: number] {
    const scale = SIZE / 32;
    return [(x + z) * scale, ((x - z) * 0.5 - y + 24) * scale, x - z + y];
}

type Projection = (point: Vec3) => [sx: number, sy: number, depth: number];

/** The isometric projection shrunk and centred so that models bigger than a block (a bed) still fit the icon. */
function fittedProjection(elements: Element[]): Projection {
    const points = elements.flatMap(({ from, to, rotation }) =>
        [0, 1, 2, 3, 4, 5, 6, 7].map((corner) =>
            project(rotatePoint([corner & 1 ? to[0] : from[0], corner & 2 ? to[1] : from[1], corner & 4 ? to[2] : from[2]], rotation)),
        ),
    );
    const [minX, maxX] = [Math.min(...points.map((p) => p[0])), Math.max(...points.map((p) => p[0]))];
    const [minY, maxY] = [Math.min(...points.map((p) => p[1])), Math.max(...points.map((p) => p[1]))];
    const scale = Math.min(1, SIZE / (maxX - minX), SIZE / (maxY - minY));
    if (scale === 1) return project;
    const [offsetX, offsetY] = [(SIZE - (maxX - minX) * scale) / 2, (SIZE - (maxY - minY) * scale) / 2];
    return (point) => {
        const [sx, sy, d] = project(point);
        return [(sx - minX) * scale + offsetX, (sy - minY) * scale + offsetY, d];
    };
}

async function renderElements(model: Model, projection: Projection = project): Promise<Buffer | null> {
    const pixels = Buffer.alloc(SIZE * SIZE * 4);
    const depth = new Float32Array(SIZE * SIZE).fill(-Infinity);
    const translucent: { index: number; depth: number; surface: string; rgba: number[] }[] = [];

    for (const [elementIndex, element] of (model.elements ?? []).entries()) {
        for (const [face, data] of Object.entries(element.faces) as [Face, ModelFace][]) {
            const textureId = resolveTexture(model, data.texture);
            const texture = textureId && (await loadTexture(textureId));
            if (!texture) continue;
            const [u1, v1, u2, v2] = data.uv ?? defaultUv(face, element.from, element.to);
            const texels = Math.max(1, Math.ceil(Math.max(Math.abs(u2 - u1), Math.abs(v2 - v1)) * (texture.width / 16)));
            const steps = texels * SAMPLES;

            for (let i = 0; i < steps; i++) {
                for (let j = 0; j < steps; j++) {
                    const s = (i + 0.5) / steps;
                    const t = (j + 0.5) / steps;
                    // Face UV rotation turns the texture on the face.
                    let [ts, tt] = [s, t];
                    for (let r = (data.rotation ?? 0) / 90; r > 0; r--) [ts, tt] = [tt, 1 - ts];
                    const tu = Math.floor(((u1 + (u2 - u1) * ts) / 16) * texture.width);
                    const tv = Math.floor(((v1 + (v2 - v1) * tt) / 16) * texture.width);
                    const px = Math.min(texture.width - 1, Math.max(0, tu));
                    const py = Math.min(texture.height - 1, Math.max(0, tv));
                    const offset = (py * texture.width + px) * 4;
                    const alpha = texture.data[offset + 3];
                    if (alpha === 0) continue;

                    const [sx, sy, d] = projection(rotatePoint(facePoint(face, element.from, element.to, s, t), element.rotation));
                    const [ix, iy] = [Math.floor(sx), Math.floor(sy)];
                    if (ix < 0 || iy < 0 || ix >= SIZE || iy >= SIZE) continue;
                    const index = iy * SIZE + ix;
                    const shade = SHADE[face];
                    const rgba = [0, 1, 2].map((c) => Math.round(texture.data[offset + c] * shade)).concat(alpha);

                    if (alpha < 255) {
                        translucent.push({ index, depth: d, surface: `${elementIndex}:${face}`, rgba });
                    } else if (d > depth[index]) {
                        depth[index] = d;
                        pixels.set(rgba, index * 4);
                    }
                }
            }
        }
    }

    // Glass and water: blend back to front over the opaque parts they are in front of.
    const seen = new Set<string>();
    translucent
        .filter(({ index, depth: d }) => d > depth[index])
        .sort((a, b) => a.depth - b.depth)
        .forEach(({ index, surface, rgba }) => {
            // One sample per pixel and face, otherwise supersampling would stack the same glass.
            const key = `${index}:${surface}`;
            if (seen.has(key)) return;
            seen.add(key);
            const a = rgba[3] / 255;
            const base = index * 4;
            const below = pixels[base + 3] / 255;
            const outAlpha = a + below * (1 - a);
            for (let c = 0; c < 3; c++) {
                pixels[base + c] = Math.round((rgba[c] * a + pixels[base + c] * below * (1 - a)) / outAlpha);
            }
            pixels[base + 3] = Math.round(outAlpha * 255);
        });

    if (!pixels.some((value, i) => i % 4 === 3 && value > 0)) return null;
    return sharp(pixels, { raw: { width: SIZE, height: SIZE, channels: 4 } }).png().toBuffer();
}

/**
 * An item drawn as several block models side by side (vanilla beds: head and foot) or stacked (a bong
 * and what is in it), as one model whose elements are moved by each part's translation, or null for any other item.
 */
function compositeModel(id: string): Model | null {
    const file = readAsset(id, 'items', '.json');
    const root = file && JSON.parse(file.toString('utf8')).model;
    if (root?.type !== 'minecraft:composite') return null;
    const elements: Element[] = [];
    // Parts that switch (a carried bong's water and bowl) take their look at rest; an empty look adds nothing
    for (const entry of root.models) {
        const part = restModel(entry);
        if (!part?.model) continue;
        const model = loadModel(part.model);
        const [dx, dy, dz] = (part.transformation?.translation ?? [0, 0, 0]).map((blocks: number) => blocks * 16);
        const move = ([x, y, z]: Vec3): Vec3 => [x + dx, y + dy, z + dz];
        // Texture references are resolved per part, so each element keeps its own model's textures
        for (const element of model.elements ?? []) {
            elements.push({
                ...element,
                from: move(element.from),
                to: move(element.to),
                rotation: element.rotation && { ...element.rotation, origin: move(element.rotation.origin) },
                faces: Object.fromEntries(
                    Object.entries(element.faces).map(([face, data]) => [face, { ...data, texture: resolveTexture(model, data.texture) ?? data.texture }]),
                ),
            });
        }
    }
    return { textures: {}, elements };
}

const iconCache = new Map<string, Promise<string | null>>();

/** PNG data URI of an item icon, or null when the item has no model we can draw. */
export function renderItemIcon(id: string, strain?: string): Promise<string | null> {
    const key = `${id}|${strain ?? ''}`;
    let cached = iconCache.get(key);
    if (!cached) {
        cached = (async () => {
            const composite = compositeModel(id);
            if (composite) {
                const png = await renderElements(composite, fittedProjection(composite.elements ?? []));
                return png ? `data:image/png;base64,${png.toString('base64')}` : null;
            }
            const ref = itemModelRef(id, strain);
            if (!ref) {
                // A block without an item (potted wild hemp): its model as placed, fitted to the icon
                // Plains by default, like item icons; blocks without a strain take their first variant
                const modelId = variantModel(id, { strain: strain ?? 'plains' }) ?? variantModel(id, {});
                const model = modelId && loadModel(modelId);
                if (!model || !model.elements) return null;
                const png = await renderElements(model, fittedProjection(model.elements));
                return png ? `data:image/png;base64,${png.toString('base64')}` : null;
            }
            const model = loadModel(ref.model);
            let png: Buffer | null = null;
            if (model.textures.layer0) {
                png = await renderLayers(model, ref.tints);
            } else if (model.elements) {
                png = await renderElements(model);
            }
            return png ? `data:image/png;base64,${png.toString('base64')}` : null;
        })();
        iconCache.set(key, cached);
    }
    return cached;
}

// --- Plants as they stand in the world ---

/** Model of the blockstate variant whose properties include all of the given ones. */
function variantModel(blockId: string, props: Record<string, string>): string | null {
    const file = readAsset(blockId, 'blockstates', '.json');
    if (!file) return null;
    const variants: Record<string, { model: string } | { model: string }[]> = JSON.parse(file.toString('utf8')).variants ?? {};
    for (const [key, value] of Object.entries(variants)) {
        const state = Object.fromEntries(key.split(',').map((pair) => pair.split('=')));
        if (Object.entries(props).every(([name, wanted]) => state[name] === wanted)) {
            return (Array.isArray(value) ? value[0] : value).model;
        }
    }
    return null;
}

const columnCache = new Map<string, Promise<string | null>>();

/**
 * A cross-model plant drawn flat as it stands: the lower half's texture, with the upper half's above it
 * when the upper half has its own model. Always 16x32, so stages line up in a table.
 */
export function renderBlockColumn(blockId: string, props: Record<string, string>): Promise<string | null> {
    const key = `${blockId}|${JSON.stringify(props)}`;
    let cached = columnCache.get(key);
    if (!cached) {
        cached = (async () => {
            const lowerModel = variantModel(blockId, { ...props, half: 'lower' }) ?? variantModel(blockId, props);
            if (!lowerModel) return null;
            const upperModel = variantModel(blockId, { ...props, half: 'upper' });
            const textureOf = (modelId: string) => {
                const model = loadModel(modelId);
                const ref = model.textures.cross ?? model.textures.layer0;
                return ref ? readAsset(resolveTexture(model, ref) ?? ref, 'textures', '.png') : null;
            };
            const lower = textureOf(lowerModel);
            if (!lower) return null;
            const layers = [{ input: lower, top: 16, left: 0 }];
            const upper = upperModel && upperModel !== lowerModel ? textureOf(upperModel) : null;
            if (upper) layers.push({ input: upper, top: 0, left: 0 });
            const png = await sharp({ create: { width: 16, height: 32, channels: 4, background: { r: 0, g: 0, b: 0, alpha: 0 } } })
                .composite(layers)
                .png()
                .toBuffer();
            return `data:image/png;base64,${png.toString('base64')}`;
        })();
        columnCache.set(key, cached);
    }
    return cached;
}
