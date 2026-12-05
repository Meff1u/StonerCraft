<p align="center">
  <img src=".github/logo.png" width="618" alt="StonerCraft">
</p>

Grow hemp from wild seeds to premium harvest: strains, crossbreeding, drying, curing, grow equipment, and effects worth feeling.

StonerCraft is a Fabric mod that leans towards realism where it adds depth, while staying relaxed to play.

**[Website and wiki](https://meff1u.github.io/StonerCraft/)**: guides, recipes, versions and the changelog.

**Download** from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/meffius-stonercraft) or [GitHub Releases](https://github.com/Meff1u/StonerCraft/releases). StonerCraft is in beta: back up your world before adding or updating it.

<p align="center">
  <img src=".github/images/indoor_2.jpg" alt="A greenhouse with grow pots, curing jars and drying racks">
</p>

## Features

**Wild hemp and strains**
- Wild hemp grows in the world, with four strains tied to biome groups: Plains Gold, Highland Kush, Savanna Sun and Jungle Haze.
- Each strain has its own look, traits and effect.
- The wandering trader sells seeds.

**Growing**
- Hemp grows through several stages and becomes two blocks tall.
- Light and water matter, and how well you look after a plant decides its quality: Common, Fine or Premium.
- Brush pollen from a flowering plant and cross strains into 12 hybrids.

**Equipment**
- Grow Pot, Watering Can, Grow Fertilizer and Bloom Fertilizer. Fertilizers can also be bought from farmers or found in some chests.
- Copper, Iron and Golden Grow Lamps, the LED Grow Panel and the Growbox. Better equipment gives better and faster results.
- Electric equipment runs on a redstone signal or on energy (E) from other mods.
- Machines show their state at a glance: fans spin while they work, the charger's coil glows and the cooking pot bubbles.

**Drying and curing**
- Dry flowers on the Drying Rack or in the Electric Dryer.
- Cure them in a Curing Jar for a smoother smoke, or let the Climate Cabinet dry and cure in one go.

**Smoking and effects**
- Roll joints by hand, carry a Bong around and smoke it from your hand, or load the battery-powered Vaporizer and charge it on a Charger.
- Smoking is animated in first and third person: you light up, raise it to your mouth, exhale and cough, and other players see it too. Joints, bongs and the vaporizer are 3D in your hand, with their own smoke and vapour.
- Every strain has its own effect, with screen visuals that follow the vanilla accessibility sliders.
- Munchies, of course.

## Screenshots
<p align="center">
  <img src=".github/images/field.jpg" width="49%" alt="Four hemp strains growing side by side">
  <img src=".github/images/outdoor.jpg" width="49%" alt="A camp with a cooking pot over the campfire and drying racks">
  <img src=".github/images/indoor_3.jpg" width="49%" alt="A basement grow with growboxes, climate cabinets and electric dryers">
  <img src=".github/images/automation.jpg" width="49%" alt="A growbox fed by item, water and energy pipes">
  <img src=".github/images/kitchen_2.jpg" width="49%" alt="The hemp kitchen">
  <img src=".github/images/smoking.jpg" width="49%" alt="Sharing a joint by the campfire">
  <img src=".github/images/bongs_2.jpg" width="49%" alt="Bongs in every glass colour">
  <img src=".github/images/wild.jpg" width="49%" alt="Wild hemp in the highlands">
</p>

More on the [website](https://meff1u.github.io/StonerCraft/#gallery).

## Requirements
- Minecraft 26.3 (Java 25)
- [Fabric Loader](https://fabricmc.net/use/) 0.20.1+
- [Fabric API](https://modrinth.com/mod/fabric-api)

[Team Reborn Energy](https://github.com/TechReborn/Energy), [Cloth Config API](https://modrinth.com/mod/cloth-config) and [Player Animation Library](https://github.com/PlayerAnimationLibrary/PlayerAnimationLibrary) are bundled with the mod, there is nothing extra to install.

## Compatibility
All optional:
- [Mod Menu](https://modrinth.com/mod/modmenu): opens the settings screen. Without it, edit `config/stonercraft-client.json` and `config/stonercraft-server.json` by hand.
- [Jade](https://modrinth.com/mod/jade): growth, care, drying and power info on the blocks you look at. Hold the details key (Shift) for more.
- [JEI](https://modrinth.com/mod/jei): drying, curing, growing, rolling, cooking and pollen recipes, plus info pages.
- [Cooking for Blockheads](https://modrinth.com/mod/cooking-for-blockheads): hemp cookies and brownies can be made at the Cooking Table.
- Mods that provide E can power the electric equipment, and item and fluid pipes can feed the machines.

## Languages
English and Polish are maintained in the mod. Other languages are translated by the community on [Crowdin](https://crowdin.com/project/stonercraft).

## Wiki, changelog and bug reports
- [Wiki](https://meff1u.github.io/StonerCraft/)
- [Changelog](CHANGELOG.md)
- [Issues](https://github.com/Meff1u/StonerCraft/issues)

## Building
Requires JDK 25.

```
./gradlew build
```

The mod jar ends up in `build/libs/`. See [CONTRIBUTING.md](CONTRIBUTING.md) if you want to help.

## License
[MIT](LICENSE)
