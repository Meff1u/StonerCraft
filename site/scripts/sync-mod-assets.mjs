// Copies mod files into the site before dev/build, so nothing is duplicated in git.
import { copyFileSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const site = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const repo = resolve(site, '..');

function write(to, content) {
    const target = resolve(site, to);
    mkdirSync(dirname(target), { recursive: true });
    writeFileSync(target, content);
}

function copy(from, to) {
    const target = resolve(site, to);
    mkdirSync(dirname(target), { recursive: true });
    copyFileSync(resolve(repo, from), target);
}

copy('src/main/resources/assets/stonercraft/icon.png', 'public/favicon.png');
copy('.github/logo.png', 'public/logo.png');

// CHANGELOG.md becomes a real page so it gets a table of contents and is searchable.
// The H1 and intro are replaced by the page title and a short description.
const changelog = readFileSync(resolve(repo, 'CHANGELOG.md'), 'utf8').replace(/\r\n/g, '\n');
const body = changelog.slice(changelog.indexOf('\n## '));

const pages = {
    'src/content/docs/changelog.md': {
        title: 'Changelog',
        description: 'Every StonerCraft version and what changed in it.',
        intro: 'Versions are written as `<mod version>+<Minecraft version>`. **Unreleased** lists what is already done but not in a downloadable version yet.',
    },
    'src/content/docs/pl/changelog.md': {
        title: 'Lista zmian',
        description: 'Wszystkie wersje StonerCraft i ich zmiany.',
        intro: 'Lista zmian jest prowadzona po angielsku. Wersje mają postać `<wersja moda>+<wersja Minecrafta>`. **Unreleased** to zmiany gotowe, ale jeszcze niewydane.',
    },
};

for (const [path, page] of Object.entries(pages)) {
    write(path, `---\ntitle: ${page.title}\ndescription: ${page.description}\neditUrl: false\n---\n\n<!-- Generated from CHANGELOG.md by scripts/sync-mod-assets.mjs. Do not edit. -->\n\n${page.intro}\n${body}`);
}
