package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.block.entity.CookingPotBlockEntity;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/** What the pot is doing; the flowers or butter inside while Jade's details key is held. */
public enum CookingPotComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String COOKING_KEY = "jade.stonercraft.cooking";
    public static final String NO_HEAT_KEY = "jade.stonercraft.cooking_no_heat";
    public static final String NEEDS_FLOWERS_KEY = "jade.stonercraft.cooking_needs_flowers";
    public static final String DONE_KEY = "jade.stonercraft.cooking_done";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CookingPotBlockEntity pot)) {
            return;
        }
        IThemeHelper theme = IThemeHelper.get();
        switch (pot.contents()) {
            case EMPTY -> {
            }
            case MILK -> tooltip.add(Component.translatable(NEEDS_FLOWERS_KEY));
            case COOKING -> {
                if (CookingPotBlock.isHeated(accessor.getLevel(), accessor.getPosition())) {
                    tooltip.add(Component.translatable(COOKING_KEY, theme.info(pot.getPercent() + "%")));
                } else {
                    tooltip.add(theme.warning(Component.translatable(NO_HEAT_KEY)));
                }
            }
            case DONE -> tooltip.add(theme.success(Component.translatable(DONE_KEY)));
        }

        ItemStack load = pot.getLoad();
        if (!accessor.showDetails() || load.isEmpty()) {
            return;
        }
        HempStrain strain = load.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        Component genetics = HempStrain.geneticsName(strain, load.get(ModDataComponents.HEMP_FATHER));
        tooltip.add(JadeUI.smallItem(load));
        tooltip.append(JadeUI.text(Component.literal(load.getCount() + "× ").append(genetics)));
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.COOKING_POT;
    }
}
