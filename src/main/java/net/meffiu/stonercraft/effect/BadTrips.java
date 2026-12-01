package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

/**
 * Overdoing it: a puff can bring on Unease, a short warning that food still stops. Another puff, or
 * letting it run out, starts the bad trip. No damage; food shortens it, milk and sleep end it.
 */
public final class BadTrips {
    // Excess rises by the tool's intensity on every puff and loses a point a minute
    public static final int EXCESS_DECAY_TICKS = 60 * 20;
    public static final float SAFE_EXCESS = 10.0f;
    public static final float BASE_CHANCE = 0.002f;
    public static final float CHANCE_PER_EXCESS = 0.025f;
    public static final float MAX_CHANCE = 0.3f;
    public static final float CHANCE_MULTIPLIER_LOW = 1.2f;
    public static final float CHANCE_MULTIPLIER_MEDIUM = 1.0f;
    public static final float CHANCE_MULTIPLIER_HIGH = 0.7f;
    public static final float CHANCE_MULTIPLIER_CURED = 0.7f;
    public static final float CHANCE_MULTIPLIER_DARK = 1.25f;
    public static final int DARK_BELOW_LIGHT = 8;
    public static final float CHANCE_MULTIPLIER_MONSTERS = 1.25f;
    public static final double MONSTER_RANGE = 16.0;

    public static final int UNEASE_TICKS = 20 * 20;
    // The trip grows with the excess (come-down included); plains keeps the part before the come-down shorter
    public static final int MIN_TICKS = 45 * 20;
    public static final int MAX_TICKS = 90 * 20;
    public static final int TICKS_PER_EXCESS = 5 * 20;
    public static final float PLAINS_DURATION_MULTIPLIER = 0.67f;
    public static final int PUFF_EXTENDS_TICKS = 10 * 20;
    public static final int FOOD_RELIEF_TICKS = 15 * 20;
    public static final int COME_DOWN_TICKS = 30 * 20;
    public static final int MUNCHIES_AFTER_TICKS = 60 * 20;
    public static final int BLEND_IN_TICKS = 2 * 20;

    // Every trip: slower (like Slowness I), slower mining and weaker hits (milder than vanilla Mining Fatigue
    // and Weakness I); no sprinting comes from PlayerMixin, the short fog from the client
    public static final double SPEED = -0.15;
    public static final double BREAK_SPEED = -0.4;
    public static final double ATTACK_DAMAGE = -3.0;
    // Highland pins the smoker to the chair: hidden Slowness II on top, renewed so that it ends with the trip
    public static final int HIGHLAND_SLOWNESS_AMPLIFIER = 1;
    private static final int SLOWNESS_REFRESH_TICKS = 20;
    private static final int SLOWNESS_TICKS = 2 * 20;

    private BadTrips() {
    }

    /**
     * Counts one puff or eaten dose, then starts, worsens or rolls for a bad trip. Only a puff
     * ({@code endsWarning}) turns a running Unease into the trip.
     */
    static void onDose(ServerLevel level, LivingEntity user, DataComponentGetter flower, float intensity,
            boolean endsWarning) {
        if (!(user instanceof ServerPlayer player)) {
            return;
        }
        long now = level.getGameTime();
        float excess = excess(player, now) + intensity;
        player.setAttached(ModAttachments.SMOKE_EXCESS, new ModAttachments.SmokeExcess(excess, now));
        if (!level.getGameRules().get(ModGameRules.BAD_TRIPS) || player.hasEffect(ModEffects.NIRVANA)) {
            return;
        }
        HempStrain strain = flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        MobEffectInstance trip = player.getEffect(ModEffects.BAD_TRIP);
        if (trip != null) {
            // A shorter instance than the current one changes nothing
            int duration = Math.min(trip.getDuration() + PUFF_EXTENDS_TICKS, scaled(MAX_TICKS, strainOf(player)));
            player.addEffect(new MobEffectInstance(ModEffects.BAD_TRIP, duration));
        } else if (player.hasEffect(ModEffects.UNEASE)) {
            if (endsWarning) {
                player.setAttached(ModAttachments.BAD_TRIP_STRAIN, strain);
                player.removeEffect(ModEffects.UNEASE);
                startTrip(player);
            }
        } else if (level.getRandom().nextFloat() < chance(level, player, flower, excess)) {
            player.setAttached(ModAttachments.BAD_TRIP_STRAIN, strain);
            player.addEffect(new MobEffectInstance(ModEffects.UNEASE, UNEASE_TICKS));
        }
    }

    private static float chance(ServerLevel level, ServerPlayer player, DataComponentGetter flower, float excess) {
        float chance = BASE_CHANCE + CHANCE_PER_EXCESS * Math.max(0.0f, excess - SAFE_EXCESS);
        chance *= switch (flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)) {
            case LOW -> CHANCE_MULTIPLIER_LOW;
            case MEDIUM -> CHANCE_MULTIPLIER_MEDIUM;
            case HIGH -> CHANCE_MULTIPLIER_HIGH;
        };
        if (flower.get(ModDataComponents.HEMP_CURED) != null) {
            chance *= CHANCE_MULTIPLIER_CURED;
        }
        HempStrain strain = flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        chance *= StrainTraits.of(strain, flower.get(ModDataComponents.HEMP_FATHER)).paranoia();
        if (level.getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition())) < DARK_BELOW_LIGHT) {
            chance *= CHANCE_MULTIPLIER_DARK;
        }
        if (!level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(MONSTER_RANGE), Monster::isAlive)
                .isEmpty()) {
            chance *= CHANCE_MULTIPLIER_MONSTERS;
        }
        return Math.min(MAX_CHANCE, chance);
    }

    private static float excess(ServerPlayer player, long now) {
        ModAttachments.SmokeExcess last = player.getAttached(ModAttachments.SMOKE_EXCESS);
        if (last == null) {
            return 0.0f;
        }
        return Math.max(0.0f, last.value() - (now - last.time()) / (float) EXCESS_DECAY_TICKS);
    }

    private static void startTrip(ServerPlayer player) {
        float over = Math.max(0.0f, excess(player, player.level().getGameTime()) - SAFE_EXCESS);
        int ticks = Math.min(MAX_TICKS, MIN_TICKS + Math.round(over * TICKS_PER_EXCESS));
        player.addEffect(new MobEffectInstance(ModEffects.BAD_TRIP, scaled(ticks, strainOf(player))));
    }

    // Plains shortens only the trip itself: the come-down is where the picture fades, so it stays whole
    public static int scaled(int ticks, HempStrain strain) {
        if (strain != HempStrain.PLAINS) {
            return ticks;
        }
        return COME_DOWN_TICKS + Math.round((ticks - COME_DOWN_TICKS) * PLAINS_DURATION_MULTIPLIER);
    }

    /** The mother strain of the flower behind the current warning or trip. */
    public static HempStrain strainOf(LivingEntity user) {
        return user.getAttachedOrElse(ModAttachments.BAD_TRIP_STRAIN, HempStrain.DEFAULT);
    }

    /** Called when Unease runs out on its own: nothing was eaten in time. */
    public static void onWarningRanOut(ServerPlayer player) {
        if (player.level().getGameRules().get(ModGameRules.BAD_TRIPS) && !player.hasEffect(ModEffects.NIRVANA)) {
            startTrip(player);
        }
    }

    /** Called when a bad trip runs out on its own (not after milk or sleep). */
    public static void onSatOut(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(ModEffects.MUNCHIES, MUNCHIES_AFTER_TICKS));
        ModCriteria.DEED.trigger(player, DeedTrigger.Deed.BAD_TRIP_ENDURED);
    }

    /** Food ends the warning and shortens a trip, though never past the start of the come-down. */
    public static void onAte(ServerPlayer player) {
        player.removeEffect(ModEffects.UNEASE);
        MobEffectInstance trip = player.getEffect(ModEffects.BAD_TRIP);
        if (trip != null && trip.getDuration() > COME_DOWN_TICKS) {
            int duration = Math.max(COME_DOWN_TICKS, trip.getDuration() - FOOD_RELIEF_TICKS);
            // addEffect never shortens; replacing it in place also keeps the client's fade
            player.forceAddEffect(new MobEffectInstance(ModEffects.BAD_TRIP, duration), null);
        }
    }

    public static void onWokeUp(ServerPlayer player) {
        player.removeEffect(ModEffects.UNEASE);
        player.removeEffect(ModEffects.BAD_TRIP);
    }

    /** Runs after a player's effects have ticked, where adding another effect is safe. */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % SLOWNESS_REFRESH_TICKS == 0 && player.hasEffect(ModEffects.BAD_TRIP)
                && strainOf(player) == HempStrain.HIGHLAND) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, HIGHLAND_SLOWNESS_AMPLIFIER,
                    false, false, false));
        }
    }
}
