package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

/**
 * Couch Lock II or higher lets a player sleep in the daytime; when enough players sleep through it,
 * they wake up at nightfall instead of the next morning. Only beds that allow sleeping when dark are
 * affected, so beds in the Nether and the End still behave as in vanilla.
 */
public final class CouchLockSleep {
    // Amplifier 1 = Couch Lock II
    public static final int MIN_AMPLIFIER = 1;

    private CouchLockSleep() {
    }

    /** Whether the player may lie down in a bed that vanilla refuses because it is light outside. */
    public static boolean canSleep(BedRule rule, Player player) {
        MobEffectInstance couchLock = player.getEffect(ModEffects.COUCH_LOCK);
        return rule.canSleep() == BedRule.Rule.WHEN_DARK && couchLock != null && couchLock.getAmplifier() >= MIN_AMPLIFIER;
    }

    /** Whether a player already asleep stays in bed; any level of Couch Lock is enough once asleep. */
    public static boolean canStayAsleep(BedRule rule, Player player) {
        return rule.canSleep() == BedRule.Rule.WHEN_DARK && player.hasEffect(ModEffects.COUCH_LOCK);
    }

    /**
     * Vanilla moves the clock to the wake-up marker when enough players sleep. In daylight the sleepers
     * can only be couch-locked, so they skip to the night instead.
     */
    public static ResourceKey<ClockTimeMarker> wakeUpMarker(ServerLevel level, ResourceKey<ClockTimeMarker> marker) {
        if (marker != ClockTimeMarkers.WAKE_UP_FROM_SLEEP || level.isDarkOutside()) {
            return marker;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSleeping()) {
                ModCriteria.DEED.trigger(player, DeedTrigger.Deed.SLEPT_THROUGH_DAY);
            }
        }
        return ClockTimeMarkers.NIGHT;
    }
}
