package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/** The water left in a grow pot. The block state is enough. */
public enum GrowPotComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String WATER_KEY = "jade.stonercraft.pot_water";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.add(waterLine(accessor.getBlockState()));
    }

    /** Also shown on the plant, which covers its pot. */
    static Component waterLine(BlockState pot) {
        IThemeHelper theme = IThemeHelper.get();
        int water = pot.getValue(GrowPotBlock.WATER);
        Component level = Component.literal(water + "/" + GrowPotBlock.MAX_WATER);
        return Component.translatable(WATER_KEY, water > 0 ? theme.info(level) : theme.warning(level));
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.GROW_POT;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
