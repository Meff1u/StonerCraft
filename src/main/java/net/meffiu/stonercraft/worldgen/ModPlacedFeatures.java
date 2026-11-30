package net.meffiu.stonercraft.worldgen;

import java.util.List;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.TrapezoidInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class ModPlacedFeatures {
    // Plains strain is common on open plains and rare in forests and along rivers
    public static final ResourceKey<PlacedFeature> WILD_HEMP_PLAINS_COMMON = key("wild_hemp_plains_common");
    public static final ResourceKey<PlacedFeature> WILD_HEMP_PLAINS_RARE = key("wild_hemp_plains_rare");
    public static final ResourceKey<PlacedFeature> WILD_HEMP_HIGHLAND = key("wild_hemp_highland");
    public static final ResourceKey<PlacedFeature> WILD_HEMP_SAVANNA = key("wild_hemp_savanna");
    public static final ResourceKey<PlacedFeature> WILD_HEMP_JUNGLE = key("wild_hemp_jungle");

    // Tuning: one patch per N chunks on average, plants per patch, horizontal spread from the patch center
    private static final int COMMON_RARITY = 24;
    private static final int RARE_RARITY = 48;
    // Jungle is the only home of its strain, so it is less rare than other "rare" spots
    private static final int JUNGLE_RARITY = 32;
    private static final int PATCH_MIN = 3;
    private static final int PATCH_MAX = 6;
    private static final int PATCH_SPREAD = 5;

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        register(context, WILD_HEMP_PLAINS_COMMON, HempStrain.PLAINS, COMMON_RARITY);
        register(context, WILD_HEMP_PLAINS_RARE, HempStrain.PLAINS, RARE_RARITY);
        register(context, WILD_HEMP_HIGHLAND, HempStrain.HIGHLAND, COMMON_RARITY);
        register(context, WILD_HEMP_SAVANNA, HempStrain.SAVANNA, COMMON_RARITY);
        register(context, WILD_HEMP_JUNGLE, HempStrain.JUNGLE, JUNGLE_RARITY);
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, HempStrain strain, int rarity) {
        Holder<Feature> feature = context.lookup(Registries.FEATURE).getOrThrow(ModFeatures.WILD_HEMP.get(strain));
        context.register(key, new PlacedFeature(feature, patch(rarity)));
    }

    /**
     * Since 26.3 a patch is built from placement modifiers (no random_patch feature). Each attempt is
     * moved sideways and snapped back to the surface, so every attempt can actually land a plant and the
     * patch size stays close to the 3-6 count. Leaves are ignored, so in forests plants grow under trees.
     * Our feature runs after vanilla grass, so it may replace grass and ferns (dense jungle floors are
     * fully covered), but never water.
     */
    private static List<PlacementModifier> patch(int rarity) {
        return List.of(
                RarityFilter.onAverageOnceEvery(rarity),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome(),
                CountPlacement.of(UniformInt.of(PATCH_MIN, PATCH_MAX)),
                OffsetPlacement.horizontal(TrapezoidInt.triangle(PATCH_SPREAD)),
                PlacementUtils.HEIGHTMAP_NO_LEAVES,
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.replaceable(),
                        BlockPredicate.noFluid(),
                        BlockPredicate.wouldSurvive(ModBlocks.WILD_HEMP)
                ))
        );
    }

    private static ResourceKey<PlacedFeature> key(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, StonerCraft.id(name));
    }
}
