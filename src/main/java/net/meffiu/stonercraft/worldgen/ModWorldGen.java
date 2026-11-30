package net.meffiu.stonercraft.worldgen;

import java.util.List;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Each hemp strain grows wild in its own group of biomes. */
public class ModWorldGen {
    private static final List<ResourceKey<Biome>> PLAINS_COMMON = List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
    private static final List<ResourceKey<Biome>> PLAINS_RARE =
            List.of(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.FLOWER_FOREST, Biomes.RIVER);
    private static final List<ResourceKey<Biome>> HIGHLAND =
            List.of(Biomes.MEADOW, Biomes.CHERRY_GROVE, Biomes.WINDSWEPT_HILLS);
    private static final List<ResourceKey<Biome>> SAVANNA =
            List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA);
    private static final List<ResourceKey<Biome>> JUNGLE =
            List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);

    public static void initialize() {
        addWildHemp(ModPlacedFeatures.WILD_HEMP_PLAINS_COMMON, PLAINS_COMMON);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_PLAINS_RARE, PLAINS_RARE);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_HIGHLAND, HIGHLAND);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_SAVANNA, SAVANNA);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_JUNGLE, JUNGLE);
    }

    /** Every biome where the strain can be found growing wild. */
    public static List<ResourceKey<Biome>> homeBiomes(HempStrain strain) {
        return switch (strain) {
            case PLAINS -> Stream.concat(PLAINS_COMMON.stream(), PLAINS_RARE.stream()).toList();
            case HIGHLAND -> HIGHLAND;
            case SAVANNA -> SAVANNA;
            case JUNGLE -> JUNGLE;
        };
    }

    private static void addWildHemp(ResourceKey<PlacedFeature> feature, List<ResourceKey<Biome>> biomes) {
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(biomes), GenerationStep.Decoration.VEGETAL_DECORATION, feature);
    }
}
