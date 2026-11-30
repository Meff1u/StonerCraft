package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/** Marks a flower cured in a jar: smoother to smoke and longer lasting. */
public enum HempCured implements TooltipProvider {
    INSTANCE;

    public static final String TOOLTIP_KEY = "tooltip.stonercraft.cured";
    public static final Codec<HempCured> CODEC = MapCodec.unitCodec(INSTANCE);
    public static final StreamCodec<ByteBuf, HempCured> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.AQUA));
    }
}
