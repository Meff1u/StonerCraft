package net.meffiu.stonercraft.client.compat.jade;

import java.util.Optional;
import net.meffiu.stonercraft.block.entity.AbstractDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.AbstractElectricDryingBlockEntity;
import net.meffiu.stonercraft.compat.jade.DryingDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/**
 * Each flower on a drying rack or in a dryer with its drying progress. Uses the exact progress from
 * the server when Jade is installed there, otherwise the stepped copy the client already has.
 */
public enum DryingComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String DRYING_KEY = "jade.stonercraft.drying";
    public static final String DRIED_KEY = "jade.stonercraft.dried";
    public static final String RAIN_KEY = "jade.stonercraft.drying_paused";
    public static final String NO_POWER_KEY = "jade.stonercraft.drying_no_power";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof AbstractDryingBlockEntity dryer)) {
            return;
        }
        // The dryer is a container, so Jade would list its items a second time
        tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
        IThemeHelper theme = IThemeHelper.get();
        Optional<DryingDataProvider.Data> data = DryingDataProvider.INSTANCE.decodeFromData(accessor);

        // Two flowers per line when there are many, so the tooltip stays short
        int perLine = dryer.getItems().size() > 4 ? 2 : 1;
        int shown = 0;
        boolean anyDrying = false;
        for (int slot = 0; slot < dryer.getItems().size(); slot++) {
            ItemStack stack = dryer.getItems().get(slot);
            if (stack.isEmpty()) {
                continue;
            }

            Component status;
            if (dryer.canProcess(stack)) {
                anyDrying = true;
                int index = slot;
                int progress = data.map(d -> d.progress().get(index)).orElseGet(() -> dryer.getDryingProgress(index));
                int percent = progress * 100 / dryer.processingTime(stack);
                status = Component.translatable(DRYING_KEY, theme.info(percent + "%"));
            } else {
                status = theme.success(Component.translatable(DRIED_KEY));
            }
            if (shown++ % perLine == 0) {
                tooltip.add(JadeUI.smallItem(stack));
            } else {
                tooltip.append(JadeUI.smallItem(stack));
            }
            tooltip.append(JadeUI.text(status));
        }

        if (anyDrying && data.map(DryingDataProvider.Data::paused).orElseGet(dryer::isDryingPaused)) {
            String key = dryer instanceof AbstractElectricDryingBlockEntity ? NO_POWER_KEY : RAIN_KEY;
            tooltip.add(theme.warning(Component.translatable(key)));
        }
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.DRYING;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
