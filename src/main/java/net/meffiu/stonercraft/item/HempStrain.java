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
 * to flowers and dried flowers. {@link StrainTraits} says how it differs from the others.
 */
public enum HempStrain implements StringRepresentable, TooltipProvider {
    // Traits: growth, flowering, flower bonus, effect time, smoke harshness, paranoia
    // Plains is mild and all-round, highland fast and heavy, savanna a big harvest, jungle slow and long-lasting
    PLAINS("plains", ChatFormatting.YELLOW, new StrainTraits(1.0f, 1.0f, 0, 1.0f, 0.75f, 0.6f)),
    HIGHLAND("highland", ChatFormatting.LIGHT_PURPLE, new StrainTraits(1.15f, 1.35f, -1, 1.25f, 1.35f, 1.2f)),
    SAVANNA("savanna", ChatFormatting.RED, new StrainTraits(1.15f, 0.75f, 2, 0.8f, 1.0f, 1.0f)),
    JUNGLE("jungle", ChatFormatting.AQUA, new StrainTraits(0.9f, 0.7f, 0, 1.5f, 1.0f, 1.3f));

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
    private final StrainTraits traits;

    HempStrain(String serializedName, ChatFormatting color, StrainTraits traits) {
        this.serializedName = serializedName;
        this.color = color;
        this.traits = traits;
    }

    /** Traits of the pure strain; see {@link StrainTraits#of} for hybrids. */
    public StrainTraits traits() {
        return traits;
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
        HempStrain father = components.get(ModDataComponents.HEMP_FATHER);
        consumer.accept(Component.translatable(TOOLTIP_KEY, geneticsName(this, father)).withStyle(ChatFormatting.GRAY));
        if (components.get(ModDataComponents.SHOWS_STRAIN_TRAITS) != null) {
            StrainTraits.of(this, father).describe()
                    .forEach(line -> consumer.accept(line.copy().withStyle(ChatFormatting.DARK_GRAY)));
        }
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
