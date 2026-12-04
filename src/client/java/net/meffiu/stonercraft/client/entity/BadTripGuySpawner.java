package net.meffiu.stonercraft.client.entity;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.effect.BadTripVisuals;
import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.entity.BadTripGuy;
import net.meffiu.stonercraft.entity.ModEntities;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.network.StaredDownGuyPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Puts the Bad Trip Guy into the local player's own level during a bad trip (not the come-down)
 * and takes it out again. Nobody else ever knows about it. Staring at it makes it vanish; it comes
 * back somewhere else, a little closer each time. How often and how close depends on the paranoia
 * of the strain.
 */
public final class BadTripGuySpawner {
    private static final int FIRST_MIN_TICKS = 3 * 20;
    private static final int FIRST_MAX_TICKS = 6 * 20;
    private static final int RETRY_TICKS = 20;
    // After a stare it comes back sooner than the first time
    private static final int REAPPEAR_MIN_TICKS = 3 * 20;
    private static final int REAPPEAR_MAX_TICKS = 8 * 20;
    // Inside the bad trip fog (16 blocks), so it shows as a silhouette in the mist
    private static final double MIN_DISTANCE = 8.0;
    private static final double MAX_DISTANCE = 14.0;
    // Every stare moves the next spot this much closer, down to a floor that the paranoia sets
    private static final double CLOSER_PER_STARE = 1.5;
    private static final double SPOT_RANGE = 3.0;
    private static final double CLOSEST_AT_LOW_PARANOIA = 8.0;
    private static final double CLOSEST_PER_PARANOIA = 5.0;
    private static final float LOW_PARANOIA = 0.6f;
    // A figure nobody looks at wanders off by itself after this long
    private static final int MIN_LIFETIME_TICKS = 25 * 20;
    private static final int MAX_LIFETIME_TICKS = 40 * 20;
    // Looking: within this angle of the line to its head, with nothing in between, for this long
    private static final double STARE_COS = Math.cos(Math.toRadians(12.0));
    private static final double HEAD_HEIGHT = 1.8;
    private static final int FADE_IN_TICKS = 20;
    private static final int STARE_TICKS = 25;
    // Looking away for a blink does not reset the stare completely
    private static final int STARE_DECAY = 2;
    // Barely audible, so you only half notice that something just arrived
    private static final float APPEAR_VOLUME = 0.4f;
    private static final float APPEAR_PITCH = 0.8f;
    // Behind or to the side: up to this angle away from straight behind the player
    private static final float BEHIND_SPREAD_DEGREES = 110.0f;
    private static final int TRIES_PER_ATTEMPT = 8;
    private static final int VERTICAL_SEARCH = 6;
    // Left far behind: gone, and a new one shows up later
    private static final double FORGET_DISTANCE = 32.0;

    private static final RandomSource random = RandomSource.create();
    // Negative ids never clash with entities the server sends; ClientLevel#addEntity would
    // silently delete a real entity that had the same id
    private static int nextId = -0x5A9E_0000;
    private static @Nullable BadTripGuy guy;
    private static int untilAttempt = -1;
    private static int age;
    private static int lifetime;
    private static int stare;
    private static int stares;

    private BadTripGuySpawner() {
    }

    public static void tick(Minecraft minecraft, @Nullable LocalPlayer player) {
        ClientLevel level = minecraft.level;
        if (guy != null && (guy.isRemoved() || guy.level() != level)) {
            // Its level is gone (relog, other dimension): nothing to remove any more
            guy = null;
        }
        if (player == null || level == null || !isTripping(player) || !ClientConfig.get().badTripGuy()) {
            despawn(level);
            untilAttempt = -1;
            stares = 0;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        HempStrain strain = BadTrips.strainOf(player);
        if (guy != null) {
            watch(level, player, strain);
            return;
        }
        if (untilAttempt < 0) {
            untilAttempt = scaled(Mth.randomBetweenInclusive(random, FIRST_MIN_TICKS, FIRST_MAX_TICKS), strain);
        }
        if (--untilAttempt <= 0) {
            untilAttempt = RETRY_TICKS;
            Vec3 pos = findSpot(level, player, strain);
            if (pos != null) {
                spawn(level, player, pos);
            }
        }
    }

    // Paranoid strains see it more often
    private static int scaled(int ticks, HempStrain strain) {
        return Math.round(ticks / strain.traits().paranoia());
    }

    private static void watch(ClientLevel level, LocalPlayer player, HempStrain strain) {
        if (guy.distanceToSqr(player) > FORGET_DISTANCE * FORGET_DISTANCE) {
            despawn(level);
            untilAttempt = RETRY_TICKS;
            return;
        }
        age++;
        if (age > lifetime) {
            // Never looked at: it just wanders off, and a stare is not counted
            despawn(level);
            untilAttempt = scaled(Mth.randomBetweenInclusive(random, REAPPEAR_MIN_TICKS, REAPPEAR_MAX_TICKS), strain);
            return;
        }
        if (age > FADE_IN_TICKS && isLookedAt(level, player)) {
            stare++;
        } else {
            stare = Math.max(0, stare - STARE_DECAY);
        }
        if (stare >= STARE_TICKS) {
            despawn(level);
            stares++;
            untilAttempt = scaled(Mth.randomBetweenInclusive(random, REAPPEAR_MIN_TICKS, REAPPEAR_MAX_TICKS), strain);
            // The server cannot see the figure, so it has to be told
            ClientPlayNetworking.send(StaredDownGuyPayload.INSTANCE);
        }
    }

    private static boolean isLookedAt(ClientLevel level, LocalPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 head = guy.position().add(0.0, HEAD_HEIGHT, 0.0);
        Vec3 toHead = head.subtract(eye);
        if (toHead.normalize().dot(player.getViewVector(1.0f)) < STARE_COS) {
            return false;
        }
        return canSee(level, player, eye, head);
    }

    private static boolean canSee(ClientLevel level, LocalPlayer player, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                .getType() == HitResult.Type.MISS;
    }

    // The come-down is calm, like the fake sounds
    private static boolean isTripping(LocalPlayer player) {
        MobEffectInstance trip = player.getEffect(ModEffects.BAD_TRIP);
        return trip != null && (trip.isInfiniteDuration() || trip.getDuration() > BadTrips.COME_DOWN_TICKS);
    }

    private static @Nullable Vec3 findSpot(ClientLevel level, LocalPlayer player, HempStrain strain) {
        // Each stare brings it closer, but never past what this strain's paranoia allows
        double closest = CLOSEST_AT_LOW_PARANOIA - CLOSEST_PER_PARANOIA * (strain.traits().paranoia() - LOW_PARANOIA);
        double min = Math.max(closest, MIN_DISTANCE - stares * CLOSER_PER_STARE);
        double max = Math.max(closest + SPOT_RANGE, MAX_DISTANCE - stares * CLOSER_PER_STARE);
        for (int i = 0; i < TRIES_PER_ATTEMPT; i++) {
            float angle = player.getYRot() + 180.0f + Mth.randomBetween(random, -BEHIND_SPREAD_DEGREES, BEHIND_SPREAD_DEGREES);
            double distance = Mth.lerp(random.nextDouble(), min, max);
            Vec3 flat = player.position().add(Vec3.directionFromRotation(0.0f, angle).scale(distance));
            BlockPos column = BlockPos.containing(flat.x, player.getY(), flat.z);
            for (int dy = 0; dy <= VERTICAL_SEARCH * 2; dy++) {
                // 0, +1, -1, +2, -2, ...
                int offset = (dy + 1) / 2 * (dy % 2 == 0 ? -1 : 1);
                BlockPos pos = column.above(offset);
                Vec3 feet = new Vec3(flat.x, pos.getY(), flat.z);
                // Not through a wall: it has to be somewhere the player could see it
                if (canStand(level, pos) && canSee(level, player, player.getEyePosition(), feet.add(0.0, HEAD_HEIGHT, 0.0))) {
                    return feet;
                }
            }
        }
        return null;
    }

    private static boolean canStand(ClientLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        for (int y = 0; y < 3; y++) {
            if (!level.getFluidState(pos.above(y)).isEmpty()) {
                return false;
            }
        }
        return level.noCollision(ModEntities.BAD_TRIP_GUY.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
    }

    private static void spawn(ClientLevel level, LocalPlayer player, Vec3 pos) {
        BadTripGuy created = new BadTripGuy(ModEntities.BAD_TRIP_GUY, level);
        created.setId(nextId--);
        created.snapTo(pos.x, pos.y, pos.z, 0.0f, 0.0f);
        created.watch(player);
        level.addEntity(created);
        guy = created;
        BadTripVisuals.skipBeat();
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(SoundEvents.WARDEN_NEARBY_CLOSE,
                SoundSource.AMBIENT, APPEAR_VOLUME, APPEAR_PITCH, SoundInstance.createUnseededRandom(), pos.x, pos.y, pos.z));
        age = 0;
        stare = 0;
        lifetime = Mth.randomBetweenInclusive(random, MIN_LIFETIME_TICKS, MAX_LIFETIME_TICKS);
    }

    private static void despawn(@Nullable ClientLevel level) {
        if (guy != null && level != null) {
            level.removeEntity(guy.getId(), Entity.RemovalReason.DISCARDED);
        }
        guy = null;
    }
}
