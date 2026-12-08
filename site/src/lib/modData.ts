// Build-time access to the mod itself: generated data, textures, versions and GitHub releases.
// Everything the wiki shows about recipes, names and versions comes from here, never from copied numbers.
import { execFileSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { renderBlockColumn, renderItemIcon } from './icons';

export const REPO_URL = 'https://github.com/Meff1u/StonerCraft';
export const CURSEFORGE_URL = 'https://www.curseforge.com/minecraft/mc-mods/meffius-stonercraft';
const RELEASES_API = 'https://api.github.com/repos/Meff1u/StonerCraft/releases?per_page=100';

// npm scripts run from site/, so the mod repository is one level up.
const REPO = resolve(process.cwd(), '..');
const GENERATED = resolve(REPO, 'src/main/generated');

// --- Names ---

let langFile: Record<string, string> | undefined;

function modNames(): Record<string, string> {
    return (langFile ??= JSON.parse(readFileSync(resolve(GENERATED, 'assets/stonercraft/lang/en_us.json'), 'utf8')));
}

// Only the vanilla items and tags our recipes use; extend when a recipe needs a new one.
const VANILLA_NAMES: Record<string, string> = {
    'minecraft:amethyst_shard': 'Amethyst Shard',
    'minecraft:blaze_powder': 'Blaze Powder',
    'minecraft:bone_meal': 'Bone Meal',
    'minecraft:brush': 'Brush',
    'minecraft:bucket': 'Bucket',
    'minecraft:charcoal': 'Charcoal',
    'minecraft:cocoa_beans': 'Cocoa Beans',
    'minecraft:comparator': 'Redstone Comparator',
    'minecraft:copper_ingot': 'Copper Ingot',
    'minecraft:diamond': 'Diamond',
    'minecraft:dirt': 'Dirt',
    'minecraft:dried_kelp': 'Dried Kelp',
    'minecraft:emerald': 'Emerald',
    'minecraft:farmland': 'Farmland',
    'minecraft:flint_and_steel': 'Flint and Steel',
    'minecraft:glass': 'Glass',
    'minecraft:glass_pane': 'Glass Pane',
    'minecraft:glowstone': 'Glowstone',
    'minecraft:glowstone_dust': 'Glowstone Dust',
    'minecraft:gold_ingot': 'Gold Ingot',
    'minecraft:iron_ingot': 'Iron Ingot',
    'minecraft:iron_nugget': 'Iron Nugget',
    'minecraft:paper': 'Paper',
    'minecraft:redstone': 'Redstone Dust',
    'minecraft:stick': 'Stick',
    'minecraft:white_stained_glass': 'White Stained Glass',
    'minecraft:light_gray_stained_glass': 'Light Gray Stained Glass',
    'minecraft:gray_stained_glass': 'Gray Stained Glass',
    'minecraft:black_stained_glass': 'Black Stained Glass',
    'minecraft:brown_stained_glass': 'Brown Stained Glass',
    'minecraft:red_stained_glass': 'Red Stained Glass',
    'minecraft:orange_stained_glass': 'Orange Stained Glass',
    'minecraft:yellow_stained_glass': 'Yellow Stained Glass',
    'minecraft:lime_stained_glass': 'Lime Stained Glass',
    'minecraft:green_stained_glass': 'Green Stained Glass',
    'minecraft:cyan_stained_glass': 'Cyan Stained Glass',
    'minecraft:light_blue_stained_glass': 'Light Blue Stained Glass',
    'minecraft:blue_stained_glass': 'Blue Stained Glass',
    'minecraft:purple_stained_glass': 'Purple Stained Glass',
    'minecraft:magenta_stained_glass': 'Magenta Stained Glass',
    'minecraft:pink_stained_glass': 'Pink Stained Glass',
    'minecraft:string': 'String',
    'minecraft:sugar': 'Sugar',
    'minecraft:terracotta': 'Terracotta',
    'minecraft:wheat': 'Wheat',
    '#minecraft:wooden_slabs': 'Any Wooden Slab',
    '#minecraft:eggs': 'Any Egg',
};

/** Title and description of a StonerCraft advancement, straight from the mod's English strings. */
export function advancementText(id: string): { title: string; description: string } {
    const names = modNames();
    const title = names[`advancements.stonercraft.${id}.title`];
    const description = names[`advancements.stonercraft.${id}.description`];
    if (!title || !description) throw new Error(`No strings for advancement stonercraft:${id}`);
    return { title, description };
}

export function itemName(id: string): string {
    const vanilla = VANILLA_NAMES[id];
    if (vanilla) return vanilla;
    const [ns, path] = id.split(':');
    const names = modNames();
    return names[`item.${ns}.${path}`] ?? names[`block.${ns}.${path}`] ?? id;
}

// --- Icons ---

/** Blocks without an item, pictured in one of their states. */
const BLOCK_ICON_STATES: Record<string, Record<string, string>> = {
    'stonercraft:hemp_plant': { age: '7', strain: 'plains' },
};

/** Item shown for a tag: the first one the game cycles through. */
const TAG_ICONS: Record<string, string> = {
    '#minecraft:wooden_slabs': 'minecraft:oak_slab',
    '#minecraft:eggs': 'minecraft:egg',
};

/**
 * Items are rendered from their item models (see icons.ts), in the strain's look when given.
 * Returns null when there is no model to draw, so the slot shows a text fallback.
 */
export async function iconSrc(id: string, strain?: string): Promise<string | null> {
    if (BLOCK_ICON_STATES[id]) return renderBlockColumn(id, { ...BLOCK_ICON_STATES[id], ...(strain ? { strain } : {}) });
    return renderItemIcon(TAG_ICONS[id] ?? id, strain);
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

    // hemp_food is the mod's shapeless recipe that carries the strain over; a transmute (the lighter refill)
    // is an item plus a material
    const transmute = json.type === 'minecraft:crafting_transmute';
    const shapeless = json.type === 'minecraft:crafting_shapeless' || json.type === 'stonercraft:hemp_food' || transmute;

    if (json.type === 'minecraft:crafting_shaped') {
        (json.pattern as string[]).forEach((row, y) =>
            [...row].forEach((key, x) => {
                if (key !== ' ') grid[y * 3 + x] = ingredient(json.key[key]);
            }),
        );
    } else if (transmute) {
        grid[0] = ingredient(json.input);
        grid[1] = ingredient(json.material);
    } else if (shapeless) {
        (json.ingredients as (string | string[])[]).forEach((value, i) => (grid[i] = ingredient(value)));
    } else {
        throw new Error(`Unsupported recipe type ${json.type} in ${id}`);
    }
    return {
        shapeless,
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
        // GitHub orders by tagged commit date, not by publication, so sort explicitly to get the newest first.
        const published = (release: any): string => release.published_at ?? release.created_at;
        return data
            .filter((release) => !release.draft)
            .sort((a, b) => published(b).localeCompare(published(a)))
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
