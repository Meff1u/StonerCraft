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
import org.jspecify.annotations.Nullable;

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
    public static final String HYBRID_TOOLTIP_KEY = "tooltip.stonercraft.strain.hybrid";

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

    /** Flowering speed of a plant: a hybrid flowers halfway between its parents. */
    public static float floweringSpeed(HempStrain mother, @Nullable HempStrain father) {
        return father == null ? mother.floweringSpeed : (mother.floweringSpeed + father.floweringSpeed) / 2;
    }

    /** Flowers added to (or taken from) a ripe harvest; a hybrid yields like its mother. */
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

    /** The father as stored on items: a father of the mother's own strain means a pure strain (null). */
    public static @Nullable HempStrain fatherOf(HempStrain mother, @Nullable HempStrain father) {
        return father == mother ? null : father;
    }

    /** The strain name of a mother and father: the pure name, or the hybrid's pair name with both parents, mother first. */
    public static Component geneticsName(HempStrain mother, @Nullable HempStrain father) {
        father = fatherOf(mother, father);
        if (father == null) {
            return mother.displayName();
        }
        return Component.translatable(HYBRID_TOOLTIP_KEY,
                Component.translatable(HempHybrid.of(mother, father).translationKey()).withStyle(mother.color),
                mother.displayName(), father.displayName());
    }

    // This component is the mother; the father component (if any) makes it a hybrid
    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        Component name = geneticsName(this, components.get(ModDataComponents.HEMP_FATHER));
        consumer.accept(Component.translatable(TOOLTIP_KEY, name).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
