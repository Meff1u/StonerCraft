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

/**
 * Hemp strain, born in wild hemp of a biome group and carried from seeds through the plant
 * to flowers and dried flowers. Highland plants flower fast but yield less, equatorial
 * ones flower slowly; savanna pays for it with a bigger harvest.
 */
public enum HempStrain implements StringRepresentable, TooltipProvider {
    PLAINS("plains", ChatFormatting.YELLOW, 1.0f, 0),
    HIGHLAND("highland", ChatFormatting.LIGHT_PURPLE, 1.25f, -1),
    SAVANNA("savanna", ChatFormatting.RED, 0.8f, 1),
    JUNGLE("jungle", ChatFormatting.AQUA, 0.7f, 0);

    /** Strain of items and blocks from before strains existed. */
    public static final HempStrain DEFAULT = PLAINS;
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.strain";

    public static final Codec<HempStrain> CODEC = StringRepresentable.fromEnum(HempStrain::values);
    private static final IntFunction<HempStrain> BY_ID =
            ByIdMap.continuous(HempStrain::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, HempStrain> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, HempStrain::ordinal);

    private final String serializedName;
    private final ChatFormatting color;
    private final float floweringSpeed;
    private final int flowerYieldBonus;

    HempStrain(String serializedName, ChatFormatting color, float floweringSpeed, int flowerYieldBonus) {
        this.serializedName = serializedName;
        this.color = color;
        this.floweringSpeed = floweringSpeed;
        this.flowerYieldBonus = flowerYieldBonus;
    }

    /** Growth speed multiplier in the flowering stages (above 1 = faster). */
    public float floweringSpeed() {
        return floweringSpeed;
    }

    /** Flowers added to (or taken from) a ripe harvest. */
    public int flowerYieldBonus() {
        return flowerYieldBonus;
    }

    public String translationKey() {
        return "strain.stonercraft." + serializedName;
    }

    /** The name in this strain's own colour. */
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
