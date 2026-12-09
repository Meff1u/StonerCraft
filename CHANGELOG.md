# Changelog

All notable changes to StonerCraft are listed here. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versions are written as `<mod version>+<Minecraft version>`.

## [Unreleased]

## [1.0.0+26.4] - 2026-12-09

The same mod as 1.0.0+26.3, now for Minecraft 26.4.

### Changed
- Updated to Minecraft 26.4. The bundled Cloth Config API and Player Animation Library are updated too.

## [1.0.0+26.3] - 2026-12-08

The first stable release. Worlds from the betas keep working; from now on, anything that would break a world or a save comes only with a new major version.

### Added
- A petrol lighter, made from flint and steel and two iron ingots. It lights joints, bongs and fires like flint and steel, but it never breaks: it holds petrol for 128 lightings, and blaze powder in a crafting grid fills it up again. To light a joint, hold the lighter in your other hand and hold use: you flick the lid open, strike the wheel and hold the flame to the tip. Lighting a cold bong bowl with it, you hold the flame over the bowl. A new advancement, Classy, is waiting for your first joint lit with it.

### Changed
- The watering can is a 3D can in your hand, with the water level showing in its opening. To water, hold use: you tip the can and a stream of drops arcs from the spout to where you look, one pour every half second. Keep holding and look along a row of pots or beds to water them all; only the dry ones use water.
- Loading the vaporizer from your other hand now takes a moment: hold use to pull off the mouthpiece, drop the flower in and put the mouthpiece back on. Let go early and you keep the flower; keep holding and the first puff follows. Dropping a flower onto it in the inventory still loads it at once.

## [1.0.0-beta.16+26.3] - 2026-12-06

### Changed
- Redrew the growing gear. The grow pot's soil is clearly dry, damp or wet, the watering can shows how much water is left, and fertilizer bags carry a bold colour for their kind. Grow lamps glow a warm orange under the shade, unlike the purple LED panel, which has new full-spectrum diodes. The growbox gets corner posts, a mirror-foil ceiling and an exhaust fan that spins while it has power; watering it with the can splashes the soil.
- Redrew the drying, storage and power gear. The drying rack is oak with proper grain, and the curing jar has thick glass, a turned wooden lid and a paper label. The electric dryer is a steel cabinet with an exhaust fan on the back that spins while it dries. The climate cabinet is a cedar humidor with brass fittings and a hygrometer on the front. The charger's copper coil glows and its light pulses while it charges.
- Redrew the kitchen. The cooking pot is cast iron with oak handles, the milk bubbles while it cooks and finished butter has a sheen. Hemp butter, cookies and brownies keep their shapes in the new colours.
- Redrew the effect icons in the new palette. Coughing is now a puff of smoke and Munchies a bitten cookie, both easier to read at a glance. The Bad Trip Guy is a smokier silhouette whose arms and legs fade into the mist, and the StonerCraft advancement tab has its own background of dark soil with fallen hemp leaves.

### Fixed
- The vaporizer no longer puffs out vapour while you inhale; it only shows when you breathe out.

## [1.0.0-beta.15+26.3] - 2026-12-05

### Changed
- Retouched hemp plants, wild hemp and flowers. Dried buds are now a matte olive-brown that is easy to tell apart from fresh ones, seeds are larger with a marbled shell, and pollen comes in a small corked vial.
- Redrew the smoking gear. Rolling papers come in a kraft booklet, and the joint is a slimmer cone. Joints and the vaporizer are held as small 3D models in hand. A lit joint's ember glows, flares while you take a puff and burns the joint shorter with every puff. Bong water ripples and a lit bowl glows. The vaporizer shows its chamber (empty, loaded or dirty), glows while in use and has a battery light (green, amber, red).
- Smoking has its own particles and bigger clouds: a joint blows a large cloud, a bong a huge one (grey through dirty water) and the vaporizer a medium cloud of white vapour; bubbles rise in the bong. Smoke off a lit joint in your hand now comes from the hand, not your face.
- Smoking moves your whole body, in first and third person, and other players see it too. You raise the joint or vaporizer to your mouth and exhale after a puff instead of holding it up like a horn, roll a joint with both hands and lick the paper, bring the igniter up to light it or lean down to a fire, and cover your mouth when you cough. [Player Animation Library](https://github.com/PlayerAnimationLibrary/PlayerAnimationLibrary) comes bundled with the mod.
- The bong is now carried and smoked from your hand, like a joint. Use a placed bong with an empty hand to pick it up; it keeps its water, flower, hits left and dirt, and so does a broken one. To take a hit, hold the bong in your main hand and flint and steel or a fire charge in the other and hold use: you lift it to your mouth and inhale. The igniter is only used up when lighting a cold bowl. A water bottle or dried flower in the other hand fills or packs the bong without putting it down. Bongs no longer stack; old stacks stay as they are. To share a bong, hand it to a friend.

## [1.0.0-beta.14+26.3] - 2026-12-04

### Added
- Fresh hemp flowers can be composted, with a better chance than dried ones.

### Changed
- The charger only charges the vaporizer from a redstone signal. Batteries and tools from other mods need E from cables, so a redstone torch is no longer a free power source for other mods (item tag `stonercraft:redstone_chargeable`). Jade says so when it happens.
- The vaporizer's battery charges at 4 E/t on any charger, so a full charge takes 100 seconds instead of a few.

### Fixed
- Sleeping through the night, or through the day on Couch-Lock, now sleeps off the high: strain effects, Munchies, Nirvana, the cough and food that has not kicked in yet are gone when you wake up. Cottonmouth stays.

## [1.0.0-beta.13+26.3] - 2026-12-04

### Added
- A settings screen, opened from Mod Menu: turn off the Bad Trip Guy, bad trip sounds, the cough camera shake or the Nirvana sound, or reduce flashing screen effects. Saved in `config/stonercraft-client.json`.
- Server settings, in the same screen and in `config/stonercraft-server.json`: turn off bad trips, Cottonmouth, Nirvana, coughing, fertilizers in chests, fertilizer trades, seeds from the Wandering Trader or wild hemp in new chunks. Players on a server see its values. `/stonercraft reload` reads the file again.
- Server multipliers for growth speed, processing time (drying, curing, cooking), energy use and effect duration. Jade, JEI and item tooltips show the values of the server you play on.

### Removed
- The `stonercraft:bad_trips` and `stonercraft:dry_mouth` game rules: they are server settings now. Worlds that had them turned off have them on again until the setting is changed.

## [1.0.0-beta.12+26.3] - 2026-12-03

### Added
- On Couch-Lock II or higher you can sleep in the daytime and wake up at nightfall. A new advancement goes with it.
- With Cooking for Blockheads, the cooking pot also heats up on the hob of its oven.

### Changed
- Electric equipment uses less energy: the LED grow panel and the electric dryer take 4 E/t, the growbox 8 E/t.

## [1.0.0-beta.11+26.3] - 2026-12-03

### Added
- Wild hemp can be planted in a flower pot. It keeps its strain.

## [1.0.0-beta.10+26.3] - 2026-12-03

### Added
- During a bad trip, a faceless figure may appear in the fog. Only you can see it. Stare at it and it vanishes, then returns a little closer; the more paranoid the strain, the more often and the closer it comes.
- More fake sounds during a bad trip: an enderman, a zombie, a skeleton, a spider and a ghast in the distance.
- A hidden advancement for staring down your bad trip.

## [1.0.0-beta.9+26.3] - 2026-12-02

### Changed
- The water in a bong is a clearer blue.

### Fixed
- A cough no longer leaves your head tilted up: the camera now returns exactly to where you were looking.

## [1.0.0-beta.8+26.3] - 2026-12-01

### Added
- Cottonmouth: now and then, overdoing it leaves your mouth dry. It never runs out by itself, and every further puff or bite while it lasts makes it worse, up to level V: slower walking and mining, hunger that comes faster, and from level III no sprinting. A bottle of water or milk cures it. It is as rare as Unease, and the `stonercraft:dry_mouth` game rule turns it off. A new hidden advancement goes with it.

## [1.0.0-beta.7+26.3] - 2026-12-01

### Added
- Cooking pot: put it on a lit campfire or magma block, pour in milk, add up to four dried flowers and after two minutes you get hemp butter that keeps their strain and quality.
- Hemp cookies and brownies, baked from hemp butter. They can be eaten on a full hunger bar, take a minute and a half to kick in, last much longer than smoking and bring Munchies without any coughing. Portions add up: one cookie gives level I, three give II and six give III, and a brownie counts as three cookies. Quality still limits the level. Food alone never brings Nirvana. Eating too much can bring on a bad trip, and milk drunk before they kick in washes them out.
- A kitchen branch of advancements, with one hidden.
- JEI shows the cooking pot in its own Cooking category and explains how hemp food works.

### Changed
- Unease, the warning before a bad trip, is much rarer: a couple of joints in a row are now almost always safe, and it takes a clearly long session to run a real risk.

## [1.0.0-beta.6+26.3] - 2026-12-01

### Added
- Bad trip sounds, heard only by you: a heartbeat in time with the dark edges (faster on a Savanna trip), and during the trip footsteps or a creeper hiss from behind. A Jungle trip has more of them, a Plains trip fewer.
- A new hidden advancement.

## [1.0.0-beta.5+26.3] - 2026-12-01

### Added
- Bongs in all 16 stained glass colours, crafted with stained glass instead of clear glass.
- Six new advancements, four of them hidden.
- Bad trips: smoking a lot in a short time (rarely, any puff) can bring on Unease. Stop smoking and eat something and it passes; another puff, or waiting it out, turns it into a Bad Trip that ends with Munchies. Unease throbs red at the screen edges and stops you sprinting. The trip is heavy: a pale, wavy picture with double vision and a dark tunnel pulsing with your heartbeat (it follows the Distortion Effects slider), thick fog, shaky hands, a sluggish camera, no sprinting, slower movement and mining, and weaker hits. Food shortens it, milk or sleeping through the night ends it, a Highland trip slows you down even more, a Savanna trip shakes the picture, and a Plains trip is shorter and milder. Strains differ in how likely it is (new Paranoia line on seeds), and the `stonercraft:bad_trips` game rule turns it off.

### Changed
- The grow pot is now half a block tall, and the plant in it sits lower. Plants potted earlier move down by themselves within a few minutes.
- Nirvana's third eye no longer shows other players, only mobs.

### Fixed
- The bong's neck is no longer see-through from above and inside, and has a glass rim.
- Multiplayer: two players using the same bong no longer block each other (one inhales at a time), and a laggy connection is less likely to interrupt an inhale.

## [1.0.0-beta.4+26.3] - 2026-12-01

### Added
- Nirvana: reach Mellow, Couch-Lock, Rush and Trip at level III at the same time and they merge into one 3-minute effect that keeps their best parts (luck, slower hunger, armor, healing, faster mining, higher jumps, night vision). More puffs do not extend it, and it ends with a minute of Mellow I. While it lasts, hold jump in the air to glide down without fall damage, and nearby living things glow through walls, visible only to you. Endermen, wolves, bees and piglins stay calm around you unless you attack them, and animals walk up to you. It also has its own dreamy look: slowly flowing colours, a soft kaleidoscope at the edges of the screen, light trails and drifting colourful specks (all follow the Distortion Effects slider). A calm ambient sound fades in and out with it (Ambient/Environment volume).
- A StonerCraft advancements tab with farming, genetics and smoking branches. It opens with your first hemp seeds and also hides a few surprises, including a challenge for reaching Nirvana.

## [1.0.0-beta.3+26.3] - 2026-12-01

### Changed
- Munchies let you eat even with a full hunger bar.

## [1.0.0-beta.2+26.3] - 2026-12-01

### Added
- A water source next to or under a growbox slowly refills its tank, so no pipes are needed.

## [1.0.0-beta.1+26.3] - 2026-12-01

First public beta: wild hemp with four strains and 12 hybrids, growing and quality, drying and curing, grow equipment, joints, bong and vaporizer, and an effect for every strain. Back up your world before updating. The changes below are since 0.4.0.

### Changed
- Strains differ more: each has its own growth and flowering speed, harvest size, effect time and smoke harshness, and a hybrid takes the average of its parents in all of them. Seed tooltips and Jade (details key) show the numbers.
- Coughing is now an effect with a new sound and fits that interrupt your puff. Every puff can cause it, more likely the more you smoked lately, the worse the flower and the harsher the way you smoke it.
- The vaporizer gets dirty after 18 puffs and can then make you cough; clean it with a brush.
- Jade tooltips show only the essentials; hold the details key (Shift) for the rest.
- A flower packed in a bong now gives 3 hits instead of 2: more out of it than from a joint, but harsher.

### Added
- Farmer villagers can sell grow fertilizer (apprentice) and bloom fertilizer (journeyman).
- Climate Cabinet: a powered cabinet that dries and cures up to 16 flowers at once, or cures already dried ones.
- JEI support: drying, curing, growing, rolling and pollen categories, info pages, and seeds, pollen and wild hemp listed per strain.

### Fixed
- Hemp plants on farmland no longer float one pixel above the ground.
- Polish JEI info for wild hemp now uses the in-game biome names.
- Leftover growth points now carry into the next stage, so fertilizers always shorten growth.
- Well-cared plants under an LED grow panel can reach Premium again.

## [0.4.0+26.3] - 2026-11-30

### Added
- Grow lamps, an LED grow panel and a growbox. Electric equipment runs on a redstone signal or on energy from other mods.
- Grow pot, watering can, and growth and bloom fertilizers, which can also be found in some chests.
- Curing jar for smoother cured hemp, and an electric dryer.
- Hemp pollen for crossbreeding, with 12 hybrids.
- Battery vaporizer and charger.
- The wandering trader sells hemp seeds.

### Changed
- Premium quality now needs a grow pot or a growbox.
- Taking unfinished flowers off the drying rack now requires sneaking.

## [0.3.0+26.3] - 2026-11-30

### Added
- Four hemp strains (plains, highland, savanna and jungle), each with its own look and wild biomes.
- Rolling paper and hand-rolled joints that you light and smoke.
- Bong.
- A different effect for every strain, plus munchies, with screen visuals that follow the vanilla accessibility sliders.
- Jade support for plant growth and drying progress.
- Flowers on the drying rack change colour as they dry.

## [0.2.0+26.3] - 2026-11-29

### Added
- Wild hemp grows in the world.
- Hemp seeds and a hemp plant with growth stages, two blocks tall when mature.
- Drying rack and dried hemp flower.
- Three quality levels (Common, Fine, Premium) based on how well the plant was cared for.

## [0.1.0+26.3] - 2026-11-29

### Added
- First version for Minecraft 26.3: wild hemp, hemp flower, joint and a StonerCraft creative tab.
- English and Polish translations.

[Unreleased]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0+26.4...HEAD
[1.0.0+26.4]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0+26.3...v1.0.0+26.4
[1.0.0+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.16+26.3...v1.0.0+26.3
[1.0.0-beta.16+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.15+26.3...v1.0.0-beta.16+26.3
[1.0.0-beta.15+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.14+26.3...v1.0.0-beta.15+26.3
[1.0.0-beta.14+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.13+26.3...v1.0.0-beta.14+26.3
[1.0.0-beta.13+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.12+26.3...v1.0.0-beta.13+26.3
[1.0.0-beta.12+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.11+26.3...v1.0.0-beta.12+26.3
[1.0.0-beta.11+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.10+26.3...v1.0.0-beta.11+26.3
[1.0.0-beta.10+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.9+26.3...v1.0.0-beta.10+26.3
[1.0.0-beta.9+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.8+26.3...v1.0.0-beta.9+26.3
[1.0.0-beta.8+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.7+26.3...v1.0.0-beta.8+26.3
[1.0.0-beta.7+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.6+26.3...v1.0.0-beta.7+26.3
[1.0.0-beta.6+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.5+26.3...v1.0.0-beta.6+26.3
[1.0.0-beta.5+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.4+26.3...v1.0.0-beta.5+26.3
[1.0.0-beta.4+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.3+26.3...v1.0.0-beta.4+26.3
[1.0.0-beta.3+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.2+26.3...v1.0.0-beta.3+26.3
[1.0.0-beta.2+26.3]: https://github.com/Meff1u/StonerCraft/compare/v1.0.0-beta.1+26.3...v1.0.0-beta.2+26.3
[1.0.0-beta.1+26.3]: https://github.com/Meff1u/StonerCraft/compare/v0.4.0+26.3...v1.0.0-beta.1+26.3
[0.4.0+26.3]: https://github.com/Meff1u/StonerCraft/compare/v0.3.0+26.3...v0.4.0+26.3
[0.3.0+26.3]: https://github.com/Meff1u/StonerCraft/compare/v0.2.0+26.3...v0.3.0+26.3
[0.2.0+26.3]: https://github.com/Meff1u/StonerCraft/releases/tag/v0.2.0+26.3
