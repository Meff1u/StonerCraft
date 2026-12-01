package net.meffiu.stonercraft.item;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import net.meffiu.stonercraft.loot.HempHarvestFunction;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * The numbers that set strains apart. A hybrid is the average of its parents in every one of them.
 * Nothing here is saved: it follows from the strain and father strain.
 *
 * @param growthSpeed    speed up to and including pre-flowering (above 1 = faster)
 * @param floweringSpeed speed of the two flowering stages (above 1 = faster)
 * @param flowerBonus    flowers added to a ripe harvest; a fraction is the chance of one more
 * @param effectDuration multiplier of the time a puff adds
 * @param harshness      multiplier of the cough chance
 * @param paranoia       multiplier of the bad trip chance
 */
public record StrainTraits(float growthSpeed, float floweringSpeed, float flowerBonus, float effectDuration, float harshness,
        float paranoia) {
    public static final String GROWTH_KEY = "tooltip.stonercraft.traits.growth";
    public static final String YIELD_KEY = "tooltip.stonercraft.traits.yield";
    public static final String HARSHNESS_KEY = "tooltip.stonercraft.traits.harshness";
    public static final String PARANOIA_KEY = "tooltip.stonercraft.traits.paranoia";

    /** Traits of a plant or flower; a null father (or the mother's own strain) means a pure strain. */
    public static StrainTraits of(HempStrain mother, @Nullable HempStrain father) {
        return father == null ? mother.traits() : mother.traits().average(father.traits());
    }

    private StrainTraits average(StrainTraits other) {
        return new StrainTraits(
                (growthSpeed + other.growthSpeed) / 2,
                (floweringSpeed + other.floweringSpeed) / 2,
                (flowerBonus + other.flowerBonus) / 2,
                (effectDuration + other.effectDuration) / 2,
                (harshness + other.harshness) / 2,
                (paranoia + other.paranoia) / 2);
    }

    /** Short lines for tooltips: growth, yield with effect time, harshness, paranoia. */
    public List<Component> describe() {
        float min = Math.max(HempHarvestFunction.MIN_RIPE_FLOWERS, HempHarvestFunction.FLOWERS_MIN + flowerBonus);
        float max = HempHarvestFunction.FLOWERS_MAX + flowerBonus;
        return List.of(
                Component.translatable(GROWTH_KEY, number(growthSpeed), number(floweringSpeed)),
                Component.translatable(YIELD_KEY, number(min) + "-" + number(max), number(effectDuration)),
                Component.translatable(HARSHNESS_KEY, number(harshness)),
                Component.translatable(PARANOIA_KEY, number(paranoia)));
    }

    // At most two decimals, without trailing zeros
    private static String number(float value) {
        return new BigDecimal(Float.toString(value)).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
