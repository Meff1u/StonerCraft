package net.meffiu.stonercraft.client.compat.jade;

import java.util.Optional;
import net.meffiu.stonercraft.block.GrowthLight;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.compat.jade.HempPlantDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * Strain, growth and care of a hemp plant. Replaces Jade's crop progress line, which only counts
 * stages. The exact progress, quality and pause need Jade on the server and are skipped without it.
 */
public enum HempPlantComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String GROWTH_KEY = "jade.stonercraft.growth";
    public static final String EXPECTED_QUALITY_KEY = "jade.stonercraft.expected_quality";
    public static final String LIGHT_KEY = "jade.stonercraft.light";
    private static final String MATURE_KEY = "tooltip.jade.crop_mature";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        IThemeHelper theme = IThemeHelper.get();
        // Both halves carry the stage and strain, so the block state is enough for these lines
        BlockState state = accessor.getBlockState();
        HempStrain strain = state.getValue(HempPlantBlock.STRAIN);
        HempGrowthStage stage = HempPlantBlock.stageOf(state);
        Optional<HempPlantDataProvider.Data> data = HempPlantDataProvider.INSTANCE.decodeFromData(accessor);

        tooltip.add(Component.translatable(HempStrain.TOOLTIP_KEY, strain.displayName()));

        tooltip.remove(JadeIds.MC_CROP_PROGRESS);
        Component stageName = Component.translatable(stage.translationKey());
        if (stage.isRipe()) {
            tooltip.add(Component.translatable(GROWTH_KEY, theme.success(Component.translatable(MATURE_KEY)), stageName));
        } else {
            int progress = data.map(HempPlantDataProvider.Data::progress).orElse(0);
            // Rounded down, so only a ripe plant shows 100%
            int percent = (int) (stage.overallProgress(strain, progress) * 100);
            tooltip.add(Component.translatable(GROWTH_KEY, theme.info(percent + "%"), stageName));
        }

        data.ifPresent(plant -> {
            // A ripe plant no longer ticks, so its quality is final
            String qualityKey = stage.isRipe() ? HempQuality.TOOLTIP_KEY : EXPECTED_QUALITY_KEY;
            tooltip.add(Component.translatable(qualityKey, plant.expectedQuality().displayName()));
            // Darkness already shows as a growth pause
            GrowthLight light = plant.light();
            if (!stage.isRipe() && light.canGrow()) {
                Component lightName = Component.translatable(light.translationKey());
                tooltip.add(Component.translatable(LIGHT_KEY, light.isGood() ? theme.success(lightName) : theme.warning(lightName)));
            }
            plant.pause().ifPresent(pause -> tooltip.add(theme.warning(Component.translatable(pause.translationKey()))));
        });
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
