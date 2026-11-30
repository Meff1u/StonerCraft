package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.entity.AbstractElectricDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.compat.jade.GrowboxDataProvider;
import net.meffiu.stonercraft.compat.jade.PowerDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.power.PowerSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/** What powers an electric device: redstone, energy or nothing. Needs Jade on the server. */
public enum PowerComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String POWER_KEY = "jade.stonercraft.power";
    public static final String REDSTONE_KEY = "jade.stonercraft.power.redstone";
    public static final String ENERGY_KEY = "jade.stonercraft.power.energy";
    public static final String NONE_KEY = "jade.stonercraft.power.none";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        PowerDataProvider.INSTANCE.decodeFromData(accessor).ifPresent(source -> {
            if (!accessor.showDetails() && (source != PowerSource.NONE || alreadyReported(accessor))) {
                return;
            }
            IThemeHelper theme = IThemeHelper.get();
            Component value = switch (source) {
                case REDSTONE -> theme.info(Component.translatable(REDSTONE_KEY));
                case ENERGY -> theme.info(Component.translatable(ENERGY_KEY));
                case NONE -> theme.warning(Component.translatable(NONE_KEY));
            };
            tooltip.add(Component.translatable(POWER_KEY, value));
        });
    }

    // A cabinet with unfinished flowers and a growbox waiting for power say so themselves
    private static boolean alreadyReported(BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof AbstractElectricDryingBlockEntity dryer) {
            return dryer.hasDryingFlowers();
        }
        return accessor.getBlock() instanceof GrowboxBlock && GrowboxDataProvider.INSTANCE.decodeFromData(accessor)
                .map(data -> data.status() == GrowboxBlockEntity.Status.NO_POWER)
                .orElse(false);
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.POWER;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
