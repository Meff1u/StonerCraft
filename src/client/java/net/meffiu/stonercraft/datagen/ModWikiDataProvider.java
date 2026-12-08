package net.meffiu.stonercraft.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.GrowLampBlock;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.LedGrowPanelBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.entity.BongBlockEntity;
import net.meffiu.stonercraft.block.entity.ChargerBlockEntity;
import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.meffiu.stonercraft.block.entity.CookingPotBlockEntity;
import net.meffiu.stonercraft.block.entity.CuringJarBlockEntity;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.meffiu.stonercraft.block.entity.ElectricDryerBlockEntity;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.client.compat.jei.JeiTexts;
import net.meffiu.stonercraft.client.effect.BadTripVisuals;
import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.CouchLockEffect;
import net.meffiu.stonercraft.effect.DryMouth;
import net.meffiu.stonercraft.effect.Edibles;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.meffiu.stonercraft.effect.Smoking;
import net.meffiu.stonercraft.item.BongItem;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempHybrid;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.LitJointItem;
import net.meffiu.stonercraft.item.LighterItem;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.meffiu.stonercraft.item.StrainTraits;
import net.meffiu.stonercraft.item.VaporizerItem;
import net.meffiu.stonercraft.item.WateringCanItem;
import net.meffiu.stonercraft.loot.HempHarvestFunction;
import net.meffiu.stonercraft.loot.ModChestLoot;
import net.meffiu.stonercraft.power.PowerInput;
import net.meffiu.stonercraft.worldgen.ModWorldGen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * Data for the website (site/) that only exists in code: processes, wild hemp biomes, chest loot, hemp stats,
 * smoking with its effects and the equipment.
 * Written to src/main/generated/wiki/ and left out of the jar. Processes mirror the JEI plugin
 * (client/compat/jei/StonerCraftJeiPlugin): a new JEI category or recipe belongs here too.
 */
public class ModWikiDataProvider implements DataProvider {
    private final Path folder;

    public ModWikiDataProvider(FabricPackOutput output) {
        this.folder = output.getOutputFolder().resolve("wiki");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.allOf(
                save(cache, "processes", processes()),
                save(cache, "worldgen", worldgen()),
                save(cache, "chest_loot", chestLoot()),
                save(cache, "hemp", hemp()),
                save(cache, "smoking", smoking()),
                save(cache, "equipment", equipment()));
    }

    private CompletableFuture<?> save(CachedOutput cache, String name, JsonElement json) {
        return DataProvider.saveStable(cache, json, folder.resolve(name + ".json"));
    }

    @Override
    public String getName() {
        return "Wiki data";
    }

    // --- Processes ---

    private static JsonArray processes() {
        JsonArray processes = new JsonArray();
        processes.add(process("drying", JeiTexts.DRYING, List.of(ModBlocks.DRYING_RACK),
                List.of(stack(ModItems.HEMP_FLOWER)), List.of(stack(ModItems.DRIED_HEMP_FLOWER)),
                DryingRackBlockEntity.DRYING_TIME, 0, note(JeiTexts.PAUSES_IN_RAIN)));
        processes.add(process("drying", JeiTexts.DRYING, List.of(ModBlocks.ELECTRIC_DRYER),
                List.of(stack(ModItems.HEMP_FLOWER)), List.of(stack(ModItems.DRIED_HEMP_FLOWER)),
                ElectricDryerBlockEntity.DRYING_TIME, ElectricDryerBlockEntity.ENERGY_PER_TICK));

        processes.add(process("curing", JeiTexts.CURING, List.of(ModBlocks.CURING_JAR),
                List.of(stack(ModItems.DRIED_HEMP_FLOWER)), List.of(cured(stack(ModItems.DRIED_HEMP_FLOWER))),
                CuringJarBlockEntity.CURING_TIME, 0, note(JeiTexts.CURED_EFFECT)));
        processes.add(process("curing", JeiTexts.CURING, List.of(ModBlocks.CLIMATE_CABINET),
                List.of(stack(ModItems.DRIED_HEMP_FLOWER)), List.of(cured(stack(ModItems.DRIED_HEMP_FLOWER))),
                ClimateCabinetBlockEntity.CURING_TIME, ClimateCabinetBlockEntity.ENERGY_PER_TICK, note(JeiTexts.CURED_EFFECT)));
        processes.add(process("curing", JeiTexts.CURING, List.of(ModBlocks.CLIMATE_CABINET),
                List.of(stack(ModItems.HEMP_FLOWER)), List.of(cured(stack(ModItems.DRIED_HEMP_FLOWER))),
                ClimateCabinetBlockEntity.DRYING_TIME, ClimateCabinetBlockEntity.ENERGY_PER_TICK,
                note(JeiTexts.DRIES_AND_CURES), note(JeiTexts.CURED_EFFECT)));

        processes.add(process("cooking", JeiTexts.COOKING, List.of(ModBlocks.COOKING_POT),
                List.of(stack(Items.MILK_BUCKET), stack(ModItems.DRIED_HEMP_FLOWER)), List.of(stack(ModItems.HEMP_BUTTER)),
                CookingPotBlockEntity.COOKING_TIME, 0, note(JeiTexts.COOKING_BATCH, CookingPotBlockEntity.CAPACITY),
                note(JeiTexts.NEEDS_HEAT), note(JeiTexts.CARRIES_TO_BUTTER)));

        processes.add(growing(Items.FARMLAND, HempQuality.MEDIUM, 0, 0, note(JeiTexts.FARMLAND)));
        processes.add(growing(ModBlocks.GROW_POT, HempQuality.HIGH, 0, 0, note(JeiTexts.GROW_POT)));
        processes.add(growing(ModBlocks.GROWBOX, HempQuality.HIGH, GrowboxBlockEntity.BONUS_FLOWERS,
                GrowboxBlockEntity.ENERGY_PER_TICK,
                note(JeiTexts.GROWBOX, GrowboxBlockEntity.BONUS_FLOWERS), note(JeiTexts.GROWBOX_SELF_CARE)));

        processes.add(process("rolling", JeiTexts.ROLLING, List.of(),
                List.of(stack(ModItems.ROLLING_PAPER), stack(ModItems.DRIED_HEMP_FLOWER)), List.of(stack(ModItems.JOINT)),
                RollingPaperItem.ROLL_TICKS, 0, note(JeiTexts.CARRIES_OVER)));

        JsonObject brushing = process("brushing", JeiTexts.POLLEN, List.of(Items.BRUSH),
                List.of(stack(ModBlocks.HEMP_PLANT), stack(ModBlocks.WILD_HEMP)),
                List.of(stack(ModItems.HEMP_POLLEN)),
                HempPollen.BRUSH_TICKS, 0, note(JeiTexts.BRUSH), note(JeiTexts.BRUSH_YIELD, HempPollen.POLLEN_PER_PLANT));
        brushing.addProperty("anyInput", true);
        processes.add(brushing);
        JsonObject hybrid = stack(ModItems.HEMP_SEEDS);
        hybrid.addProperty("hybrid", true);
        processes.add(process("crossing", JeiTexts.POLLEN, List.of(),
                List.of(stack(ModItems.HEMP_POLLEN), stack(ModItems.HEMP_SEEDS)),
                List.of(range(hybrid, HempHarvestFunction.POLLINATED_SEEDS_MIN, HempHarvestFunction.POLLINATED_SEEDS_MAX)),
                0, 0, note(JeiTexts.CROSS),
                note(JeiTexts.CROSS_YIELD, HempHarvestFunction.POLLINATED_SEEDS_MIN, HempHarvestFunction.POLLINATED_SEEDS_MAX)));

        JsonObject joint = process("smoking", null, List.of(),
                List.of(stack(ModItems.JOINT)), List.of(), 0, 0);
        joint.addProperty("puffs", JointItem.MAX_PUFFS);
        processes.add(joint);
        JsonObject bong = process("smoking", null, List.of(ModBlocks.BONG),
                List.of(stack(ModItems.DRIED_HEMP_FLOWER)), List.of(), 0, 0);
        bong.addProperty("hits", BongBlockEntity.HITS_PER_FLOWER);
        bong.addProperty("puffsPerHit", BongBlockEntity.PUFFS_PER_HIT);
        processes.add(bong);
        JsonObject vaporizer = process("smoking", null, List.of(ModItems.VAPORIZER),
                List.of(stack(ModItems.DRIED_HEMP_FLOWER)), List.of(), 0, 0);
        vaporizer.addProperty("puffs", VaporizerItem.PUFFS_PER_FLOWER);
        vaporizer.addProperty("energyPerPuff", VaporizerItem.ENERGY_PER_PUFF);
        processes.add(vaporizer);
        return processes;
    }

    private static JsonObject growing(ItemLike station, HempQuality best, int bonusFlowers, int energyPerTick, JsonObject... notes) {
        JsonObject process = process("growing", JeiTexts.GROWING, List.of(station),
                List.of(stack(ModItems.HEMP_SEEDS)),
                List.of(range(stack(ModItems.HEMP_FLOWER), HempHarvestFunction.FLOWERS_MIN + bonusFlowers,
                                HempHarvestFunction.FLOWERS_MAX + bonusFlowers),
                        range(stack(ModItems.HEMP_SEEDS), HempHarvestFunction.RIPE_SEEDS_MIN, HempHarvestFunction.RIPE_SEEDS_MAX)),
                0, energyPerTick, notes);
        process.addProperty("bestQuality", best.getSerializedName());
        process.addProperty("strainYieldBonus", true);
        return process;
    }

    private static JsonObject process(String type, String titleKey, List<? extends ItemLike> stations,
            List<JsonObject> inputs, List<JsonObject> outputs, int time, int energyPerTick, JsonObject... notes) {
        JsonObject process = new JsonObject();
        process.addProperty("type", type);
        if (titleKey != null) {
            process.addProperty("titleKey", titleKey);
        }
        JsonArray stationIds = new JsonArray();
        stations.forEach(station -> stationIds.add(id(station)));
        process.add("stations", stationIds);
        process.add("inputs", array(inputs));
        process.add("outputs", array(outputs));
        if (time > 0) {
            process.addProperty("time", time);
        }
        process.addProperty("energyPerTick", energyPerTick);
        process.add("notes", array(List.of(notes)));
        return process;
    }

    private static JsonObject stack(ItemLike item) {
        JsonObject stack = new JsonObject();
        stack.addProperty("id", id(item));
        return stack;
    }

    private static JsonObject range(JsonObject stack, int min, int max) {
        stack.addProperty("min", min);
        stack.addProperty("max", max);
        return stack;
    }

    private static JsonObject cured(JsonObject stack) {
        stack.addProperty("cured", true);
        return stack;
    }

    private static JsonObject note(String key, Object... args) {
        JsonObject note = new JsonObject();
        note.addProperty("key", key);
        JsonArray values = new JsonArray();
        for (Object arg : args) {
            values.add(String.valueOf(arg));
        }
        note.add("args", values);
        return note;
    }

    // --- World ---

    private static JsonArray worldgen() {
        JsonArray placements = new JsonArray();
        for (ModWorldGen.WildHempPlacement placement : ModWorldGen.WILD_HEMP) {
            JsonObject entry = new JsonObject();
            entry.addProperty("strain", placement.strain().getSerializedName());
            entry.addProperty("feature", placement.feature().identifier().toString());
            JsonArray biomes = new JsonArray();
            placement.biomes().forEach(biome -> biomes.add(biome.identifier().toString()));
            entry.add("biomes", biomes);
            placements.add(entry);
        }
        return placements;
    }

    private static JsonArray chestLoot() {
        JsonArray pools = new JsonArray();
        for (ModChestLoot.ChestLoot loot : ModChestLoot.CHEST_LOOT) {
            JsonObject pool = new JsonObject();
            JsonArray tables = new JsonArray();
            loot.tables().stream().map(table -> table.identifier().toString()).sorted().forEach(tables::add);
            pool.add("tables", tables);
            pool.addProperty("chance", loot.chance());
            JsonArray entries = new JsonArray();
            for (ModChestLoot.Entry entry : loot.entries()) {
                JsonObject item = range(stack(entry.item()), entry.min(), entry.max());
                item.addProperty("weight", entry.weight());
                entries.add(item);
            }
            pool.add("entries", entries);
            pools.add(pool);
        }
        return pools;
    }

    // --- Hemp ---

    private static JsonObject hemp() {
        JsonObject hemp = new JsonObject();
        JsonArray stages = new JsonArray();
        for (HempGrowthStage stage : HempGrowthStage.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", stage.getSerializedName());
            entry.addProperty("age", stage.age());
            entry.addProperty("nameKey", stage.translationKey());
            entry.addProperty("points", stage.requiredPoints(HempStrain.PLAINS.traits(), Set.of()));
            entry.addProperty("height", stage.height());
            entry.addProperty("double", stage.isDouble());
            entry.addProperty("flowering", stage.isFlowering());
            entry.addProperty("blooming", stage.isBlooming());
            Fertilizer fertilizer = Fertilizer.forStage(stage);
            if (fertilizer != null) {
                entry.addProperty("fertilizer", fertilizer == Fertilizer.GROWTH ? id(ModItems.GROW_FERTILIZER) : id(ModItems.BLOOM_FERTILIZER));
            }
            stages.add(entry);
        }
        hemp.add("stages", stages);

        JsonArray strains = new JsonArray();
        for (HempStrain strain : HempStrain.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", strain.getSerializedName());
            entry.addProperty("nameKey", strain.translationKey());
            addTraits(entry, strain.traits());
            entry.addProperty("effect", BuiltInRegistries.MOB_EFFECT.getKey(HighEffects.effectOf(strain).value()).toString());
            entry.add("stagePoints", stagePoints(strain.traits()));
            strains.add(entry);
        }
        hemp.add("strains", strains);

        // Every ordered pair of different strains; looks follow the mother, traits are the average
        JsonArray crosses = new JsonArray();
        for (HempStrain mother : HempStrain.values()) {
            for (HempStrain father : HempStrain.values()) {
                if (mother == father) {
                    continue;
                }
                StrainTraits traits = StrainTraits.of(mother, father);
                JsonObject entry = new JsonObject();
                entry.addProperty("mother", mother.getSerializedName());
                entry.addProperty("father", father.getSerializedName());
                entry.addProperty("nameKey", HempHybrid.of(mother, father).translationKey());
                addTraits(entry, traits);
                entry.add("stagePoints", stagePoints(traits));
                crosses.add(entry);
            }
        }
        hemp.add("crosses", crosses);

        List<JsonObject> qualities = new ArrayList<>();
        for (HempQuality quality : HempQuality.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", quality.getSerializedName());
            entry.addProperty("nameKey", quality.translationKey());
            qualities.add(entry);
        }
        hemp.add("qualities", array(qualities));

        JsonObject harvest = new JsonObject();
        harvest.addProperty("flowersMin", HempHarvestFunction.FLOWERS_MIN);
        harvest.addProperty("flowersMax", HempHarvestFunction.FLOWERS_MAX);
        harvest.addProperty("minRipeFlowers", HempHarvestFunction.MIN_RIPE_FLOWERS);
        harvest.addProperty("ripeSeedsMin", HempHarvestFunction.RIPE_SEEDS_MIN);
        harvest.addProperty("ripeSeedsMax", HempHarvestFunction.RIPE_SEEDS_MAX);
        harvest.addProperty("pollinatedSeedsMin", HempHarvestFunction.POLLINATED_SEEDS_MIN);
        harvest.addProperty("pollinatedSeedsMax", HempHarvestFunction.POLLINATED_SEEDS_MAX);
        harvest.addProperty("pollinatedFlowerPenalty", HempHarvestFunction.POLLINATED_FLOWER_PENALTY);
        harvest.addProperty("fertilizerBonusFlowers", Fertilizer.BONUS_FLOWERS);
        harvest.addProperty("fertilizerThresholdMultiplier", Fertilizer.THRESHOLD_MULTIPLIER);
        hemp.add("harvest", harvest);

        JsonObject pollen = new JsonObject();
        pollen.addProperty("perPlant", HempPollen.POLLEN_PER_PLANT);
        pollen.addProperty("brushTicks", HempPollen.BRUSH_TICKS);
        hemp.add("pollen", pollen);
        return hemp;
    }

    private static void addTraits(JsonObject entry, StrainTraits traits) {
        entry.addProperty("growthSpeed", traits.growthSpeed());
        entry.addProperty("floweringSpeed", traits.floweringSpeed());
        entry.addProperty("flowerBonus", traits.flowerBonus());
        entry.addProperty("effectDuration", traits.effectDuration());
        entry.addProperty("harshness", traits.harshness());
        entry.addProperty("paranoia", traits.paranoia());
    }

    /** Growth points of every stage, in stage order, without fertilizers. */
    private static JsonArray stagePoints(StrainTraits traits) {
        JsonArray points = new JsonArray();
        for (HempGrowthStage stage : HempGrowthStage.values()) {
            points.add(stage.requiredPoints(traits, Set.of()));
        }
        return points;
    }

    // --- Smoking and effects ---

    private static JsonObject smoking() {
        JsonObject smoking = new JsonObject();

        JsonObject puff = new JsonObject();
        puff.addProperty("ticks", HighEffects.TICKS_PER_PUFF);
        puff.addProperty("premiumTicks", HighEffects.TICKS_PER_PUFF_HIGH);
        puff.addProperty("maxTicks", HighEffects.MAX_TICKS);
        puff.addProperty("curedDurationMultiplier", HighEffects.CURED_DURATION_MULTIPLIER);
        smoking.add("puff", puff);

        List<JsonObject> qualities = new ArrayList<>();
        for (HempQuality quality : HempQuality.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", quality.getSerializedName());
            entry.addProperty("nameKey", quality.translationKey());
            int cap = HighEffects.maxAmplifier(quality);
            entry.addProperty("maxLevel", cap + 1);
            entry.addProperty("fatherMaxLevel", HighEffects.fatherAmplifier(cap) + 1);
            entry.addProperty("fatherDurationMultiplier", HighEffects.fatherTicks(cap, 100) / 100.0);
            entry.addProperty("coughChance", switch (quality) {
                case LOW -> Smoking.COUGH_CHANCE_LOW;
                case MEDIUM -> Smoking.COUGH_CHANCE_MEDIUM;
                case HIGH -> Smoking.COUGH_CHANCE_HIGH;
            });
            qualities.add(entry);
        }
        smoking.add("qualities", array(qualities));
        smoking.addProperty("curedCoughMultiplier", Smoking.COUGH_MULTIPLIER_CURED);
        smoking.add("cough", cough());

        JsonObject rolling = new JsonObject();
        rolling.addProperty("ticks", RollingPaperItem.ROLL_TICKS);
        smoking.add("rolling", rolling);

        JsonObject joint = new JsonObject();
        joint.addProperty("puffs", JointItem.MAX_PUFFS);
        joint.addProperty("puffTicks", LitJointItem.PUFF_TICKS);
        joint.addProperty("cooldownTicks", LitJointItem.PUFF_COOLDOWN);
        joint.addProperty("burnOutTicks", LitJointItem.BURN_OUT_TICKS);
        smoking.add("joint", joint);

        JsonObject bong = new JsonObject();
        bong.addProperty("hits", BongBlockEntity.HITS_PER_FLOWER);
        bong.addProperty("puffsPerHit", BongBlockEntity.PUFFS_PER_HIT);
        // Raising the bong to the mouth, then the inhale
        bong.addProperty("inhaleTicks", BongItem.HIT_TICKS);
        bong.addProperty("hitsUntilDirty", BongBlockEntity.HITS_UNTIL_DIRTY);
        bong.addProperty("coughMultiplier", Smoking.Tool.BONG.coughMultiplier());
        bong.addProperty("dirtyCoughMultiplier", Smoking.Tool.DIRTY_BONG.coughMultiplier());
        bong.addProperty("burnOutTicks", BongBlock.BURN_OUT_TICKS);
        smoking.add("bong", bong);

        JsonObject vaporizer = new JsonObject();
        vaporizer.addProperty("puffs", VaporizerItem.PUFFS_PER_FLOWER);
        vaporizer.addProperty("puffTicks", VaporizerItem.PUFF_TICKS);
        vaporizer.addProperty("loadTicks", VaporizerItem.LOAD_TICKS);
        vaporizer.addProperty("capacity", VaporizerItem.CAPACITY);
        vaporizer.addProperty("energyPerPuff", VaporizerItem.ENERGY_PER_PUFF);
        vaporizer.addProperty("batteryPuffs", VaporizerItem.CAPACITY / VaporizerItem.ENERGY_PER_PUFF);
        vaporizer.addProperty("puffsUntilDirty", VaporizerItem.PUFFS_UNTIL_DIRTY);
        vaporizer.addProperty("dirtyCoughMultiplier", Smoking.Tool.DIRTY_VAPORIZER.coughMultiplier());
        smoking.add("vaporizer", vaporizer);

        JsonObject lighter = new JsonObject();
        lighter.addProperty("maxFuel", LighterItem.MAX_FUEL);
        lighter.addProperty("lightTicks", JointItem.LIGHTER_TICKS);
        smoking.add("lighter", lighter);

        JsonObject visuals = new JsonObject();
        visuals.addProperty("fadeInTicks", ModEffects.BLEND_IN_TICKS);
        visuals.addProperty("fadeOutTicks", ModEffects.BLEND_OUT_TICKS);
        visuals.addProperty("tripNightVision", HighVisuals.TRIP_NIGHT_VISION);
        smoking.add("visuals", visuals);

        JsonObject extras = new JsonObject();
        extras.addProperty("mellowExhaustionReduction", ModEffects.MELLOW_EXHAUSTION_REDUCTION);
        extras.addProperty("munchiesSaturationBonus", ModEffects.MUNCHIES_SATURATION_BONUS);
        extras.addProperty("couchLockHeal", CouchLockEffect.HEAL_AMOUNT);
        JsonArray intervals = new JsonArray();
        for (int interval : CouchLockEffect.HEAL_INTERVALS) {
            intervals.add(interval);
        }
        extras.add("couchLockHealTicks", intervals);
        smoking.add("extras", extras);

        List<JsonObject> effects = new ArrayList<>();
        for (HempStrain strain : HempStrain.values()) {
            effects.add(effect(HighEffects.effectOf(strain), strain));
        }
        effects.add(effect(ModEffects.MUNCHIES, null));
        effects.add(effect(ModEffects.COUGH, null));
        effects.add(effect(ModEffects.NIRVANA, null));
        effects.add(effect(ModEffects.UNEASE, null));
        effects.add(effect(ModEffects.BAD_TRIP, null));
        effects.add(effect(ModEffects.DRY_MOUTH, null));
        smoking.add("effects", array(effects));
        smoking.add("badTrip", badTrip());
        smoking.add("dryMouth", dryMouth());
        smoking.add("edibles", edibles());
        smoking.add("nirvana", nirvana());
        return smoking;
    }

    private static JsonObject edibles() {
        JsonObject edibles = new JsonObject();
        edibles.addProperty("onsetTicks", Edibles.ONSET_TICKS);
        edibles.addProperty("maxTicks", Edibles.MAX_TICKS);
        edibles.addProperty("premiumDurationMultiplier", Edibles.DURATION_MULTIPLIER_HIGH);
        for (int amplifier = 0; amplifier <= HighEffects.maxAmplifier(HempQuality.HIGH); amplifier++) {
            edibles.addProperty("level" + (amplifier + 1) + "Points", Edibles.pointsFor(amplifier));
        }
        for (Edibles.Kind kind : Edibles.Kind.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("points", kind.points());
            entry.addProperty("ticks", kind.ticks());
            entry.addProperty("intensity", kind.intensity());
            edibles.add(kind.name().toLowerCase(Locale.ROOT), entry);
        }
        return edibles;
    }

    private static JsonObject nirvana() {
        JsonObject nirvana = new JsonObject();
        nirvana.addProperty("ticks", HighEffects.NIRVANA_TICKS);
        nirvana.addProperty("softLandingTicks", HighEffects.SOFT_LANDING_TICKS);
        nirvana.addProperty("exhaustionReduction",
                ModEffects.MELLOW_EXHAUSTION_REDUCTION * ModEffects.NIRVANA_CARRIED_LEVEL);
        nirvana.addProperty("healTicks", CouchLockEffect.HEAL_INTERVALS[CouchLockEffect.HEAL_INTERVALS.length - 1]);
        nirvana.addProperty("thirdEyeRange", NirvanaAbilities.THIRD_EYE_RANGE);
        // Being attacked lifts the calm for as long as a whole Nirvana lasts
        nirvana.addProperty("provokedTicks", HighEffects.NIRVANA_TICKS);
        return nirvana;
    }

    private static JsonObject badTrip() {
        JsonObject badTrip = new JsonObject();
        badTrip.addProperty("excessDecayTicks", BadTrips.EXCESS_DECAY_TICKS);
        badTrip.addProperty("safeExcess", BadTrips.SAFE_EXCESS);
        badTrip.addProperty("baseChance", BadTrips.BASE_CHANCE);
        badTrip.addProperty("chancePerExcess", BadTrips.CHANCE_PER_EXCESS);
        badTrip.addProperty("maxChance", BadTrips.MAX_CHANCE);
        badTrip.addProperty("commonMultiplier", BadTrips.CHANCE_MULTIPLIER_LOW);
        badTrip.addProperty("fineMultiplier", BadTrips.CHANCE_MULTIPLIER_MEDIUM);
        badTrip.addProperty("premiumMultiplier", BadTrips.CHANCE_MULTIPLIER_HIGH);
        badTrip.addProperty("curedMultiplier", BadTrips.CHANCE_MULTIPLIER_CURED);
        badTrip.addProperty("darkMultiplier", BadTrips.CHANCE_MULTIPLIER_DARK);
        badTrip.addProperty("darkBelowLight", BadTrips.DARK_BELOW_LIGHT);
        badTrip.addProperty("monsterMultiplier", BadTrips.CHANCE_MULTIPLIER_MONSTERS);
        badTrip.addProperty("monsterRange", BadTrips.MONSTER_RANGE);
        badTrip.addProperty("uneaseTicks", BadTrips.UNEASE_TICKS);
        badTrip.addProperty("minTicks", BadTrips.MIN_TICKS);
        badTrip.addProperty("maxTicks", BadTrips.MAX_TICKS);
        badTrip.addProperty("plainsMinTicks", wholeSeconds(BadTrips.scaled(BadTrips.MIN_TICKS, HempStrain.PLAINS)));
        badTrip.addProperty("plainsMaxTicks", wholeSeconds(BadTrips.scaled(BadTrips.MAX_TICKS, HempStrain.PLAINS)));
        badTrip.addProperty("puffExtendsTicks", BadTrips.PUFF_EXTENDS_TICKS);
        badTrip.addProperty("foodReliefTicks", BadTrips.FOOD_RELIEF_TICKS);
        badTrip.addProperty("comeDownTicks", BadTrips.COME_DOWN_TICKS);
        badTrip.addProperty("munchiesTicks", BadTrips.MUNCHIES_AFTER_TICKS);
        badTrip.addProperty("fogBlocks", BadTripVisuals.FOG_END);
        badTrip.addProperty("highlandSlownessLevel", BadTrips.HIGHLAND_SLOWNESS_AMPLIFIER + 1);
        return badTrip;
    }

    private static JsonObject dryMouth() {
        JsonObject dryMouth = new JsonObject();
        dryMouth.addProperty("safeExcess", DryMouth.SAFE_EXCESS);
        dryMouth.addProperty("baseChance", DryMouth.BASE_CHANCE);
        dryMouth.addProperty("chancePerExcess", DryMouth.CHANCE_PER_EXCESS);
        dryMouth.addProperty("maxChance", DryMouth.MAX_CHANCE);
        dryMouth.addProperty("commonMultiplier", DryMouth.CHANCE_MULTIPLIER_LOW);
        dryMouth.addProperty("fineMultiplier", DryMouth.CHANCE_MULTIPLIER_MEDIUM);
        dryMouth.addProperty("premiumMultiplier", DryMouth.CHANCE_MULTIPLIER_HIGH);
        dryMouth.addProperty("curedMultiplier", DryMouth.CHANCE_MULTIPLIER_CURED);
        dryMouth.addProperty("maxLevel", DryMouth.MAX_AMPLIFIER + 1);
        dryMouth.addProperty("exhaustion", DryMouth.EXHAUSTION);
        dryMouth.addProperty("noSprintLevel", DryMouth.NO_SPRINT_AMPLIFIER + 1);
        return dryMouth;
    }

    private static int wholeSeconds(int ticks) {
        return Math.round(ticks / 20.0f) * 20;
    }

    private static JsonObject cough() {
        JsonObject cough = new JsonObject();
        cough.addProperty("jointMultiplier", Smoking.Tool.JOINT.coughMultiplier());
        cough.addProperty("jointIntensity", Smoking.Tool.JOINT.intensity());
        cough.addProperty("bongIntensity", Smoking.Tool.BONG.intensity());
        cough.addProperty("vaporizerIntensity", Smoking.Tool.VAPORIZER.intensity());
        cough.addProperty("chancePerIntensity", Smoking.CHANCE_PER_INTENSITY);
        cough.addProperty("maxChance", Smoking.MAX_COUGH_CHANCE);
        cough.addProperty("intensityDecayTicks", Smoking.INTENSITY_DECAY_TICKS);
        cough.addProperty("baseTicks", Smoking.COUGH_BASE_TICKS);
        cough.addProperty("ticksPerIntensity", Smoking.COUGH_TICKS_PER_INTENSITY);
        cough.addProperty("randomTicks", Smoking.COUGH_RANDOM_TICKS);
        cough.addProperty("maxTicks", Smoking.COUGH_MAX_TICKS);
        cough.addProperty("strongIntensity", Smoking.STRONG_COUGH_INTENSITY);
        cough.addProperty("fitMinTicks", Smoking.FIT_MIN_TICKS);
        cough.addProperty("fitMaxTicks", Smoking.FIT_MAX_TICKS);
        cough.addProperty("strongFitMinTicks", Smoking.STRONG_FIT_MIN_TICKS);
        cough.addProperty("strongFitMaxTicks", Smoking.STRONG_FIT_MAX_TICKS);
        return cough;
    }

    /** An effect with its attribute modifiers at every level a flower can reach. */
    private static JsonObject effect(Holder<MobEffect> holder, HempStrain strain) {
        MobEffect effect = holder.value();
        JsonObject entry = new JsonObject();
        entry.addProperty("id", BuiltInRegistries.MOB_EFFECT.getKey(effect).toString());
        entry.addProperty("nameKey", effect.getDescriptionId());
        entry.addProperty("color", String.format("#%06X", effect.getColor()));
        if (strain != null) {
            entry.addProperty("strain", strain.getSerializedName());
        }
        // Munchies never builds past level I; the cough has two, a dry mouth five
        boolean cough = holder == ModEffects.COUGH;
        int levels = cough ? 2
                : holder == ModEffects.DRY_MOUTH ? DryMouth.MAX_AMPLIFIER + 1
                : strain == null ? 1 : HighEffects.maxAmplifier(HempQuality.HIGH) + 1;
        entry.addProperty("harmful", effect.getCategory() == MobEffectCategory.HARMFUL);
        entry.addProperty("levels", levels);

        // Sorted, so the file does not change between runs
        Map<String, JsonObject> modifiers = new TreeMap<>();
        for (int amplifier = 0; amplifier < levels; amplifier++) {
            effect.createModifiers(amplifier, (attribute, modifier) -> {
                JsonObject json = modifiers.computeIfAbsent(attribute.value().getDescriptionId(), key -> {
                    JsonObject created = new JsonObject();
                    created.addProperty("attribute", key);
                    created.addProperty("operation", modifier.operation().id());
                    created.add("amounts", new JsonArray());
                    return created;
                });
                json.getAsJsonArray("amounts").add(modifier.amount());
            });
        }
        entry.add("modifiers", array(List.copyOf(modifiers.values())));
        return entry;
    }

    // --- Equipment ---

    // A random tick at the default speed (3) hits a block once in this many game ticks on average
    private static final double RANDOM_TICK_INTERVAL = 4096.0 / 3;

    private static JsonObject equipment() {
        JsonObject equipment = new JsonObject();

        JsonObject quality = new JsonObject();
        quality.addProperty("fineMinHydrated", HempQuality.MEDIUM_MIN_HYDRATED);
        quality.addProperty("premiumMinHydrated", HempQuality.HIGH_MIN_HYDRATED);
        quality.addProperty("premiumMinLit", HempQuality.HIGH_MIN_LIT);
        quality.addProperty("premiumMinTicks", HempQuality.HIGH_MIN_TICKS);
        equipment.add("quality", quality);

        JsonObject fertilizer = new JsonObject();
        fertilizer.addProperty("bonusFlowers", Fertilizer.BONUS_FLOWERS);
        fertilizer.addProperty("pointsReduction", 1 - Fertilizer.THRESHOLD_MULTIPLIER);
        equipment.add("fertilizer", fertilizer);

        JsonObject growPot = new JsonObject();
        growPot.addProperty("waterLevels", GrowPotBlock.MAX_WATER);
        growPot.addProperty("ticksPerLevel", GrowPotBlock.TICKS_PER_LEVEL);
        equipment.add("growPot", growPot);

        JsonObject wateringCan = new JsonObject();
        wateringCan.addProperty("uses", WateringCanItem.CAPACITY);
        wateringCan.addProperty("pourTicks", WateringCanItem.POUR_TICKS);
        equipment.add("wateringCan", wateringCan);

        JsonObject power = new JsonObject();
        power.addProperty("buffer", PowerInput.CAPACITY);
        power.addProperty("maxInsert", PowerInput.MAX_INSERT);
        equipment.add("power", power);

        List<JsonObject> lamps = new ArrayList<>();
        for (Block block : ModBlocks.GROW_LAMPS) {
            GrowLampBlock.Tier tier = ((GrowLampBlock) block).tier();
            JsonObject entry = new JsonObject();
            entry.addProperty("id", id(block));
            entry.addProperty("width", tier.width());
            entry.addProperty("height", tier.height());
            entry.addProperty("energyPerTick", tier.energyPerTick());
            lamps.add(entry);
        }
        equipment.add("lamps", array(lamps));

        JsonObject ledPanel = new JsonObject();
        ledPanel.addProperty("width", LedGrowPanelBlock.WIDTH);
        ledPanel.addProperty("height", LedGrowPanelBlock.HEIGHT);
        ledPanel.addProperty("energyPerTick", LedGrowPanelBlock.ENERGY_PER_TICK);
        ledPanel.addProperty("bonusPoints", HempPlantBlock.LED_BONUS_POINTS);
        ledPanel.addProperty("speedBonus", HempPlantBlock.LED_SPEED_PERCENT / 100.0);
        equipment.add("ledPanel", ledPanel);

        equipment.add("growbox", growbox());

        JsonObject cookingPot = new JsonObject();
        cookingPot.addProperty("capacity", CookingPotBlockEntity.CAPACITY);
        cookingPot.addProperty("time", CookingPotBlockEntity.COOKING_TIME);
        equipment.add("cookingPot", cookingPot);

        JsonObject dryingRack = new JsonObject();
        dryingRack.addProperty("slots", DryingRackBlockEntity.SLOTS);
        dryingRack.addProperty("time", DryingRackBlockEntity.DRYING_TIME);
        equipment.add("dryingRack", dryingRack);

        JsonObject curingJar = new JsonObject();
        curingJar.addProperty("capacity", CuringJarBlockEntity.CAPACITY);
        curingJar.addProperty("time", CuringJarBlockEntity.CURING_TIME);
        equipment.add("curingJar", curingJar);

        JsonObject electricDryer = new JsonObject();
        electricDryer.addProperty("slots", ElectricDryerBlockEntity.SLOTS);
        electricDryer.addProperty("time", ElectricDryerBlockEntity.DRYING_TIME);
        electricDryer.addProperty("energyPerTick", ElectricDryerBlockEntity.ENERGY_PER_TICK);
        equipment.add("electricDryer", electricDryer);

        JsonObject climateCabinet = new JsonObject();
        climateCabinet.addProperty("slots", ClimateCabinetBlockEntity.SLOTS);
        climateCabinet.addProperty("freshTime", ClimateCabinetBlockEntity.DRYING_TIME);
        climateCabinet.addProperty("driedTime", ClimateCabinetBlockEntity.CURING_TIME);
        climateCabinet.addProperty("energyPerTick", ClimateCabinetBlockEntity.ENERGY_PER_TICK);
        equipment.add("climateCabinet", climateCabinet);

        JsonObject charger = new JsonObject();
        charger.addProperty("rate", ChargerBlockEntity.CHARGE_RATE);
        charger.addProperty("vaporizerTime", VaporizerItem.CAPACITY / Math.min(ChargerBlockEntity.CHARGE_RATE, VaporizerItem.MAX_INPUT));
        charger.addProperty("vaporizerRate", Math.min(ChargerBlockEntity.CHARGE_RATE, VaporizerItem.MAX_INPUT));
        equipment.add("charger", charger);
        return equipment;
    }

    private static JsonObject growbox() {
        JsonObject growbox = new JsonObject();
        // One decimal: it compares against an average of random ticks
        growbox.addProperty("speed", Math.round(10 * RANDOM_TICK_INTERVAL / GrowboxBlockEntity.GROWTH_INTERVAL) / 10.0);
        growbox.addProperty("waterLevels", GrowboxBlockEntity.MAX_WATER);
        growbox.addProperty("bucketLevels", GrowboxBlockEntity.BUCKET_LEVELS);
        growbox.addProperty("ticksPerLevel", GrowboxBlockEntity.TICKS_PER_LEVEL);
        growbox.addProperty("sourceRefillTicks", GrowboxBlockEntity.SOURCE_REFILL_INTERVAL);
        growbox.addProperty("energyPerTick", GrowboxBlockEntity.ENERGY_PER_TICK);
        growbox.addProperty("bonusFlowers", GrowboxBlockEntity.BONUS_FLOWERS);
        growbox.addProperty("outputSlots", GrowboxBlockEntity.OUTPUT_SLOTS);

        // Game ticks from planting to harvest, with power and water all the way
        List<JsonObject> times = new ArrayList<>();
        for (HempStrain strain : HempStrain.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("strain", strain.getSerializedName());
            entry.addProperty("nameKey", strain.translationKey());
            entry.addProperty("time", growboxTime(strain, Set.of()));
            entry.addProperty("fertilizedTime", growboxTime(strain, EnumSet.allOf(Fertilizer.class)));
            times.add(entry);
        }
        growbox.add("times", array(times));
        return growbox;
    }

    // Leftover points carry over between stages, so only the total rounds up to whole growth ticks
    private static int growboxTime(HempStrain strain, Set<Fertilizer> fed) {
        int points = 0;
        for (HempGrowthStage stage : HempGrowthStage.values()) {
            points += stage.requiredPoints(strain.traits(), fed);
        }
        return Math.ceilDiv(points, GrowboxBlockEntity.GROWTH_POINTS) * GrowboxBlockEntity.GROWTH_INTERVAL;
    }

    private static JsonArray array(List<JsonObject> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }

    // Blocks by their own id: the hemp plant's item is the seeds
    private static String id(ItemLike item) {
        if (item instanceof Block block) {
            return BuiltInRegistries.BLOCK.getKey(block).toString();
        }
        return BuiltInRegistries.ITEM.getKey(item.asItem()).toString();
    }
}
