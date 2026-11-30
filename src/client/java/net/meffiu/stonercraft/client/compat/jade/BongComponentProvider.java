package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.entity.BongBlockEntity;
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

/** The water in the bong and the packed flower with its hits left. The client copy of the block entity is enough. */
public enum BongComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String WATER_KEY = "jade.stonercraft.bong_water";
    public static final String HITS_LEFT_KEY = "jade.stonercraft.bong_hits_left";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        IThemeHelper theme = IThemeHelper.get();
        BongBlock.Water water = accessor.getBlockState().getValue(BongBlock.WATER);
        Component waterName = Component.translatable(water.translationKey());
        tooltip.add(Component.translatable(WATER_KEY,
                water == BongBlock.Water.EMPTY ? theme.warning(waterName) : theme.info(waterName)));

        if (!(accessor.getBlockEntity() instanceof BongBlockEntity bong)) {
            return;
        }
        ItemStack load = bong.getLoad();
        if (!load.isEmpty()) {
            tooltip.add(JadeUI.smallItem(load));
            tooltip.append(JadeUI.text(Component.translatable(HITS_LEFT_KEY,
                    theme.info(String.valueOf(bong.getHitsLeft())), BongBlockEntity.HITS_PER_FLOWER)));
        }
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.BONG;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
