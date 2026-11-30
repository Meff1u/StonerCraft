// Reads single files out of the Minecraft client jar (a zip) that scripts/fetch-minecraft.mjs downloads.
// Only what the jar needs is supported: no ZIP64, entries stored or deflated.
import { existsSync, readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { inflateRawSync } from 'node:zlib';
import { currentVersions } from './modData';

interface Entry {
    method: number;
    compressedSize: number;
    headerOffset: number;
}

const END_OF_DIRECTORY = 0x06054b50;

let jar: { data: Buffer; entries: Map<string, Entry> } | null | undefined;

function openJar() {
    const file = resolve(process.cwd(), `.cache/minecraft/client-${currentVersions().minecraft}.jar`);
    if (!existsSync(file)) return null;
    const data = readFileSync(file);

    // The record closing the zip says where the list of entries starts; a comment may follow it.
    let end = data.length - 22;
    while (end >= 0 && data.readUInt32LE(end) !== END_OF_DIRECTORY) end--;
    if (end < 0) throw new Error(`Not a zip file: ${file}`);

    const entries = new Map<string, Entry>();
    const count = data.readUInt16LE(end + 10);
    let offset = data.readUInt32LE(end + 16);
    for (let i = 0; i < count; i++) {
        const nameLength = data.readUInt16LE(offset + 28);
        entries.set(data.toString('utf8', offset + 46, offset + 46 + nameLength), {
            method: data.readUInt16LE(offset + 10),
            compressedSize: data.readUInt32LE(offset + 20),
            headerOffset: data.readUInt32LE(offset + 42),
        });
        offset += 46 + nameLength + data.readUInt16LE(offset + 30) + data.readUInt16LE(offset + 32);
    }
    return { data, entries };
}

/** A file from the client jar, or null when it has no such file or the jar was not downloaded. */
export function readVanilla(path: string): Buffer | null {
    jar ??= openJar();
    const entry = jar?.entries.get(path);
    if (!jar || !entry) return null;
    const { data } = jar;
    const start = entry.headerOffset + 30 + data.readUInt16LE(entry.headerOffset + 26) + data.readUInt16LE(entry.headerOffset + 28);
    const content = data.subarray(start, start + entry.compressedSize);
    return entry.method === 0 ? content : inflateRawSync(content);
}
