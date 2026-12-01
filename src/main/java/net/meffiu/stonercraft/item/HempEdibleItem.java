package net.meffiu.stonercraft.item;

import java.util.function.Consumer;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.effect.Edibles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Food made with hemp butter: eaten like any food, it takes effect later. */
public class HempEdibleItem extends Item {
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.edible";
    // Eating one of these does not count as the food that calms a bad trip
    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, StonerCraft.id("hemp_edibles"));

    private final Edibles.Kind kind;

    public HempEdibleItem(Edibles.Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Edibles.Kind kind() {
        return kind;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // Eating shrinks the stack, so keep what was eaten
        ItemStack eaten = stack.copyWithCount(1);
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (entity instanceof ServerPlayer player) {
            Edibles.eat(player, eaten);
        }
        return result;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }
}
