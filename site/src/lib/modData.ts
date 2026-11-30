// Build-time access to the mod itself: generated data, textures, versions and GitHub releases.
// Everything the wiki shows about recipes, names and versions comes from here, never from copied numbers.
import { execFileSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { renderBlockColumn, renderItemIcon } from './icons';

export const REPO_URL = 'https://github.com/Meff1u/StonerCraft';
const RELEASES_API = 'https://api.github.com/repos/Meff1u/StonerCraft/releases?per_page=100';

// npm scripts run from site/, so the mod repository is one level up.
const REPO = resolve(process.cwd(), '..');
const GENERATED = resolve(REPO, 'src/main/generated');
const PUBLIC = resolve(process.cwd(), 'public');

export type Lang = 'en' | 'pl';

export function langOf(locals: App.Locals): Lang {
    return locals.starlightRoute.lang === 'pl' ? 'pl' : 'en';
}

// --- Names ---

const langFiles: Partial<Record<Lang, Record<string, string>>> = {};

function langFile(lang: Lang): Record<string, string> {
    return (langFiles[lang] ??= JSON.parse(
        readFileSync(resolve(GENERATED, `assets/stonercraft/lang/${lang === 'pl' ? 'pl_pl' : 'en_us'}.json`), 'utf8'),
    ));
}

// Only the vanilla items and tags our recipes use; extend when a recipe needs a new one.
const VANILLA_NAMES: Record<string, [en: string, pl: string]> = {
    'minecraft:amethyst_shard': ['Amethyst Shard', 'Odłamek ametystu'],
    'minecraft:bone_meal': ['Bone Meal', 'Mączka kostna'],
    'minecraft:brush': ['Brush', 'Pędzel'],
    'minecraft:bucket': ['Bucket', 'Wiadro'],
    'minecraft:charcoal': ['Charcoal', 'Węgiel drzewny'],
    'minecraft:comparator': ['Redstone Comparator', 'Komparator redstone'],
    'minecraft:copper_ingot': ['Copper Ingot', 'Sztabka miedzi'],
    'minecraft:diamond': ['Diamond', 'Diament'],
    'minecraft:dirt': ['Dirt', 'Ziemia'],
    'minecraft:dried_kelp': ['Dried Kelp', 'Suszony wodorost'],
    'minecraft:emerald': ['Emerald', 'Szmaragd'],
    'minecraft:farmland': ['Farmland', 'Pole uprawne'],
    'minecraft:glass': ['Glass', 'Szkło'],
    'minecraft:glass_pane': ['Glass Pane', 'Szyba'],
    'minecraft:glowstone': ['Glowstone', 'Jasnogłaz'],
    'minecraft:glowstone_dust': ['Glowstone Dust', 'Jasnopył'],
    'minecraft:gold_ingot': ['Gold Ingot', 'Sztabka złota'],
    'minecraft:iron_ingot': ['Iron Ingot', 'Sztabka żelaza'],
    'minecraft:iron_nugget': ['Iron Nugget', 'Bryłka żelaza'],
    'minecraft:paper': ['Paper', 'Papier'],
    'minecraft:redstone': ['Redstone Dust', 'Sproszkowany redstone'],
    'minecraft:stick': ['Stick', 'Patyk'],
    'minecraft:string': ['String', 'Nić'],
    'minecraft:terracotta': ['Terracotta', 'Terakota'],
    '#minecraft:wooden_slabs': ['Any Wooden Slab', 'Dowolna drewniana płyta'],
};

export function itemName(id: string, lang: Lang): string {
    const vanilla = VANILLA_NAMES[id];
    if (vanilla) return vanilla[lang === 'pl' ? 1 : 0];
    const [ns, path] = id.split(':');
    const names = langFile(lang);
    return names[`item.${ns}.${path}`] ?? names[`block.${ns}.${path}`] ?? id;
}

// --- Icons ---

/** Blocks without an item, pictured in one of their states. */
const BLOCK_ICON_STATES: Record<string, Record<string, string>> = {
    'stonercraft:hemp_plant': { age: '7', strain: 'plains' },
};

/**
 * Mod items are rendered from their item models (see icons.ts), in the strain's look when given. Vanilla items use icons from
 * public/icons/minecraft/<path>.png. Returns null when there is no icon yet, so the slot shows a text fallback.
 */
export async function iconSrc(id: string, strain?: string): Promise<string | null> {
    const [ns, path] = id.replace(/^#/, '').split(':');
    if (BLOCK_ICON_STATES[id]) return renderBlockColumn(id, { ...BLOCK_ICON_STATES[id], ...(strain ? { strain } : {}) });
    if (ns === 'stonercraft') return renderItemIcon(id, strain);
    if (existsSync(resolve(PUBLIC, `icons/${ns}/${path}.png`))) {
        return `${import.meta.env.BASE_URL.replace(/\/$/, '')}/icons/${ns}/${path}.png`;
    }
    return null;
}

// --- Recipes ---

export interface Recipe {
    shapeless: boolean;
    /** Nine slots, row by row; null = empty. */
    grid: (string | null)[];
    result: { id: string; count: number };
}

export function recipe(id: string): Recipe {
    const file = resolve(GENERATED, `data/stonercraft/recipe/${id}.json`);
    if (!existsSync(file)) throw new Error(`Unknown recipe: ${id}`);
    const json = JSON.parse(readFileSync(file, 'utf8'));
    const grid: (string | null)[] = Array(9).fill(null);
    const ingredient = (value: string | string[]) => (Array.isArray(value) ? value[0] : value);

    if (json.type === 'minecraft:crafting_shaped') {
        (json.pattern as string[]).forEach((row, y) =>
            [...row].forEach((key, x) => {
                if (key !== ' ') grid[y * 3 + x] = ingredient(json.key[key]);
            }),
        );
    } else if (json.type === 'minecraft:crafting_shapeless') {
        (json.ingredients as (string | string[])[]).forEach((value, i) => (grid[i] = ingredient(value)));
    } else {
        throw new Error(`Unsupported recipe type ${json.type} in ${id}`);
    }
    return {
        shapeless: json.type === 'minecraft:crafting_shapeless',
        grid,
        result: { id: json.result.id, count: json.result.count ?? 1 },
    };
}

// --- Versions ---

export interface VersionInfo {
    mod: string;
    minecraft: string;
    loader: string;
    fabricApi: string;
}

function parseProperties(text: string): VersionInfo {
    const props = Object.fromEntries(
        text
            .split(/\r?\n/)
            .filter((line) => line.includes('=') && !line.trimStart().startsWith('#'))
            .map((line) => [line.slice(0, line.indexOf('=')).trim(), line.slice(line.indexOf('=') + 1).trim()]),
    );
    return {
        mod: props.version,
        minecraft: props.minecraft_version,
        loader: props.loader_version,
        fabricApi: props.fabric_api_version,
    };
}

/** Versions on the current checkout of main, used for the requirements. */
export function currentVersions(): VersionInfo {
    return parseProperties(readFileSync(resolve(REPO, 'gradle.properties'), 'utf8'));
}

function git(...args: string[]): string {
    return execFileSync('git', args, { cwd: REPO, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] });
}

/** Every tagged version, newest first, with the versions it was built against at that tag. */
export function taggedVersions(): (VersionInfo & { tag: string })[] {
    try {
        return git('tag', '--list', 'v*', '--sort=-creatordate')
            .split('\n')
            .filter(Boolean)
            .map((tag) => ({ tag, ...parseProperties(git('show', `${tag}:gradle.properties`)) }));
    } catch {
        return [];
    }
}

// --- GitHub releases ---

export interface Release {
    tag: string;
    name: string;
    url: string;
    date: string;
    prerelease: boolean;
    jar: { name: string; url: string; size: number } | null;
}

let releasesCache: Promise<Release[]> | undefined;

/** Published releases, newest first. An unreachable API gives an empty list instead of a failed build. */
export function releases(): Promise<Release[]> {
    return (releasesCache ??= fetchReleases());
}

async function fetchReleases(): Promise<Release[]> {
    try {
        const headers: Record<string, string> = { Accept: 'application/vnd.github+json' };
        if (process.env.GITHUB_TOKEN) headers.Authorization = `Bearer ${process.env.GITHUB_TOKEN}`;
        const response = await fetch(RELEASES_API, { headers });
        if (!response.ok) throw new Error(`GitHub API ${response.status}`);
        const data = (await response.json()) as any[];
        return data
            .filter((release) => !release.draft)
            .map((release) => {
                const jar = (release.assets as any[]).find(
                    (asset) => asset.name.endsWith('.jar') && !asset.name.includes('-sources'),
                );
                return {
                    tag: release.tag_name,
                    name: release.name || release.tag_name,
                    url: release.html_url,
                    date: (release.published_at ?? release.created_at).slice(0, 10),
                    prerelease: release.prerelease,
                    jar: jar ? { name: jar.name, url: jar.browser_download_url, size: jar.size } : null,
                };
            });
    } catch (error) {
        console.warn(`[modData] GitHub releases unavailable: ${(error as Error).message}`);
        return [];
    }
}
