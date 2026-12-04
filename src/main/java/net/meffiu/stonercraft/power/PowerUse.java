package net.meffiu.stonercraft.power;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.meffiu.stonercraft.config.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * The E per tick an electric device draws, before the server's energy multiplier. A component rather than lore,
 * so the tooltip can show the value the server actually uses.
 */
public record PowerUse(int energyPerTick) implements TooltipProvider {
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.power";
    public static final Codec<PowerUse> CODEC = ExtraCodecs.POSITIVE_INT.xmap(PowerUse::new, PowerUse::energyPerTick);
    public static final StreamCodec<ByteBuf, PowerUse> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(PowerUse::new, PowerUse::energyPerTick);

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        long effective = ServerConfig.displayed().energyPerTick(energyPerTick);
        consumer.accept(Component.translatable(TOOLTIP_KEY, effective).withStyle(ChatFormatting.GRAY));
    }
}
