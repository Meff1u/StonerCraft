package net.meffiu.stonercraft.worldgen;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Features (since 26.3 there are no separate configured features: a feature instance is the config).
 * Patch shape and frequency live in {@link ModPlacedFeatures}.
 */
public class ModFeatures {
    public static final ResourceKey<Feature> WILD_HEMP = key("wild_hemp");

    public static void bootstrap(BootstrapContext<Feature> context) {
        // SimpleBlockFeature checks canSurvive, so the plant only lands on supports_vegetation blocks
        context.register(WILD_HEMP, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.WILD_HEMP)));
    }

    private static ResourceKey<Feature> key(String name) {
        return ResourceKey.create(Registries.FEATURE, StonerCraft.id(name));
    }
}
