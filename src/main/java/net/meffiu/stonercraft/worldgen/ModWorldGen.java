package net.meffiu.stonercraft.worldgen;

import java.util.List;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Each hemp strain grows wild in its own group of biomes. */
public class ModWorldGen {
    /** A wild hemp placed feature and the biomes it is added to; also exported for the website by datagen. */
    public record WildHempPlacement(HempStrain strain, ResourceKey<PlacedFeature> feature, List<ResourceKey<Biome>> biomes) {
    }

    public static final List<WildHempPlacement> WILD_HEMP = List.of(
            new WildHempPlacement(HempStrain.PLAINS, ModPlacedFeatures.WILD_HEMP_PLAINS_COMMON,
                    List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS)),
            new WildHempPlacement(HempStrain.PLAINS, ModPlacedFeatures.WILD_HEMP_PLAINS_RARE,
                    List.of(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.FLOWER_FOREST, Biomes.RIVER)),
            new WildHempPlacement(HempStrain.HIGHLAND, ModPlacedFeatures.WILD_HEMP_HIGHLAND,
                    List.of(Biomes.MEADOW, Biomes.CHERRY_GROVE, Biomes.WINDSWEPT_HILLS)),
            new WildHempPlacement(HempStrain.SAVANNA, ModPlacedFeatures.WILD_HEMP_SAVANNA,
                    List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA)),
            new WildHempPlacement(HempStrain.JUNGLE, ModPlacedFeatures.WILD_HEMP_JUNGLE,
                    List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)));

    public static void initialize() {
        for (WildHempPlacement placement : WILD_HEMP) {
            // Fabric tests selectors whenever a server starts, so the toggle applies from the next world load
            BiomeModifications.addFeature(BiomeSelectors.includeByKey(placement.biomes())
                            .and(context -> ServerConfig.get().wildHempWorldgen()),
                    GenerationStep.Decoration.VEGETAL_DECORATION, placement.feature());
        }
    }

    /** Every biome where the strain can be found growing wild. */
    public static List<ResourceKey<Biome>> homeBiomes(HempStrain strain) {
        return WILD_HEMP.stream()
                .filter(placement -> placement.strain() == strain)
                .flatMap(placement -> placement.biomes().stream())
                .toList();
    }
}
