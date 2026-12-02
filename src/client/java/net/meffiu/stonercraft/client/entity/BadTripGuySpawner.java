package net.meffiu.stonercraft.client.entity;

import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.entity.BadTripGuy;
import net.meffiu.stonercraft.entity.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Puts the Bad Trip Guy into the local player's own level during a bad trip (not the come-down)
 * and takes it out again. Nobody else ever knows about it.
 */
public final class BadTripGuySpawner {
    private static final int FIRST_MIN_TICKS = 3 * 20;
    private static final int FIRST_MAX_TICKS = 6 * 20;
    private static final int RETRY_TICKS = 20;
    // Inside the bad trip fog (16 blocks), so it shows as a silhouette in the mist
    private static final double MIN_DISTANCE = 8.0;
    private static final double MAX_DISTANCE = 14.0;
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

    private BadTripGuySpawner() {
    }

    public static void tick(Minecraft minecraft, @Nullable LocalPlayer player) {
        ClientLevel level = minecraft.level;
        if (guy != null && (guy.isRemoved() || guy.level() != level)) {
            // Its level is gone (relog, other dimension): nothing to remove any more
            guy = null;
        }
        if (player == null || level == null || !isTripping(player)) {
            despawn(level);
            untilAttempt = -1;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (guy != null) {
            if (guy.distanceToSqr(player) > FORGET_DISTANCE * FORGET_DISTANCE) {
                despawn(level);
                untilAttempt = RETRY_TICKS;
            }
            return;
        }
        if (untilAttempt < 0) {
            untilAttempt = Mth.randomBetweenInclusive(random, FIRST_MIN_TICKS, FIRST_MAX_TICKS);
        }
        if (--untilAttempt <= 0) {
            untilAttempt = RETRY_TICKS;
            Vec3 pos = findSpot(level, player);
            if (pos != null) {
                spawn(level, player, pos);
            }
        }
    }

    // The come-down is calm, like the fake sounds
    private static boolean isTripping(LocalPlayer player) {
        MobEffectInstance trip = player.getEffect(ModEffects.BAD_TRIP);
        return trip != null && (trip.isInfiniteDuration() || trip.getDuration() > BadTrips.COME_DOWN_TICKS);
    }

    private static @Nullable Vec3 findSpot(ClientLevel level, LocalPlayer player) {
        for (int i = 0; i < TRIES_PER_ATTEMPT; i++) {
            float angle = player.getYRot() + 180.0f + Mth.randomBetween(random, -BEHIND_SPREAD_DEGREES, BEHIND_SPREAD_DEGREES);
            double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
            Vec3 flat = player.position().add(Vec3.directionFromRotation(0.0f, angle).scale(distance));
            BlockPos column = BlockPos.containing(flat.x, player.getY(), flat.z);
            for (int dy = 0; dy <= VERTICAL_SEARCH * 2; dy++) {
                // 0, +1, -1, +2, -2, ...
                int offset = (dy + 1) / 2 * (dy % 2 == 0 ? -1 : 1);
                BlockPos pos = column.above(offset);
                if (canStand(level, pos)) {
                    return new Vec3(flat.x, pos.getY(), flat.z);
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
    }

    private static void despawn(@Nullable ClientLevel level) {
        if (guy != null && level != null) {
            level.removeEntity(guy.getId(), Entity.RemovalReason.DISCARDED);
        }
        guy = null;
    }
}
