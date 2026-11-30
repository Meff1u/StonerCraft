package net.meffiu.stonercraft.client.compat.jade;

import java.util.Optional;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.meffiu.stonercraft.compat.jade.DryingRackDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/**
 * One line per hanging flower with its drying progress. Uses the exact progress from the server
 * when Jade is installed there, otherwise the stepped copy the client already has.
 */
public enum DryingRackComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String DRYING_KEY = "jade.stonercraft.drying";
    public static final String DRIED_KEY = "jade.stonercraft.dried";
    public static final String PAUSED_KEY = "jade.stonercraft.drying_paused";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof DryingRackBlockEntity rack)) {
            return;
        }
        IThemeHelper theme = IThemeHelper.get();
        Optional<DryingRackDataProvider.Data> data = DryingRackDataProvider.INSTANCE.decodeFromData(accessor);

        boolean anyDrying = false;
        for (int slot = 0; slot < DryingRackBlockEntity.SLOTS; slot++) {
            ItemStack stack = rack.getItems().get(slot);
            if (stack.isEmpty()) {
                continue;
            }

            Component status;
            if (DryingRackBlockEntity.canDry(stack)) {
                anyDrying = true;
                int index = slot;
                int progress = data.map(d -> d.progress().get(index)).orElseGet(() -> rack.getDryingProgress(index));
                int percent = progress * 100 / DryingRackBlockEntity.DRYING_TIME;
                status = Component.translatable(DRYING_KEY, theme.info(percent + "%"));
            } else {
                status = theme.success(Component.translatable(DRIED_KEY));
            }
            tooltip.add(JadeUI.smallItem(stack));
            tooltip.append(JadeUI.text(status));
        }

        if (anyDrying && data.map(DryingRackDataProvider.Data::paused).orElseGet(rack::isDryingPaused)) {
            tooltip.add(theme.warning(Component.translatable(PAUSED_KEY)));
        }
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.DRYING_RACK;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
