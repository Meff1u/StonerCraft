package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.ChargerBlock;
import net.meffiu.stonercraft.block.entity.ChargerBlockEntity;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/** The item on a charger and how full it is. The block entity syncs the item. */
public enum ChargerComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String CHARGING_KEY = "jade.stonercraft.charger";
    public static final String EMPTY_KEY = "jade.stonercraft.charger.empty";
    public static final String NEEDS_ENERGY_KEY = "jade.stonercraft.charger.needs_energy";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof ChargerBlockEntity charger)) {
            return;
        }
        IThemeHelper theme = IThemeHelper.get();
        ItemStack item = charger.getItem();
        float charge = ChargerBlockEntity.chargeOf(item);
        if (charge < 0) {
            tooltip.add(theme.info(Component.translatable(EMPTY_KEY)));
            return;
        }
        Component percent = Component.literal(Math.round(charge * 100) + "%");
        tooltip.add(Component.translatable(CHARGING_KEY, item.getHoverName(), charge >= 1 ? theme.success(percent) : theme.info(percent)));
        // Redstone only charges our own items; an idle charger with anything else lacks piped-in energy
        if (charge < 1 && !item.is(ChargerBlockEntity.REDSTONE_CHARGEABLE) && !accessor.getBlockState().getValue(ChargerBlock.CHARGING)) {
            tooltip.add(theme.warning(Component.translatable(NEEDS_ENERGY_KEY)));
        }
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.CHARGER;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
