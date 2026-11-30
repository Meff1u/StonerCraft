// Downloads the official Minecraft client jar, which the site reads vanilla item icons from.
// The jar stays in .cache/ (never committed): Mojang's files are not ours to put in the repository.
import { createHash } from 'node:crypto';
import { existsSync, mkdirSync, readFileSync, renameSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const VERSION_MANIFEST = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json';

const site = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const properties = readFileSync(resolve(site, '../gradle.properties'), 'utf8');
const version = properties.match(/^minecraft_version=(.+)$/m)?.[1].trim();
if (!version) throw new Error('No minecraft_version in gradle.properties');

// Same path as in src/lib/vanillaJar.ts.
const target = resolve(site, `.cache/minecraft/client-${version}.jar`);

async function get(url) {
    const response = await fetch(url);
    if (!response.ok) throw new Error(`${response.status} for ${url}`);
    return response;
}

async function download() {
    const manifest = await (await get(VERSION_MANIFEST)).json();
    const entry = manifest.versions.find((candidate) => candidate.id === version);
    if (!entry) throw new Error(`Minecraft ${version} is not in the version manifest`);
    const { client } = (await (await get(entry.url)).json()).downloads;

    const jar = Buffer.from(await (await get(client.url)).arrayBuffer());
    if (createHash('sha1').update(jar).digest('hex') !== client.sha1) throw new Error('Client jar checksum mismatch');

    // Written under another name first, so an interrupted run never leaves a broken jar behind.
    mkdirSync(dirname(target), { recursive: true });
    writeFileSync(`${target}.part`, jar);
    renameSync(`${target}.part`, target);
    console.log(`[minecraft] Downloaded the ${version} client jar`);
}

if (!existsSync(target)) {
    try {
        await download();
    } catch (error) {
        // A published site must not lose its icons; local work without network can go on with text instead.
        if (process.env.CI) throw error;
        console.warn(`[minecraft] No client jar, vanilla icons show as text: ${error.message}`);
    }
}
