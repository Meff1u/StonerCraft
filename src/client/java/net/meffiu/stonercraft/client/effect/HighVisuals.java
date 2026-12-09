package net.meffiu.stonercraft.client.effect;

import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.entity.BadTripGuySpawner;
import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side strength of each strain effect: level (eased, so I to II isn't a jump) times the
 * vanilla blend factor (fade in and out). Screen effects also follow the Distortion Effects slider.
 */
public final class HighVisuals {
    public static final int MELLOW = 0;
    public static final int COUCH_LOCK = 1;
    public static final int RUSH = 2;
    public static final int TRIP = 3;

    private static final List<Holder<MobEffect>> EFFECTS = List.of(
            ModEffects.MELLOW, ModEffects.COUCH_LOCK, ModEffects.RUSH, ModEffects.TRIP);
    private static final float[] LEVEL_STRENGTH = {0.4f, 0.7f, 1.0f};
    private static final float LEVEL_EASE_PER_TICK = 0.02f;
    // When Nirvana replaces the four effects they fade out over 2 s instead of snapping off
    private static final float NIRVANA_HANDOVER_PER_TICK = 1.0f / (2 * 20);

    // Rush: slow FOV "heartbeat"
    private static final float RUSH_FOV_PULSE = 0.03f;
    private static final float RUSH_FOV_PULSE_HZ = 0.7f;
    // Couch-lock: mouse turning follows the hand with a lag (response rate per second)
    private static final double COUCH_LOCK_RATE_MIN = 6.0;
    private static final double COUCH_LOCK_RATE_MAX = 40.0;
    // Trip: weaker than vanilla Night Vision (1.0)
    public static final float TRIP_NIGHT_VISION = 0.6f;
    private static final Specks TRIP_SPECKS = new Specks(0.6f, 0.6f, 1.0f, 0.02, 1.5, 3.5);
    // Nirvana: more specks, softer and half see-through, rising slowly
    private static final Specks NIRVANA_SPECKS = new Specks(2.0f, 0.45f, 0.75f, 0.01, 1.5, 4.5);

    // Third eye: outline hue goes once around the wheel in 20 s, slow enough not to flash
    private static final float THIRD_EYE_HUE_CYCLES_PER_SECOND = 0.05f;
    private static final float THIRD_EYE_SATURATION = 0.5f;

    private static final float[] level = new float[EFFECTS.size()];
    private static final float[] levelO = new float[EFFECTS.size()];
    private static final boolean[] handingOver = new boolean[EFFECTS.size()];
    private static final RandomSource random = RandomSource.create();
    private static double turnSpeedX;
    private static double turnSpeedY;
    private static NirvanaSoundInstance nirvanaSound;

    private HighVisuals() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(HighVisuals::tick);
    }

    private static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        for (int i = 0; i < EFFECTS.size(); i++) {
            levelO[i] = level[i];
            MobEffectInstance instance = player == null ? null : player.getEffect(EFFECTS.get(i));
            if (instance == null) {
                boolean handover = player != null && level[i] > 0.0f && player.hasEffect(ModEffects.NIRVANA);
                // Removed effects have no blend factor left, so the fade runs on the level alone
                handingOver[i] = handover;
                level[i] = handover ? Math.max(0.0f, level[i] - NIRVANA_HANDOVER_PER_TICK) : 0.0f;
                continue;
            }
            handingOver[i] = false;
            float target = LEVEL_STRENGTH[Math.min(instance.getAmplifier(), LEVEL_STRENGTH.length - 1)];
            if (level[i] == 0.0f) {
                // A fresh effect fades in through the blend factor, so its level starts right away
                level[i] = target;
                levelO[i] = target;
            } else {
                level[i] += Math.clamp(target - level[i], -LEVEL_EASE_PER_TICK, LEVEL_EASE_PER_TICK);
            }
        }
        BadTripVisuals.tick(minecraft, player);
        BadTripSounds.tick(minecraft, player);
        BadTripGuySpawner.tick(minecraft, player);
        playNirvanaSound(minecraft, player);
        if (player != null && !minecraft.isPaused()) {
            spawnSpecks(minecraft, player, screenStrength(TRIP, 1.0f), TRIP_SPECKS);
            spawnSpecks(minecraft, player, nirvanaScreenStrength(1.0f), NIRVANA_SPECKS);
        }
    }

    /** Also restarts the loop after anything that stops all sounds, like a resource reload. */
    private static void playNirvanaSound(Minecraft minecraft, LocalPlayer player) {
        if (player != null && player.hasEffect(ModEffects.NIRVANA) && ClientConfig.get().nirvanaSound()
                && (nirvanaSound == null || !minecraft.getSoundManager().isActive(nirvanaSound))) {
            nirvanaSound = new NirvanaSoundInstance();
            minecraft.getSoundManager().play(nirvanaSound);
        }
    }

    /** Level times blend, without accessibility scaling. */
    public static float strength(int effect, float partialTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || level[effect] == 0.0f) {
            return 0.0f;
        }
        float blend = handingOver[effect] ? 1.0f : player.getEffectBlendFactor(EFFECTS.get(effect), partialTicks);
        return Mth.lerp(partialTicks, levelO[effect], level[effect]) * blend;
    }

    /** Strength for anything that moves or tints the screen, scaled by Distortion Effects. */
    public static float screenStrength(int effect, float partialTicks) {
        return strength(effect, partialTicks) * distortionScale();
    }

    static float distortionScale() {
        return Minecraft.getInstance().options.screenEffectScale().get().floatValue();
    }

    public static float time(float partialTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0.0f : (player.tickCount + partialTicks) / 20.0f;
    }

    /** FOV multiplier for Rush; fovEffectScale is the FOV Effects slider. */
    public static float fovModifier(float fovEffectScale) {
        float rush = strength(RUSH, 1.0f);
        if (rush == 0.0f) {
            return 1.0f;
        }
        float pulse = Mth.sin(time(1.0f) * Mth.TWO_PI * RUSH_FOV_PULSE_HZ);
        return 1.0f + RUSH_FOV_PULSE * rush * pulse * fovEffectScale;
    }

    /**
     * Low-pass filter on turning speed (not on the per-frame delta), so it behaves the same at any
     * frame rate and keeps gliding for a moment after the mouse stops.
     */
    public static double[] smoothTurn(double dx, double dy, double seconds) {
        float couchLock = Math.max(screenStrength(COUCH_LOCK, 1.0f), BadTripVisuals.cameraDrag(1.0f));
        if (couchLock == 0.0f || seconds <= 0.0) {
            turnSpeedX = 0.0;
            turnSpeedY = 0.0;
            return new double[] {dx, dy};
        }
        double rate = Mth.lerp(couchLock, COUCH_LOCK_RATE_MAX, COUCH_LOCK_RATE_MIN);
        double alpha = 1.0 - Math.exp(-rate * seconds);
        turnSpeedX += (dx / seconds - turnSpeedX) * alpha;
        turnSpeedY += (dy / seconds - turnSpeedY) * alpha;
        return new double[] {turnSpeedX * seconds, turnSpeedY * seconds};
    }

    /** Night vision from Trip, or from Nirvana as Trip at level III. */
    public static float tripNightVision(float partialTicks) {
        return TRIP_NIGHT_VISION * Math.max(strength(TRIP, partialTicks), nirvanaStrength(partialTicks));
    }

    /** Nirvana's fade in and out, without accessibility scaling. */
    public static float nirvanaStrength(float partialTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0.0f : player.getEffectBlendFactor(ModEffects.NIRVANA, partialTicks);
    }

    /** Nirvana's shader and specks, scaled by Distortion Effects. */
    public static float nirvanaScreenStrength(float partialTicks) {
        return nirvanaStrength(partialTicks) * distortionScale();
    }

    /** Slowly drifting colour of the third eye's outlines. */
    public static int thirdEyeColor(float partialTicks) {
        float hue = time(partialTicks) * THIRD_EYE_HUE_CYCLES_PER_SECOND % 1.0f;
        return Mth.hsvToArgb(hue, THIRD_EYE_SATURATION, 1.0f, 255);
    }

    public static boolean anyScreenEffect(float partialTicks) {
        if (nirvanaScreenStrength(partialTicks) > 0.0f || BadTripVisuals.anyScreenEffect(partialTicks)) {
            return true;
        }
        for (int i = 0; i < EFFECTS.size(); i++) {
            if (screenStrength(i, partialTicks) > 0.0f) {
                return true;
            }
        }
        return false;
    }

    /**
     * Colored specks only the affected player sees: spawned client-side, never sent to others.
     * The expected count per tick is {@code perTick * strength}, so rates above 1 spawn several.
     */
    private static void spawnSpecks(Minecraft minecraft, LocalPlayer player, float strength, Specks specks) {
        if (strength == 0.0f) {
            return;
        }
        float expected = specks.perTick() * strength;
        int count = (int) expected + (random.nextFloat() < expected % 1.0f ? 1 : 0);
        int alpha = Math.round(specks.alpha() * 255);
        for (int i = 0; i < count; i++) {
            Vec3 direction = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.5, random.nextGaussian()).normalize();
            double distance = Mth.lerp(random.nextDouble(), specks.minDistance(), specks.maxDistance());
            Vec3 pos = player.getEyePosition().add(direction.scale(distance));
            int color = Mth.hsvToArgb(random.nextFloat(), specks.saturation(), 1.0f, alpha);
            minecraft.level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
                    pos.x, pos.y, pos.z, 0.0, specks.rise(), 0.0);
        }
    }

    private record Specks(float perTick, float saturation, float alpha, double rise, double minDistance, double maxDistance) {
    }
}
