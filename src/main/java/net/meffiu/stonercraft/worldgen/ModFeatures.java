package net.meffiu.stonercraft.worldgen;

import java.util.EnumMap;
import java.util.Map;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.WildHempBlock;
import net.meffiu.stonercraft.item.HempStrain;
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
    /** One wild hemp feature per strain: wild_hemp_plains, wild_hemp_highland, ... */
    public static final Map<HempStrain, ResourceKey<Feature>> WILD_HEMP = new EnumMap<>(HempStrain.class);

    static {
        for (HempStrain strain : HempStrain.values()) {
            WILD_HEMP.put(strain, key("wild_hemp_" + strain.getSerializedName()));
        }
    }

    public static void bootstrap(BootstrapContext<Feature> context) {
        // SimpleBlockFeature checks canSurvive, so the plant only lands on supports_vegetation blocks
        WILD_HEMP.forEach((strain, key) -> context.register(key, new SimpleBlockFeature(BlockStateProvider.of(
                ModBlocks.WILD_HEMP.defaultBlockState().setValue(WildHempBlock.STRAIN, strain)))));
    }

    private static ResourceKey<Feature> key(String name) {
        return ResourceKey.create(Registries.FEATURE, StonerCraft.id(name));
    }
}
