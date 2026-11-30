package net.meffiu.stonercraft.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Each hemp strain grows wild in its own group of biomes. */
public class ModWorldGen {
    public static void initialize() {
        addWildHemp(ModPlacedFeatures.WILD_HEMP_PLAINS_COMMON, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_PLAINS_RARE, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.FLOWER_FOREST, Biomes.RIVER);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_HIGHLAND, Biomes.MEADOW, Biomes.CHERRY_GROVE, Biomes.WINDSWEPT_HILLS);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_SAVANNA, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA);
        addWildHemp(ModPlacedFeatures.WILD_HEMP_JUNGLE, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
    }

    @SafeVarargs
    private static void addWildHemp(ResourceKey<PlacedFeature> feature, ResourceKey<Biome>... biomes) {
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomes), GenerationStep.Decoration.VEGETAL_DECORATION, feature);
    }
}
