package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.WildHempBlock;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Strain of wild hemp, so players can tell what they will get before harvesting. */
public enum WildHempComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        HempStrain strain = accessor.getBlockState().getValue(WildHempBlock.STRAIN);
        tooltip.add(Component.translatable(HempStrain.TOOLTIP_KEY, strain.displayName()));
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.WILD_HEMP;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
