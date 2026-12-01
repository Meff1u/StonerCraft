package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.compat.jade.GrowboxDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * The plant inside a growbox, why the box waits and the harvest ready to take; quality, tank, fertilizers
 * and pollination while Jade's details key is held. Needs Jade on the server.
 */
public enum GrowboxComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String SEEDS_KEY = "jade.stonercraft.growbox_seeds";
    public static final String OUTPUT_KEY = "jade.stonercraft.growbox_output";
    public static final String FERTILIZER_STOCK_KEY = "jade.stonercraft.growbox_fertilizer_stock";
    private static final String MATURE_KEY = "tooltip.jade.crop_mature";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        GrowboxDataProvider.INSTANCE.decodeFromData(accessor).ifPresent(data -> {
            IThemeHelper theme = IThemeHelper.get();
            data.plant().ifPresent(plant -> {
                tooltip.add(Component.translatable(HempStrain.TOOLTIP_KEY,
                        HempStrain.geneticsName(plant.mother(), plant.father().orElse(null))));
                Component stageName = Component.translatable(plant.stage().translationKey());
                Component growth = plant.stage().isRipe()
                        ? theme.success(Component.translatable(MATURE_KEY))
                        : theme.info(plant.percent() + "%");
                tooltip.add(Component.translatable(HempPlantComponentProvider.GROWTH_KEY, growth, stageName));
            });

            GrowboxBlockEntity.Status status = data.status();
            if (status != GrowboxBlockEntity.Status.GROWING) {
                Component line = Component.translatable(status.translationKey());
                tooltip.add(status == GrowboxBlockEntity.Status.EMPTY ? theme.info(line) : theme.warning(line));
            }

            if (data.output() > 0) {
                tooltip.add(Component.translatable(OUTPUT_KEY, theme.success(String.valueOf(data.output()))));
            }
            if (!accessor.showDetails()) {
                return;
            }

            data.plant().ifPresent(plant -> tooltip.add(
                    Component.translatable(HempPlantComponentProvider.EXPECTED_QUALITY_KEY, plant.expectedQuality().displayName())));
            data.plant().ifPresent(plant ->
                    HempPlantComponentProvider.appendTraits(tooltip, plant.mother(), plant.father().orElse(null)));
            Component water = Component.literal(data.water() + "/" + GrowboxBlockEntity.MAX_WATER);
            tooltip.add(Component.translatable(GrowPotComponentProvider.WATER_KEY, data.water() > 0 ? theme.info(water) : theme.warning(water)));
            data.plant().ifPresent(plant -> {
                tooltip.add(Component.translatable(HempPlantComponentProvider.FERTILIZER_KEY,
                        HempPlantComponentProvider.fertilizerMark(Fertilizer.GROWTH, plant.fedGrowth()),
                        HempPlantComponentProvider.fertilizerMark(Fertilizer.BLOOM, plant.fedBloom())));
                HempPlantComponentProvider.appendPollination(tooltip, plant.stage(), plant.mother(), plant.pollen(), plant.pollenTaken());
            });
            if (data.seeds() > 0) {
                tooltip.add(Component.translatable(SEEDS_KEY, theme.info(String.valueOf(data.seeds()))));
            }
            if (data.growthFertilizer() > 0 || data.bloomFertilizer() > 0) {
                tooltip.add(Component.translatable(FERTILIZER_STOCK_KEY,
                        stock(Fertilizer.GROWTH, data.growthFertilizer()), stock(Fertilizer.BLOOM, data.bloomFertilizer())));
            }
        });
    }

    private static Component stock(Fertilizer fertilizer, int count) {
        return Component.translatable(fertilizer.translationKey()).append(" ×" + count);
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.GROWBOX;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
