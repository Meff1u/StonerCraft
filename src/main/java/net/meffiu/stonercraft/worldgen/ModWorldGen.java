package net.meffiu.stonercraft.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public class ModWorldGen {
    public static void initialize() {
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                ModPlacedFeatures.WILD_HEMP_COMMON
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.FLOWER_FOREST, Biomes.SAVANNA, Biomes.RIVER),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                ModPlacedFeatures.WILD_HEMP_RARE
        );
    }
}
