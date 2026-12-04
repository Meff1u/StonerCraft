package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * What a puff or eaten hemp does; puffs are shared by joints, the bong and the vaporizer. Strength builds on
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
        int ticks = ServerConfig.get(user.level()).effectTicks(quality == HempQuality.HIGH ? TICKS_PER_PUFF_HIGH : TICKS_PER_PUFF);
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

    /**
     * A night (or a couch-locked day) slept through outlasts any high, but vanilla neither ticks effects
     * nor advances game time while skipping it, so the high is cleared here. Dry mouth stays: waking up
     * thirsty is the point of it.
     */
    public static void sleepOff(ServerPlayer player) {
        for (HempStrain strain : HempStrain.values()) {
            player.removeEffect(effectOf(strain));
        }
        player.removeEffect(ModEffects.NIRVANA);
        player.removeEffect(ModEffects.MUNCHIES);
        player.removeEffect(ModEffects.COUGH);
        player.removeEffect(ModEffects.UNEASE);
        player.removeEffect(ModEffects.BAD_TRIP);
        player.removeAttached(ModAttachments.SMOKE_INTENSITY);
        player.removeAttached(ModAttachments.SMOKE_EXCESS);
        player.removeAttached(ModAttachments.COUGH_FIT);
        player.removeAttached(ModAttachments.PENDING_DOSES);
        player.removeAttached(ModAttachments.EDIBLE_POINTS);
    }

    /**
     * Eaten hemp kicking in: the level comes from the points of everything eaten, the time adds up.
     * Food alone never leads to Nirvana; the next puff can.
     */
    static void applyEdible(LivingEntity user, DataComponentGetter food, Edibles.Kind kind) {
        HempStrain strain = food.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        HempQuality quality = food.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW);
        ServerConfig config = ServerConfig.get(user.level());
        int maxTicks = config.effectTicks(Edibles.MAX_TICKS);
        float time = config.effectTicks(kind.ticks());
        if (quality == HempQuality.HIGH) {
            time *= Edibles.DURATION_MULTIPLIER_HIGH;
        }
        if (food.get(ModDataComponents.HEMP_CURED) != null) {
            time *= CURED_DURATION_MULTIPLIER;
        }
        HempStrain father = HempStrain.fatherOf(strain, food.get(ModDataComponents.HEMP_FATHER));
        int ticks = Math.min(maxTicks, Math.round(time * StrainTraits.of(strain, father).effectDuration()));
        extend(user, ModEffects.MUNCHIES, 0, ticks, maxTicks);
        if (user.hasEffect(ModEffects.NIRVANA)) {
            return;
        }
        int level = Edibles.addPoints(user, strain, kind.points(), maxAmplifier(quality));
        extend(user, effectOf(strain), level, ticks, maxTicks);
        if (father != null) {
            extend(user, effectOf(father), fatherAmplifier(level), fatherTicks(level, ticks), maxTicks);
        }
    }

    /** All four strain effects at level III merge into Nirvana. */
    private static void tryReachNirvana(LivingEntity user) {
        if (!ServerConfig.get().nirvana()) {
            return;
        }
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
        user.removeEffect(ModEffects.DRY_MOUTH);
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
        int amplifier = current == null
                ? 0
                : Math.max(current.getAmplifier(), Math.min(current.getAmplifier() + 1, maxAmplifier));
        addTime(user, effect, current, amplifier, ticks, ServerConfig.get(user.level()).effectTicks(MAX_TICKS));
    }

    /** Raises the effect to the given level and extends the time, never weakening a stronger effect. */
    private static void extend(LivingEntity user, Holder<MobEffect> effect, int amplifier, int ticks, int maxTicks) {
        MobEffectInstance current = user.getEffect(effect);
        addTime(user, effect, current, current == null ? amplifier : Math.max(current.getAmplifier(), amplifier),
                ticks, maxTicks);
    }

    // The limit stops growth only: a longer effect from elsewhere is never cut
    private static void addTime(LivingEntity user, Holder<MobEffect> effect, @Nullable MobEffectInstance current,
            int amplifier, int ticks, int maxTicks) {
        int duration = ticks;
        if (current != null) {
            duration = current.isInfiniteDuration()
                    ? current.getDuration()
                    : Math.max(current.getDuration(), Math.min(current.getDuration() + ticks, maxTicks));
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
