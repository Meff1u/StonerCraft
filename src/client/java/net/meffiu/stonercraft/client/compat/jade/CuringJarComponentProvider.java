package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.entity.CuringJarBlockEntity;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.HempCured;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/** The flowers in the jar, how many, and how far their curing got. */
public enum CuringJarComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String CURING_KEY = "jade.stonercraft.curing";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CuringJarBlockEntity jar) || jar.getLoad().isEmpty()) {
            return;
        }
        IThemeHelper theme = IThemeHelper.get();
        ItemStack load = jar.getLoad();
        Component status = jar.isCured()
                ? theme.success(Component.translatable(HempCured.TOOLTIP_KEY))
                : Component.translatable(CURING_KEY, theme.info(jar.getPercent() + "%"));
        tooltip.add(JadeUI.smallItem(load));
        tooltip.append(JadeUI.text(Component.literal(load.getCount() + "× ").append(status)));
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.CURING_JAR;
    }
}
