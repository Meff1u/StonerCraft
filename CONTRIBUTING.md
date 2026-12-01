# Contributing to StonerCraft

Thanks for wanting to help. Bug reports, ideas and pull requests are all welcome.

## Bugs and ideas
Open an [issue](https://github.com/Meff1u/StonerCraft/issues/new/choose) and pick the matching form. Search the existing issues and check the [wiki](https://meff1u.github.io/StonerCraft/) first. For anything bigger than a small fix, please open an issue before writing code, so we can agree on the design.

## Setup
You need JDK 25.

| Command | What it does |
| --- | --- |
| `./gradlew build` | Builds the mod jar into `build/libs/` |
| `./gradlew runClient` | Starts the game with the mod and a few testing mods |
| `./gradlew vscode` | Generates VS Code launch configurations |
| `./gradlew runDatagen` | Regenerates the data files |
| `./gradlew genSources` | Decompiles Minecraft sources for reference |

Run `runDatagen` and `build` as separate commands.

## Data generation
Models, blockstates, loot tables, recipes, tags and the `en_us` and `pl_pl` language files come from datagen. Do not edit the JSON in `src/main/generated` by hand: change the provider in `src/client/java/net/meffiu/stonercraft/datagen`, run `runDatagen`, and commit the generated files together with your change.

The only hand-written models are the shared `template_*.json` files in `src/main/resources`.

## Code
- Common code goes in `src/main`, client-only code (rendering, screens, datagen) in `src/client`. Never put client code in the main initializer.
- Packages live under `net.meffiu.stonercraft` and are grouped by kind (`block`, `item`, `effect`, `power`, `compat.<mod>`, ...).
- Registration goes through the `Mod*` classes, each with an `initialize()` method.
- Identifiers and file names are English `snake_case`. Class names are `PascalCase` with a clear suffix (`HempCropBlock`, `BongItem`).
- Indent with 4 spaces.
- Comment sparingly, in English, to explain why. No commented-out code.
- Every text the player can see needs a translation key with an `en_us` entry. Add `pl_pl` too if you speak Polish, otherwise leave it to the maintainer.
- Ask before adding a dependency.
- Keep changes small enough to check in game, and say how you checked them.

## Commits
[Conventional Commits](https://www.conventionalcommits.org/): `feat`, `fix`, `refactor`, `chore`, `docs`, `style`, `build`, `perf` or `test`, with an optional scope such as `(crop)`, `(items)`, `(worldgen)`, `(effects)` or `(build)`. Lowercase, imperative, no trailing period, about 72 characters at most. One logical change per commit.

## Changelog
[CHANGELOG.md](CHANGELOG.md) is written for players and follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). A `feat` or `fix` that players can notice adds a line under `[Unreleased]` in the same commit. Refactors, build and documentation changes do not.

## Branches and versions
`main` targets the latest stable Minecraft version, and new features start there. Older Minecraft versions live on branches named after them and receive changes by cherry-pick. Please leave the `version` in `gradle.properties` alone.

## Website
The [website and wiki](https://meff1u.github.io/StonerCraft/) live in `site/` (Astro Starlight) and are published to GitHub Pages on every push to `main`. You need Node.js 24.

```
cd site
npm ci
npm run dev
```

- English pages are in `site/src/content/docs`, Polish ones in `site/src/content/docs/pl` with the same file names. An English page is enough for a pull request; Polish is added by the maintainer.
- Import components in pages through the `@components/` alias, not a relative path, so a translated copy of the page still builds.
- Recipes, item names, icons, versions and the changelog are read from the mod at build time. Use the `Recipe` and `ItemIcon` components instead of copying numbers or pictures into a page.
- Do not edit `site/src/content/docs/changelog.md`: it is generated from `CHANGELOG.md`.

## Translations
English is the source language, and English and Polish are maintained with the code. Other languages will be collected through Crowdin, which is not set up yet, so please do not open pull requests that add language files.

## License
By contributing you agree that your work is released under the [MIT License](LICENSE).
