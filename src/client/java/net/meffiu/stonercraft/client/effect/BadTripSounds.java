package net.meffiu.stonercraft.client.effect;

import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.ModSounds;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What Unease and Bad Trip sound like, to the affected player only: a heartbeat on the beat of the
 * screen edges, and during the trip footsteps, a creeper hiss or a mob noise from behind.
 */
final class BadTripSounds {
    private static final float WARNING_VOLUME = 0.8f;
    private static final float TRIP_VOLUME = 1.0f;

    // Pause between two fake sounds; the first one comes sooner, so a short trip still has some
    private static final int FIRST_MIN_TICKS = 2 * 20;
    private static final int FIRST_MAX_TICKS = 5 * 20;
    private static final int MIN_PAUSE_TICKS = 6 * 20;
    private static final int MAX_PAUSE_TICKS = 14 * 20;
    // How often compared to Savanna and Highland
    private static final float PLAINS_FREQUENCY = 0.5f;
    private static final float JUNGLE_FREQUENCY = 2.0f;

    // Behind the player, within this angle to either side
    private static final float BEHIND_SPREAD_DEGREES = 60.0f;
    private static final double MIN_DISTANCE = 3.0;
    private static final double MAX_DISTANCE = 6.0;
    private static final int MIN_STEPS = 3;
    private static final int MAX_STEPS = 5;
    private static final int STEP_TICKS = 7;
    // Each step comes this much closer (blocks)
    private static final double STEP_LENGTH = 0.5;
    private static final float STEP_VOLUME = 0.5f;
    // Volume and pitch of a real creeper about to blow
    private static final float HISS_VOLUME = 1.0f;
    private static final float HISS_PITCH = 0.5f;

    // A mob that is not there, from the side the player isn't looking at
    private record MobNoise(SoundEvent sound, float volume, float pitch, double minDistance, double maxDistance) {
    }

    private static final float MOB_SPREAD_DEGREES = 100.0f;
    private static final MobNoise[] MOB_NOISES = {
            new MobNoise(SoundEvents.ENDERMAN_AMBIENT, 0.8f, 0.7f, 4.0, 9.0),
            new MobNoise(SoundEvents.ZOMBIE_AMBIENT, 0.8f, 0.8f, 4.0, 9.0),
            new MobNoise(SoundEvents.SKELETON_AMBIENT, 0.8f, 0.8f, 4.0, 9.0),
            new MobNoise(SoundEvents.SPIDER_AMBIENT, 0.8f, 0.8f, 3.0, 7.0),
            // Far away, so it is only a moan in the distance
            new MobNoise(SoundEvents.GHAST_AMBIENT, 0.6f, 0.8f, 20.0, 28.0)
    };

    private static final RandomSource random = RandomSource.create();
    private static final int NOT_TRIPPING = -1;
    private static int untilFake = NOT_TRIPPING;
    private static int stepsLeft;
    private static int untilStep;
    private static Vec3 stepPos = Vec3.ZERO;
    private static Vec3 stepMove = Vec3.ZERO;

    private BadTripSounds() {
    }

    static void tick(Minecraft minecraft, LocalPlayer player) {
        if (player == null || !ClientConfig.get().badTripSounds()) {
            stopFakes();
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        MobEffectInstance trip = player.getEffect(ModEffects.BAD_TRIP);
        if (BadTripVisuals.beatStarted()) {
            heartbeat(minecraft, player, trip != null);
        }
        // The come-down is calm: nothing creeps up any more
        if (trip == null || !trip.isInfiniteDuration() && trip.getDuration() <= BadTrips.COME_DOWN_TICKS) {
            stopFakes();
            return;
        }
        HempStrain strain = BadTrips.strainOf(player);
        if (untilFake == NOT_TRIPPING) {
            untilFake = pause(strain, FIRST_MIN_TICKS, FIRST_MAX_TICKS);
        }
        if (stepsLeft > 0) {
            if (--untilStep <= 0) {
                step(minecraft, player);
            }
        } else if (--untilFake <= 0) {
            fakeSound(minecraft, player);
            untilFake = pause(strain, MIN_PAUSE_TICKS, MAX_PAUSE_TICKS);
        }
    }

    private static void stopFakes() {
        untilFake = NOT_TRIPPING;
        stepsLeft = 0;
    }

    private static void heartbeat(Minecraft minecraft, LocalPlayer player, boolean tripping) {
        float volume;
        if (tripping) {
            // Fades out with the picture over the come-down
            volume = TRIP_VOLUME * player.getEffectBlendFactor(ModEffects.BAD_TRIP, 1.0f);
        } else if (player.hasEffect(ModEffects.UNEASE)) {
            volume = WARNING_VOLUME;
        } else {
            return;
        }
        if (volume > 0.0f) {
            play(minecraft, ModSounds.HEARTBEAT, SoundSource.AMBIENT, volume, 1.0f, player.getEyePosition());
        }
    }

    private static int pause(HempStrain strain, int min, int max) {
        float frequency = switch (strain) {
            case PLAINS -> PLAINS_FREQUENCY;
            case JUNGLE -> JUNGLE_FREQUENCY;
            case HIGHLAND, SAVANNA -> 1.0f;
        };
        return Math.round(Mth.randomBetweenInclusive(random, min, max) / frequency);
    }

    private static void fakeSound(Minecraft minecraft, LocalPlayer player) {
        int roll = random.nextInt(4 + MOB_NOISES.length);
        if (roll >= 4) {
            mobNoise(minecraft, player, MOB_NOISES[roll - 4]);
            return;
        }
        float angle = player.getYRot() + 180.0f + Mth.randomBetween(random, -BEHIND_SPREAD_DEGREES, BEHIND_SPREAD_DEGREES);
        Vec3 away = Vec3.directionFromRotation(0.0f, angle);
        double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
        Vec3 pos = player.position().add(away.scale(distance));
        if (roll < 2) {
            play(minecraft, SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, HISS_VOLUME, HISS_PITCH, pos);
        } else {
            stepsLeft = Mth.randomBetweenInclusive(random, MIN_STEPS, MAX_STEPS);
            stepPos = pos;
            stepMove = away.scale(-STEP_LENGTH);
            step(minecraft, player);
        }
    }

    private static void mobNoise(Minecraft minecraft, LocalPlayer player, MobNoise noise) {
        float angle = player.getYRot() + 180.0f + Mth.randomBetween(random, -MOB_SPREAD_DEGREES, MOB_SPREAD_DEGREES);
        double distance = Mth.lerp(random.nextDouble(), noise.minDistance(), noise.maxDistance());
        Vec3 pos = player.position().add(Vec3.directionFromRotation(0.0f, angle).scale(distance));
        play(minecraft, noise.sound(), SoundSource.HOSTILE, noise.volume(), noise.pitch(), pos);
    }

    // Sounds like whatever the player is standing on, as if something were following them over it
    private static void step(Minecraft minecraft, LocalPlayer player) {
        BlockState ground = player.level().getBlockState(player.getOnPos());
        Level level = player.level();
        BlockSoundSet sounds = (ground.isAir() ? Blocks.STONE.defaultBlockState() : ground).getSounds(level);
        sounds.stepSound().ifPresent(sound -> play(minecraft, sound.value(), SoundSource.PLAYERS,
                STEP_VOLUME * sounds.volume(), sounds.pitch(), stepPos));
        stepPos = stepPos.add(stepMove);
        stepsLeft--;
        untilStep = STEP_TICKS;
    }

    // Client-side only: nobody else hears any of it
    private static void play(Minecraft minecraft, SoundEvent sound, SoundSource source, float volume, float pitch,
            Vec3 pos) {
        minecraft.getSoundManager().play(new SimpleSoundInstance(sound, source, volume, pitch,
                SoundInstance.createUnseededRandom(), pos.x, pos.y, pos.z));
    }
}
