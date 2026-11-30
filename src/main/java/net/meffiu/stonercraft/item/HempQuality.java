package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/** Quality of a hemp flower, decided at harvest by how well the plant was cared for. */
public enum HempQuality implements StringRepresentable, TooltipProvider {
    LOW("low", ChatFormatting.GRAY),
    MEDIUM("medium", ChatFormatting.GREEN),
    HIGH("high", ChatFormatting.GOLD);

    public static final String TOOLTIP_KEY = "tooltip.stonercraft.quality";

    // Shares of the recorded random ticks, in percent
    public static final int MEDIUM_MIN_HYDRATED = 75;
    public static final int HIGH_MIN_HYDRATED = 90;
    // Only sun and grow lamps count, so a pot under the open sky without a lamp stays around 58%
    public static final int HIGH_MIN_LIT = 80;
    // Rushing a plant with bone meal leaves too few ticks to earn the top tier
    public static final int HIGH_MIN_TICKS = 15;

    public static final Codec<HempQuality> CODEC = StringRepresentable.fromEnum(HempQuality::values);
    private static final IntFunction<HempQuality> BY_ID =
            ByIdMap.continuous(HempQuality::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, HempQuality> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, HempQuality::ordinal);

    private final String serializedName;
    private final ChatFormatting color;

    HempQuality(String serializedName, ChatFormatting color) {
        this.serializedName = serializedName;
        this.color = color;
    }

    /**
     * Quality of a plant that recorded the given random ticks while growing.
     * The top tier also needs growing equipment ({@code premiumAllowed}): open farmland stops at medium.
     */
    public static HempQuality fromCare(int totalTicks, int goodLightTicks, int hydratedTicks, boolean premiumAllowed) {
        if (totalTicks <= 0 || !reaches(hydratedTicks, totalTicks, MEDIUM_MIN_HYDRATED)) {
            return LOW;
        }
        boolean high = premiumAllowed
                && totalTicks >= HIGH_MIN_TICKS
                && reaches(hydratedTicks, totalTicks, HIGH_MIN_HYDRATED)
                && reaches(goodLightTicks, totalTicks, HIGH_MIN_LIT);
        return high ? HIGH : MEDIUM;
    }

    private static boolean reaches(int ticks, int totalTicks, int percent) {
        return ticks * 100L >= (long) totalTicks * percent;
    }

    public String translationKey() {
        return "quality.stonercraft." + serializedName;
    }

    /** The name in this quality's own colour. */
    public Component displayName() {
        return Component.translatable(translationKey()).withStyle(color);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.translatable(TOOLTIP_KEY, displayName()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
