package net.meffiu.stonercraft.client.compat.jade;

import java.util.Optional;
import java.util.Set;

import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.GrowthLight;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.compat.jade.HempPlantDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * Strain (with the father of a hybrid), growth, quality and problems of a hemp plant; care and
 * pollination while Jade's details key is held. Replaces Jade's crop progress line, which only counts
 * stages. The exact progress, quality and pause need Jade on the server and are skipped without it.
 */
public enum HempPlantComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String GROWTH_KEY = "jade.stonercraft.growth";
    public static final String EXPECTED_QUALITY_KEY = "jade.stonercraft.expected_quality";
    public static final String LIGHT_KEY = "jade.stonercraft.light";
    public static final String GOOD_LIGHT_SHARE_KEY = "jade.stonercraft.good_light_share";
    public static final String HYDRATED_SHARE_KEY = "jade.stonercraft.hydrated_share";
    public static final String CHECKS_KEY = "jade.stonercraft.growth_checks";
    public static final String NEEDS_POT_KEY = "jade.stonercraft.premium_needs_pot";
    public static final String POT_CHECK_KEY = "jade.stonercraft.pot_check";
    public static final String FERTILIZER_KEY = "jade.stonercraft.fertilizer";
    public static final String POLLINATED_KEY = "jade.stonercraft.pollinated";
    public static final String SEEDS_KEY = "jade.stonercraft.seeds";
    public static final String POLLEN_LEFT_KEY = "jade.stonercraft.pollen_left";
    private static final String FED_MARK = " ✔";
    private static final String NOT_FED_MARK = " ✘";
    private static final String MATURE_KEY = "tooltip.jade.crop_mature";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        IThemeHelper theme = IThemeHelper.get();
        // Both halves carry the stage and strain, so the block state is enough for these lines
        BlockState state = accessor.getBlockState();
        HempStrain strain = state.getValue(HempPlantBlock.STRAIN);
        HempGrowthStage stage = HempPlantBlock.stageOf(state);
        Optional<HempPlantDataProvider.Data> data = HempPlantDataProvider.INSTANCE.decodeFromData(accessor);

        // The father lives in the block entity, so without Jade on the server only the mother shows
        HempStrain father = data.flatMap(HempPlantDataProvider.Data::father).orElse(null);
        tooltip.add(Component.translatable(HempStrain.TOOLTIP_KEY, HempStrain.geneticsName(strain, father)));

        tooltip.remove(JadeIds.MC_CROP_PROGRESS);
        Component stageName = Component.translatable(stage.translationKey());
        if (stage.isRipe()) {
            tooltip.add(Component.translatable(GROWTH_KEY, theme.success(Component.translatable(MATURE_KEY)), stageName));
        } else {
            int progress = data.map(HempPlantDataProvider.Data::progress).orElse(0);
            Set<Fertilizer> fed = data.map(HempPlantDataProvider.Data::fed).orElse(Set.of());
            // Rounded down, so only a ripe plant shows 100%
            int percent = (int) (stage.overallProgress(StrainTraits.of(strain, father), fed, progress) * 100);
            tooltip.add(Component.translatable(GROWTH_KEY, theme.info(percent + "%"), stageName));
        }

        if (accessor.showDetails()) {
            appendTraits(tooltip, strain, father);
        }

        BlockState soil = accessor.getLevel().getBlockState(HempPlantBlock.lowerPos(accessor.getPosition(), state).below());
        boolean potted = soil.getBlock() instanceof GrowPotBlock;
        // An empty pot is a problem, so it shows without the details key
        if (potted && (accessor.showDetails() || soil.getValue(GrowPotBlock.WATER) == 0)) {
            tooltip.add(GrowPotComponentProvider.waterLine(soil));
        }

        data.ifPresent(plant -> {
            // A ripe plant no longer ticks, so its quality is final
            String qualityKey = stage.isRipe() ? HempQuality.TOOLTIP_KEY : EXPECTED_QUALITY_KEY;
            tooltip.add(Component.translatable(qualityKey, plant.expectedQuality().displayName()));
            plant.pause().ifPresent(pause -> tooltip.add(theme.warning(Component.translatable(pause.translationKey()))));
            if (!accessor.showDetails()) {
                return;
            }

            // Only when the soil is the single thing between the plant and the top tier
            if (!potted && HempQuality.fromCare(
                    plant.totalTicks(), plant.goodLightTicks(), plant.hydratedTicks(), true) == HempQuality.HIGH) {
                tooltip.add(theme.warning(Component.translatable(NEEDS_POT_KEY)));
            }
            // Darkness already shows as a growth pause
            GrowthLight light = plant.light();
            if (!stage.isRipe() && light.canGrow()) {
                Component lightName = Component.translatable(light.translationKey());
                tooltip.add(Component.translatable(LIGHT_KEY, light.isGood() ? theme.success(lightName) : theme.warning(lightName)));
            }
            tooltip.add(Component.translatable(FERTILIZER_KEY,
                    fertilizerMark(Fertilizer.GROWTH, plant.fedGrowth()), fertilizerMark(Fertilizer.BLOOM, plant.fedBloom())));
            appendPollination(tooltip, stage, strain, plant.pollen(), plant.pollenTaken());
            appendCare(tooltip, plant, potted);
        });
    }

    // What the seeds of a pollinated plant will be, and how much pollen a brush can still take
    static void appendPollination(ITooltip tooltip, HempGrowthStage stage, HempStrain mother, Optional<HempStrain> pollen, int pollenTaken) {
        IThemeHelper theme = IThemeHelper.get();
        pollen.ifPresent(strain -> {
            tooltip.add(Component.translatable(POLLINATED_KEY, strain.displayName()));
            tooltip.add(Component.translatable(SEEDS_KEY, HempStrain.geneticsName(mother, strain)));
        });
        if (stage.isBlooming()) {
            int left = Math.max(0, HempPollen.POLLEN_PER_PLANT - pollenTaken);
            Component count = Component.literal(left + "/" + HempPollen.POLLEN_PER_PLANT);
            tooltip.add(Component.translatable(POLLEN_LEFT_KEY, left > 0 ? theme.info(count) : theme.warning(count)));
        }
    }

    static void appendTraits(ITooltip tooltip, HempStrain mother, @Nullable HempStrain father) {
        StrainTraits.of(mother, father).describe().forEach(tooltip::add);
    }

    static Component fertilizerMark(Fertilizer fertilizer, boolean fed) {
        IThemeHelper theme = IThemeHelper.get();
        Component mark = Component.translatable(fertilizer.translationKey()).append(fed ? FED_MARK : NOT_FED_MARK);
        return fed ? theme.success(mark) : theme.info(mark);
    }

    // Each line shows where the plant stands and what the next quality tier asks for
    private static void appendCare(ITooltip tooltip, HempPlantDataProvider.Data plant, boolean potted) {
        int total = plant.totalTicks();
        if (total > 0) {
            int light = plant.goodLightTicks() * 100 / total;
            int water = plant.hydratedTicks() * 100 / total;
            boolean needsMedium = water < HempQuality.MEDIUM_MIN_HYDRATED;
            tooltip.add(careLine(GOOD_LIGHT_SHARE_KEY, light, HempQuality.HIGH_MIN_LIT, HempQuality.HIGH));
            tooltip.add(careLine(HYDRATED_SHARE_KEY, water,
                    needsMedium ? HempQuality.MEDIUM_MIN_HYDRATED : HempQuality.HIGH_MIN_HYDRATED,
                    needsMedium ? HempQuality.MEDIUM : HempQuality.HIGH));
        }
        IThemeHelper theme = IThemeHelper.get();
        Component checks = total >= HempQuality.HIGH_MIN_TICKS
                ? theme.success(Component.literal(String.valueOf(total)))
                : theme.warning(Component.literal(String.valueOf(total)));
        tooltip.add(Component.translatable(CHECKS_KEY, checks, HempQuality.HIGH_MIN_TICKS));
        tooltip.add(Component.translatable(POT_CHECK_KEY,
                potted ? theme.success(Component.literal(FED_MARK.strip())) : theme.warning(Component.literal(NOT_FED_MARK.strip()))));
    }

    private static Component careLine(String key, int percent, int needed, HempQuality tier) {
        IThemeHelper theme = IThemeHelper.get();
        Component share = Component.literal(percent + "%");
        return Component.translatable(key, percent >= needed ? theme.success(share) : theme.warning(share),
                tier.displayName(), needed + "%");
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.HEMP_PLANT;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
