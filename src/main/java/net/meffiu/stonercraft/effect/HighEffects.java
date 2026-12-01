package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * What a puff does to the smoker; shared by joints and, later, the bong. Strength builds on
 * the effect the smoker already has, so mixing joints or switching to a bong just stacks.
 */
public final class HighEffects {
    public static final int TICKS_PER_PUFF = 30 * 20;
    public static final int TICKS_PER_PUFF_HIGH = 45 * 20;
    public static final int MAX_TICKS = 4 * 60 * 20;
    public static final float CURED_DURATION_MULTIPLIER = 1.25f;
    // Nirvana: all four strain effects at level III, fixed 3 minutes, then 1 minute of Mellow I
    public static final int NIRVANA_AMPLIFIER = 2;
    public static final int NIRVANA_TICKS = 3 * 60 * 20;
    public static final int SOFT_LANDING_TICKS = 60 * 20;

    private HighEffects() {
    }

    /** One puff of a flower or joint; genetics, quality and curing come from its components. */
    public static void applyPuff(LivingEntity user, DataComponentGetter flower) {
        HempStrain strain = flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        HempQuality quality = flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW);
        int ticks = quality == HempQuality.HIGH ? TICKS_PER_PUFF_HIGH : TICKS_PER_PUFF;
        if (flower.get(ModDataComponents.HEMP_CURED) != null) {
            ticks = Math.round(ticks * CURED_DURATION_MULTIPLIER);
        }
        HempStrain father = HempStrain.fatherOf(strain, flower.get(ModDataComponents.HEMP_FATHER));
        ticks = Math.round(ticks * StrainTraits.of(strain, father).effectDuration());
        build(user, ModEffects.MUNCHIES, 0, ticks);
        if (user.hasEffect(ModEffects.NIRVANA)) {
            // Nirvana has a fixed length; the way back starts after it ends
            return;
        }
        int cap = maxAmplifier(quality);
        build(user, effectOf(strain), cap, ticks);
        if (father != null) {
            build(user, effectOf(father), fatherAmplifier(cap), fatherTicks(cap, ticks));
        }
        tryReachNirvana(user);
    }

    /** All four strain effects at level III merge into Nirvana. */
    private static void tryReachNirvana(LivingEntity user) {
        for (HempStrain strain : HempStrain.values()) {
            MobEffectInstance effect = user.getEffect(effectOf(strain));
            if (effect == null || effect.getAmplifier() < NIRVANA_AMPLIFIER) {
                return;
            }
        }
        for (HempStrain strain : HempStrain.values()) {
            user.removeEffect(effectOf(strain));
        }
        // Nirvana leaves no room for a bad trip
        user.removeEffect(ModEffects.UNEASE);
        user.removeEffect(ModEffects.BAD_TRIP);
        user.addEffect(new MobEffectInstance(ModEffects.NIRVANA, NIRVANA_TICKS));
    }

    /** Called once Nirvana runs out on its own (not after milk or death). */
    public static void softLanding(LivingEntity user) {
        user.addEffect(new MobEffectInstance(ModEffects.MELLOW, SOFT_LANDING_TICKS));
    }

    /** The father comes through one level weaker than the mother's cap. */
    public static int fatherAmplifier(int cap) {
        return Math.max(0, cap - 1);
    }

    /** Below level I the father's effect cannot be weaker, so it is shorter instead. */
    public static int fatherTicks(int cap, int ticks) {
        return cap > 0 ? ticks : ticks / 2;
    }

    /** Adds one level up to the cap and extends the time, never weakening a stronger effect. */
    private static void build(LivingEntity user, Holder<MobEffect> effect, int maxAmplifier, int ticks) {
        MobEffectInstance current = user.getEffect(effect);
        int amplifier = 0;
        int duration = ticks;
        if (current != null) {
            amplifier = Math.max(current.getAmplifier(), Math.min(current.getAmplifier() + 1, maxAmplifier));
            duration = current.isInfiniteDuration()
                    ? current.getDuration()
                    : Math.max(current.getDuration(), Math.min(current.getDuration() + ticks, MAX_TICKS));
        }
        user.addEffect(new MobEffectInstance(effect, duration, amplifier));
    }

    public static Holder<MobEffect> effectOf(HempStrain strain) {
        return switch (strain) {
            case PLAINS -> ModEffects.MELLOW;
            case HIGHLAND -> ModEffects.COUCH_LOCK;
            case SAVANNA -> ModEffects.RUSH;
            case JUNGLE -> ModEffects.TRIP;
        };
    }

    /** Quality caps the level: common I, fine II, premium III. */
    public static int maxAmplifier(HempQuality quality) {
        return switch (quality) {
            case LOW -> 0;
            case MEDIUM -> 1;
            case HIGH -> 2;
        };
    }
}
