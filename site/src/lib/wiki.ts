// Wiki data: where things come from and what they are used for, computed from the mod at build time.
// Sources: generated data (recipes, block loot, trades, worldgen) and the datagen export in
// src/main/generated/wiki/ (ModWikiDataProvider: processes, biomes, chest loot, hemp stats).
// Anything this file cannot describe fails the build, so the wiki never shows new data wrong.
import { getCollection } from 'astro:content';
import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import { relative, resolve, sep } from 'node:path';

const REPO = resolve(process.cwd(), '..');
const GENERATED = resolve(REPO, 'src/main/generated');
const DATA = resolve(GENERATED, 'data');
const ASSETS = resolve(GENERATED, 'assets/stonercraft');

const readJson = (file: string) => JSON.parse(readFileSync(file, 'utf8'));
const asArray = <T>(value: T | T[] | undefined): T[] => (value === undefined ? [] : Array.isArray(value) ? value : [value]);

function filesIn(dir: string): string[] {
    if (!existsSync(dir)) return [];
    return readdirSync(dir).flatMap((name) => {
        const path = resolve(dir, name);
        return statSync(path).isDirectory() ? filesIn(path) : name.endsWith('.json') ? [path] : [];
    });
}

/** "data/<ns>/<kind>/a/b.json" → "<ns>:a/b" */
function idOf(file: string, kind: string): string {
    const parts = relative(DATA, file).split(sep);
    const kindParts = kind.split('/');
    return `${parts[0]}:${parts.slice(1 + kindParts.length).join('/').replace(/\.json$/, '')}`;
}

// --- Translations ---

let langFile: Record<string, string> | undefined;

export function modLang(): Record<string, string> {
    return (langFile ??= readJson(resolve(ASSETS, 'lang/en_us.json')));
}

/** A mod translation with Minecraft's %s / %1$s / %% formatting. */
export function translate(key: string, args: (string | number)[] = []): string {
    const pattern = modLang()[key];
    if (pattern === undefined) throw new Error(`[wiki] Missing translation ${key}`);
    let next = 0;
    return pattern.replace(/%(?:(\d+)\$)?([s%d])/g, (_, index, type) => {
        if (type === '%') return '%';
        const value = args[index ? Number(index) - 1 : next++];
        return value === undefined ? '' : String(value);
    });
}

/** A number without floating point noise. */
export const formatNumber = (value: number) =>
    value.toLocaleString('en-US', { maximumFractionDigits: 2 });

/** Real time of a number of game ticks, as the JEI plugin writes it ("6 min 40 s"). */
export function duration(ticks: number): string {
    if (ticks < 1200) return translate('jei.stonercraft.time.seconds', [formatNumber(Math.round(ticks / 2) / 10)]);
    if (ticks % 1200 === 0) return translate('jei.stonercraft.time.minutes', [ticks / 1200]);
    return translate('jei.stonercraft.time.minutes_seconds', [Math.floor(ticks / 1200), Math.floor((ticks % 1200) / 20)]);
}

// --- Export from datagen (ModWikiDataProvider) ---

export interface Stack {
    id: string;
    min?: number;
    max?: number;
    cured?: boolean;
    hybrid?: boolean;
}

export interface Note {
    key: string;
    args: string[];
}

export interface Process {
    type: 'drying' | 'curing' | 'growing' | 'rolling' | 'brushing' | 'crossing' | 'smoking' | 'cooking';
    titleKey?: string;
    stations: string[];
    inputs: Stack[];
    outputs: Stack[];
    time?: number;
    energyPerTick: number;
    notes: Note[];
    bestQuality?: string;
    strainYieldBonus?: boolean;
    /** Brushing takes any one of the inputs, the others take all of them. */
    anyInput?: boolean;
    puffs?: number;
    energyPerPuff?: number;
    /** The bong takes hits, each as strong as several joint puffs. */
    hits?: number;
    puffsPerHit?: number;
}

export interface HempStage {
    name: string;
    age: number;
    nameKey: string;
    points: number;
    height: number;
    double: boolean;
    flowering: boolean;
    blooming: boolean;
    fertilizer?: string;
}

/** The numbers that set strains apart; a hybrid has the average of its parents. */
export interface StrainTraits {
    growthSpeed: number;
    floweringSpeed: number;
    /** Flowers added to a ripe harvest; a fraction is the chance of one more. */
    flowerBonus: number;
    effectDuration: number;
    harshness: number;
    paranoia: number;
}

export interface HempStrainInfo extends StrainTraits {
    name: string;
    nameKey: string;
    effect: string;
    /** Growth points per stage, in stage order. */
    stagePoints: number[];
}

/** A hybrid by mother and father; looks follow the mother. */
export interface HempCross extends StrainTraits {
    mother: string;
    father: string;
    nameKey: string;
    stagePoints: number[];
}

export interface HempData {
    stages: HempStage[];
    strains: HempStrainInfo[];
    crosses: HempCross[];
    qualities: { name: string; nameKey: string }[];
    harvest: Record<string, number>;
    pollen: { perPlant: number; brushTicks: number };
}

const exportCache = new Map<string, unknown>();

function exported<T>(name: string): T {
    if (!exportCache.has(name)) {
        const file = resolve(GENERATED, `wiki/${name}.json`);
        if (!existsSync(file)) throw new Error(`[wiki] ${file} is missing: run ./gradlew runDatagen`);
        exportCache.set(name, readJson(file));
    }
    return exportCache.get(name) as T;
}

export const processes = () => exported<Process[]>('processes');
export const hemp = () => exported<HempData>('hemp');

export function strainInfo(name: string): HempStrainInfo {
    const strain = hemp().strains.find((s) => s.name === name);
    if (!strain) throw new Error(`[wiki] Unknown strain ${name}`);
    return strain;
}

export const strainName = (name: string) => translate(strainInfo(name).nameKey);

/** Flowers of a ripe harvest with the given strain bonus, before fertilizers and equipment, e.g. "1.5-3.5". */
export function flowerRange(bonus: number): string {
    const { flowersMin, flowersMax, minRipeFlowers } = hemp().harvest;
    return `${formatNumber(Math.max(minRipeFlowers, flowersMin + bonus))}-${formatNumber(flowersMax + bonus)}`;
}

/** Points of one flowering stage and of the whole growth. */
export function growthPoints(stagePoints: number[]): { flowering: number; total: number } {
    return {
        flowering: stagePoints[hemp().stages.findIndex((s) => s.flowering)],
        total: stagePoints.reduce((sum, points) => sum + points, 0),
    };
}

// --- Smoking and effects ---

export interface EffectInfo {
    id: string;
    nameKey: string;
    color: string;
    /** Absent for the effects that do not come from one strain. */
    strain?: string;
    harmful: boolean;
    levels: number;
    /** Attribute modifiers as the game's AttributeModifier.Operation ids; one amount per level. */
    modifiers: { attribute: string; operation: number; amounts: number[] }[];
}

export interface SmokingData {
    puff: { ticks: number; premiumTicks: number; maxTicks: number; curedDurationMultiplier: number };
    qualities: { name: string; nameKey: string; maxLevel: number; fatherMaxLevel: number; fatherDurationMultiplier: number; coughChance: number }[];
    curedCoughMultiplier: number;
    cough: Record<string, number>;
    nirvana: Record<string, number>;
    badTrip: Record<string, number>;
    dryMouth: Record<string, number>;
    edibles: {
        onsetTicks: number;
        maxTicks: number;
        premiumDurationMultiplier: number;
        level1Points: number;
        level2Points: number;
        level3Points: number;
        cookie: Record<string, number>;
        brownie: Record<string, number>;
    };
    rolling: Record<string, number>;
    joint: Record<string, number>;
    bong: Record<string, number>;
    vaporizer: Record<string, number>;
    lighter: Record<string, number>;
    visuals: Record<string, number>;
    extras: { mellowExhaustionReduction: number; munchiesSaturationBonus: number; couchLockHeal: number; couchLockHealTicks: number[] };
    effects: EffectInfo[];
}

export const smoking = () => exported<SmokingData>('smoking');

export function effectInfo(id: string): EffectInfo {
    const effect = smoking().effects.find((e) => e.id === id);
    if (!effect) throw new Error(`[wiki] Unknown effect ${id}`);
    return effect;
}

/** The effect's inventory icon as a data URI. */
export function effectIcon(id: string): string {
    const [ns, path] = id.split(':');
    const file = resolve(REPO, `src/main/resources/assets/${ns}/textures/mob_effect/${path}.png`);
    return `data:image/png;base64,${readFileSync(file).toString('base64')}`;
}

// Attribute names and modifier lines as the game's own en_us writes them (attribute.*)
const ATTRIBUTE_NAMES: Record<string, string> = {
    'attribute.name.armor': 'Armor',
    'attribute.name.attack_damage': 'Attack Damage',
    'attribute.name.block_break_speed': 'Block Break Speed',
    'attribute.name.gravity': 'Gravity',
    'attribute.name.jump_strength': 'Jump Strength',
    'attribute.name.knockback_resistance': 'Knockback Resistance',
    'attribute.name.luck': 'Luck',
    'attribute.name.movement_speed': 'Speed',
    'attribute.name.safe_fall_distance': 'Safe Fall Distance',
};

/** A modifier line as the inventory tooltip shows it, e.g. "+20% Speed" (attribute.modifier.* in the game). */
export function modifierLine(attribute: string, operation: number, amount: number): string {
    const percent = operation !== 0;
    const value = formatNumber(Math.abs(percent ? amount * 100 : amount));
    return `${amount < 0 ? '-' : '+'}${value}${percent ? '%' : ''} ${named(ATTRIBUTE_NAMES, attribute, 'attribute')}`;
}

// --- Equipment ---

export interface EquipmentData {
    quality: Record<string, number>;
    fertilizer: Record<string, number>;
    growPot: Record<string, number>;
    wateringCan: Record<string, number>;
    power: Record<string, number>;
    lamps: { id: string; width: number; height: number; energyPerTick: number }[];
    ledPanel: Record<string, number>;
    growbox: {
        speed: number;
        waterLevels: number;
        bucketLevels: number;
        ticksPerLevel: number;
        sourceRefillTicks: number;
        energyPerTick: number;
        bonusFlowers: number;
        outputSlots: number;
        times: { strain: string; nameKey: string; time: number; fertilizedTime: number }[];
    };
    dryingRack: Record<string, number>;
    curingJar: Record<string, number>;
    electricDryer: Record<string, number>;
    climateCabinet: Record<string, number>;
    charger: Record<string, number>;
    cookingPot: Record<string, number>;
}

export const equipment = () => exported<EquipmentData>('equipment');

// --- Recipes ---

export interface RecipeRef {
    id: string;
    result: string;
    ingredients: string[];
}

let recipeCache: RecipeRef[] | undefined;

export function allRecipes(): RecipeRef[] {
    return (recipeCache ??= filesIn(resolve(DATA, 'stonercraft/recipe')).map((file) => {
        const json = readJson(file);
        const ingredients = Object.values(json.key ?? {}).concat(json.ingredients ?? []).flatMap((value) => asArray(value as string));
        return { id: idOf(file, 'recipe').split(':')[1], result: json.result.id, ingredients: [...new Set(ingredients)] };
    }));
}

// --- Block loot ---

export type Condition =
    | { kind: 'shears' }
    /** The previous alternative's conditions failed, e.g. "without shears". */
    | { kind: 'not'; of: Condition[] }
    | { kind: 'stage'; age: number }
    | { kind: 'harvest'; part: 'seeds' | 'flowers' };

export interface Drop {
    block: string;
    item: string;
    min: number;
    max: number;
    conditions: Condition[];
}

// Table modifiers that do not change what drops: the strain is copied from the block, explosions destroy some.
const NEUTRAL_MODIFIERS = new Set(['minecraft:set_components', 'minecraft:explosion_decay', 'minecraft:copy_components']);

function describeCondition(condition: any, block: string): Condition[] {
    if (condition === 'minecraft:tool/can_shear') return [{ kind: 'shears' }];
    // Explosions destroying some drops are not worth a line
    if (condition?.type === 'minecraft:survives_explosion') return [];
    if (condition?.type === 'minecraft:all_of') return condition.terms.flatMap((term: any) => describeCondition(term, block));
    if (condition?.type === 'minecraft:match_block') {
        return Object.entries(condition.state ?? {}).flatMap(([key, value]): Condition[] => {
            if (key === 'half' && value === 'lower') return []; // the upper half never drops anything itself
            if (key === 'age') return [{ kind: 'stage', age: Number(value) }];
            throw new Error(`[wiki] Unknown block state condition ${key}=${value} in loot of ${block}`);
        });
    }
    throw new Error(`[wiki] Unknown loot condition ${JSON.stringify(condition)} in loot of ${block}`);
}

function describeModifiers(modifiers: any, block: string): { conditions: Condition[]; count?: [number, number] } {
    const conditions: Condition[] = [];
    let count: [number, number] | undefined;
    for (const modifier of asArray(modifiers)) {
        if (modifier.type === 'minecraft:set_count') {
            const value = modifier.count;
            count = typeof value === 'number' ? [value, value] : [value.min, value.max];
            if (value.type && value.type !== 'minecraft:uniform') throw new Error(`[wiki] Unknown count ${value.type} in loot of ${block}`);
        } else if (modifier.type === 'stonercraft:hemp_harvest') {
            conditions.push({ kind: 'harvest', part: modifier.part });
        } else if (!NEUTRAL_MODIFIERS.has(modifier.type)) {
            throw new Error(`[wiki] Unknown loot function ${modifier.type} in loot of ${block}`);
        }
    }
    return { conditions, count };
}

function walkEntry(entry: any, block: string, inherited: Condition[], out: Drop[]) {
    const own = [...inherited, ...asArray(entry.condition).flatMap((c) => describeCondition(c, block))];
    switch (entry.type) {
        case 'minecraft:item': {
            const { conditions, count } = describeModifiers(entry.modifier, block);
            out.push({ block, item: entry.name, min: count?.[0] ?? 1, max: count?.[1] ?? 1, conditions: [...own, ...conditions] });
            return;
        }
        case 'minecraft:group':
            entry.children.forEach((child: any) => walkEntry(child, block, own, out));
            return;
        case 'minecraft:alternatives': {
            // A child is only tried when the ones before it failed their conditions.
            entry.children.forEach((child: any, index: number) => {
                const previous = index > 0 ? asArray(entry.children[index - 1].condition).flatMap((c) => describeCondition(c, block)) : [];
                const after: Condition[] = previous.length ? [{ kind: 'not', of: previous }] : [];
                walkEntry(child, block, [...own, ...after], out);
            });
            return;
        }
        default:
            throw new Error(`[wiki] Unknown loot entry ${entry.type} in loot of ${block}`);
    }
}

let dropCache: Drop[] | undefined;

export function allDrops(): Drop[] {
    if (dropCache) return dropCache;
    dropCache = [];
    for (const file of filesIn(resolve(DATA, 'stonercraft/loot_table/blocks'))) {
        const block = `stonercraft:${idOf(file, 'loot_table/blocks').split(':')[1]}`;
        const json = readJson(file);
        describeModifiers(json.modifier, block); // only checks that table modifiers are known
        for (const pool of json.pools ?? []) {
            const poolConditions = asArray(pool.condition).flatMap((c) => describeCondition(c, block));
            const poolModifiers = describeModifiers(pool.modifier, block).conditions;
            const drops: Drop[] = [];
            pool.entries.forEach((entry: any) => walkEntry(entry, block, poolConditions, drops));
            // A pool-wide harvest function applies to each entry
            drops.forEach((drop) => drop.conditions.push(...poolModifiers));
            dropCache.push(...drops);
        }
    }
    return dropCache;
}

export const dropsOf = (block: string) => allDrops().filter((drop) => drop.block === block);

// --- Worldgen ---

export interface WildPlacement {
    block: string;
    strain: string;
    feature: string;
    biomes: string[];
    /** One patch in about this many chunks. */
    rarity: number;
    patch: [number, number];
}

export function worldgen(): WildPlacement[] {
    return exported<{ strain: string; feature: string; biomes: string[] }[]>('worldgen').map((placement) => {
        const [ns, path] = placement.feature.split(':');
        const placed = readJson(resolve(DATA, ns, 'worldgen/placed_feature', `${path}.json`));
        const feature = readJson(resolve(DATA, placed.feature.split(':')[0], 'worldgen/feature', `${placed.feature.split(':')[1]}.json`));
        const rarity = placed.placement.find((p: any) => p.type === 'minecraft:rarity_filter')?.chance ?? 1;
        const count = placed.placement.find((p: any) => p.type === 'minecraft:count')?.count ?? 1;
        const patch: [number, number] = typeof count === 'number' ? [count, count] : [count.min_inclusive, count.max_inclusive];
        return { ...placement, block: feature.to_place.id, rarity, patch };
    });
}

// --- Trades ---

export interface Trade {
    /** "wandering_trader" or a profession such as "farmer". */
    trader: string;
    /** Profession level 1-5, absent for the wandering trader. */
    level?: number;
    wants: { id: string; count: number };
    gives: { id: string; count: number; strain?: string };
    maxUses: number;
    /** Biomes where the trader does not offer it. */
    notIn: string[];
}

let tradeCache: Trade[] | undefined;

export function allTrades(): Trade[] {
    if (tradeCache) return tradeCache;
    // Who offers a trade: profession level tags (farmer/level_2) or trade sets (wandering_trader/...)
    const offeredBy = new Map<string, { trader: string; level?: number }>();
    for (const file of filesIn(resolve(DATA))) {
        const rel = relative(DATA, file).split(sep);
        if (rel[1] === 'tags' && rel[2] === 'villager_trade') {
            const level = Number(rel[4]?.match(/^level_(\d)\.json$/)?.[1]);
            for (const id of readJson(file).values) offeredBy.set(id, { trader: rel[3], level: level || undefined });
        } else if (rel[1] === 'trade_set') {
            for (const id of readJson(file).trades) offeredBy.set(id, { trader: rel[2] });
        }
    }
    tradeCache = filesIn(resolve(DATA, 'stonercraft/villager_trade')).map((file) => {
        const id = idOf(file, 'villager_trade');
        const json = readJson(file);
        const who = offeredBy.get(id);
        if (!who) throw new Error(`[wiki] Trade ${id} is not in any trade set or profession tag`);
        // The server config toggle in front of every offer does not change what the wiki shows
        const terms = json.merchant_predicate?.type === 'minecraft:all_of' ? json.merchant_predicate.terms : asArray(json.merchant_predicate);
        const rest = terms.filter((term: any) => term?.type !== 'stonercraft:config_option');
        if (rest.length > 1) throw new Error(`[wiki] Unknown merchant predicate in trade ${id}`);
        const predicate = rest[0];
        let notIn: string[] = [];
        if (predicate) {
            if (predicate.type !== 'minecraft:inverted' || predicate.term?.type !== 'minecraft:location_check') {
                throw new Error(`[wiki] Unknown merchant predicate in trade ${id}`);
            }
            notIn = asArray(predicate.term.predicate.biomes);
        }
        return {
            ...who,
            wants: { id: json.wants.id, count: json.wants.count ?? 1 },
            gives: { id: json.gives.id, count: json.gives.count ?? 1, strain: json.gives.components?.['stonercraft:hemp_strain'] },
            maxUses: json.max_uses,
            notIn,
        };
    });
    return tradeCache;
}

// --- Chest loot ---

export interface ChestPool {
    tables: string[];
    chance: number;
    entries: (Stack & { weight: number })[];
}

export const chestLoot = () => exported<ChestPool[]>('chest_loot');

// --- Obtaining and usage ---

const strainOrder = (strain?: string) => (strain ? hemp().strains.findIndex((s) => s.name === strain) : -1);

export interface Obtaining {
    recipes: RecipeRef[];
    drops: Drop[];
    wild: WildPlacement[];
    trades: Trade[];
    chests: { tables: string[]; chance: number; entry: Stack & { weight: number }; totalWeight: number }[];
    processes: Process[];
}

export function obtaining(id: string): Obtaining {
    return {
        recipes: allRecipes().filter((recipe) => recipe.result === id),
        // A block dropping itself is on its page under drops, not a way to get it
        drops: allDrops().filter((drop) => drop.item === id && drop.block !== id),
        wild: worldgen().filter((placement) => placement.block === id),
        trades: allTrades()
            .filter((trade) => trade.gives.id === id)
            .sort((a, b) => strainOrder(a.gives.strain) - strainOrder(b.gives.strain)),
        chests: chestLoot().flatMap((pool) => {
            const totalWeight = pool.entries.reduce((sum, entry) => sum + entry.weight, 0);
            return pool.entries
                .filter((entry) => entry.id === id)
                .map((entry) => ({ tables: pool.tables, chance: pool.chance, entry, totalWeight }));
        }),
        // Seeds in, seeds out (growing, crossing) is a use of the item, shown under usage only
        processes: processes().filter((process) =>
            process.outputs.some((output) => output.id === id) && !process.inputs.some((input) => input.id === id)),
    };
}

export interface Usage {
    recipes: RecipeRef[];
    processes: Process[];
    /** Processes this block or item carries out. */
    stationFor: Process[];
}

export function usage(id: string): Usage {
    return {
        recipes: allRecipes().filter((recipe) => recipe.ingredients.includes(id)),
        processes: processes().filter((process) => process.inputs.some((input) => input.id === id)),
        stationFor: processes().filter((process) => process.stations.includes(id)),
    };
}

// --- Item kinds and variants ---

export function hasItemModel(id: string): boolean {
    const [ns, path] = id.split(':');
    return ns === 'stonercraft' && existsSync(resolve(ASSETS, `items/${path}.json`));
}

export function isBlock(id: string): boolean {
    const [ns, path] = id.split(':');
    return ns === 'stonercraft' && existsSync(resolve(ASSETS, `blockstates/${path}.json`));
}

/** Strains an item or block looks different in: its item model selects on hemp_strain, or its blockstate has a strain property. */
export function strainVariants(id: string): string[] {
    const [ns, path] = id.split(':');
    if (ns !== 'stonercraft') return [];
    const itemFile = resolve(ASSETS, `items/${path}.json`);
    if (existsSync(itemFile)) {
        const model = readJson(itemFile).model;
        if (model.type === 'minecraft:select' && model.component === 'stonercraft:hemp_strain') {
            return model.cases.map((c: any) => c.when);
        }
        return [];
    }
    const stateFile = resolve(ASSETS, `blockstates/${path}.json`);
    if (existsSync(stateFile)) {
        const strains = Object.keys(readJson(stateFile).variants ?? {}).flatMap((key) => key.match(/strain=(\w+)/)?.[1] ?? []);
        return [...new Set(strains)];
    }
    return [];
}

// The sixteen dye colours, in the order the game's creative menu lists them
const DYE_COLORS = [
    'white', 'light_gray', 'gray', 'black', 'brown', 'red', 'orange', 'yellow',
    'lime', 'green', 'cyan', 'light_blue', 'blue', 'purple', 'magenta', 'pink',
];

/** The dyed versions of a block (<color>_<name>), which share its wiki page. */
export function colorVariants(id: string): string[] {
    const [ns, path] = id.split(':');
    if (ns !== 'stonercraft') return [];
    return DYE_COLORS.filter((color) => existsSync(resolve(ASSETS, `blockstates/${color}_${path}.json`)))
        .map((color) => `${ns}:${color}_${path}`);
}

// --- Names of vanilla things the wiki mentions ---

// Names as the game's own en_us translation writes them (biome.minecraft.*, merchant.level.*)
const BIOME_NAMES: Record<string, string> = {
    'minecraft:plains': 'Plains',
    'minecraft:sunflower_plains': 'Sunflower Plains',
    'minecraft:forest': 'Forest',
    'minecraft:birch_forest': 'Birch Forest',
    'minecraft:flower_forest': 'Flower Forest',
    'minecraft:river': 'River',
    'minecraft:meadow': 'Meadow',
    'minecraft:cherry_grove': 'Cherry Grove',
    'minecraft:windswept_hills': 'Windswept Hills',
    'minecraft:savanna': 'Savanna',
    'minecraft:savanna_plateau': 'Savanna Plateau',
    'minecraft:windswept_savanna': 'Windswept Savanna',
    'minecraft:jungle': 'Jungle',
    'minecraft:sparse_jungle': 'Sparse Jungle',
    'minecraft:bamboo_jungle': 'Bamboo Jungle',
};

const CHEST_NAMES: Record<string, string> = {
    'minecraft:chests/village/village_plains_house': 'Plains village house',
    'minecraft:chests/village/village_savanna_house': 'Savanna village house',
    'minecraft:chests/village/village_taiga_house': 'Taiga village house',
    'minecraft:chests/village/village_snowy_house': 'Snowy village house',
    'minecraft:chests/village/village_desert_house': 'Desert village house',
    'minecraft:chests/shipwreck_supply': 'Shipwreck supply chest',
    'minecraft:chests/jungle_temple': 'Jungle temple',
};

const TRADER_NAMES: Record<string, string> = {
    wandering_trader: 'Wandering Trader',
    farmer: 'Farmer',
};

const LEVEL_NAMES: string[] = [
    'Novice',
    'Apprentice',
    'Journeyman',
    'Expert',
    'Master',
];

function named(table: Record<string, string>, id: string, what: string): string {
    const name = table[id];
    if (!name) throw new Error(`[wiki] No ${what} name for ${id}: add it in site/src/lib/wiki.ts`);
    return name;
}

export const biomeName = (id: string) => named(BIOME_NAMES, id, 'biome');

/** The biome's page on the Minecraft Wiki, named after its English name (variants redirect to their main biome). */
export const biomeUrl = (id: string) => `https://minecraft.wiki/w/${named(BIOME_NAMES, id, 'biome').replace(/ /g, '_')}`;
export const chestName = (id: string) => named(CHEST_NAMES, id, 'chest');

export function traderName(trade: Pick<Trade, 'trader' | 'level'>): string {
    const name = named(TRADER_NAMES, trade.trader, 'trader');
    if (!trade.level) return name;
    return `${name} (${LEVEL_NAMES[trade.level - 1]})`;
}

// --- Pages ---

let pageCache: Promise<Map<string, string>> | undefined;

/**
 * URL of the wiki page about a block, item or effect (or "strain:<name>", "hybrids"),
 * or null while it has no page.
 */
export async function pageFor(id: string): Promise<string | null> {
    pageCache ??= getCollection('docs').then((entries) => {
        const pages = new Map<string, string>();
        for (const entry of entries) {
            const data = entry.data as { item?: string; variants?: string[]; effect?: string; strain?: string; hybrids?: boolean };
            const strain = data.strain && `strain:${data.strain}`;
            const colors = data.item ? colorVariants(data.item) : [];
            for (const id of [data.item, ...colors, ...(data.variants ?? []), data.effect, strain, data.hybrids && 'hybrids']) {
                if (id) pages.set(id, entry.id);
            }
        }
        return pages;
    });
    const slug = (await pageCache).get(id);
    if (!slug) return null;
    const base = import.meta.env.BASE_URL.replace(/\/$/, '');
    return `${base}/${slug}/`;
}
