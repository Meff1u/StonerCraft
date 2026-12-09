package net.meffiu.stonercraft.client.effect;

import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * Client-side strength of Unease and Bad Trip for the {@code high} shader, plus the heartbeat that
 * pulses the dark screen edges. The strain of the trip comes from the synced attachment.
 */
public final class BadTripVisuals {
    // Heartbeat period in seconds; the sounds follow the same beat
    public static final float WARNING_BEAT_SECONDS = 1.2f;
    public static final float TRIP_BEAT_SECONDS = 0.8f;
    public static final float RACING_BEAT_SECONDS = 0.5f;

    // Plains: "silly thoughts", a milder picture
    private static final float PLAINS_STRENGTH = 0.7f;
    // Camera drag for strains other than Highland, as a share of Highland's
    private static final float OTHER_CAMERA_DRAG = 0.5f;
    // Hands: a constant tremor plus a jolt with each heartbeat
    private static final float HAND_TREMOR = 0.012f;
    private static final float HAND_JOLT = 0.02f;
    // Fog: the world past this distance (blocks) disappears at full strength
    public static final float FOG_START = 2.0f;
    public static final float FOG_END = 16.0f;
    // The warning eases in and out on its own, so Unease turning into the trip crossfades instead of
    // dipping (vanilla fades Unease out before it ends, and the trip only then fades in)
    private static final float WARNING_EASE_PER_TICK = 1.0f / BadTrips.BLEND_IN_TICKS;
    // "Lub-dub": two soft bumps per beat, the second one weaker
    private static final float LUB_WIDTH = 0.12f;
    private static final float DUB_AT = 0.22f;
    private static final float DUB_STRENGTH = 0.6f;

    private static float warning;
    private static float warningO;
    // Counted in beats, so a new period changes the pace without jumping the pulse
    private static float beats;
    private static float beatsO;

    private BadTripVisuals() {
    }

    static void tick(Minecraft minecraft, LocalPlayer player) {
        warningO = warning;
        beatsO = beats;
        boolean uneasy = player != null && player.hasEffect(ModEffects.UNEASE);
        boolean tripping = player != null && player.hasEffect(ModEffects.BAD_TRIP);
        warning += Math.clamp((uneasy ? 1.0f : 0.0f) - warning, -WARNING_EASE_PER_TICK, WARNING_EASE_PER_TICK);
        if (!uneasy && !tripping && warning == 0.0f) {
            beats = 0.0f;
            beatsO = 0.0f;
        } else if (!minecraft.isPaused()) {
            beats += 1.0f / (beatSeconds(player, tripping) * 20.0f);
        }
    }

    private static float beatSeconds(LocalPlayer player, boolean tripping) {
        if (!tripping) {
            return WARNING_BEAT_SECONDS;
        }
        return BadTrips.strainOf(player) == HempStrain.SAVANNA ? RACING_BEAT_SECONDS : TRIP_BEAT_SECONDS;
    }

    /** A startled heart: the next beat comes right away, its bump easing in like any other. */
    public static void skipBeat() {
        float next = Mth.floor(beats) + 1.0f - LUB_WIDTH;
        if (beats < next) {
            beats = next;
        }
    }

    /** True on the tick a new heartbeat begins, including the very first one. */
    static boolean beatStarted() {
        return beats > beatsO && (beatsO == 0.0f || Mth.floor(beats) > Mth.floor(beatsO));
    }

    /** The trip's fade times the Distortion Effects slider; milder for Plains. */
    public static float tripStrength(float partialTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return 0.0f;
        }
        float strength = player.getEffectBlendFactor(ModEffects.BAD_TRIP, partialTicks) * HighVisuals.distortionScale();
        return BadTrips.strainOf(player) == HempStrain.PLAINS ? strength * PLAINS_STRENGTH : strength;
    }

    /** Unease: dark edges only. */
    public static float warningStrength(float partialTicks) {
        return Mth.lerp(partialTicks, warningO, warning) * HighVisuals.distortionScale();
    }

    /** Savanna, "racing heart": the picture shakes. */
    public static float shake(float partialTicks) {
        return isTripOf(HempStrain.SAVANNA) ? tripStrength(partialTicks) : 0.0f;
    }

    /** Every trip drags the camera like Couch-Lock; Highland, "stuck in the chair", fully. */
    public static float cameraDrag(float partialTicks) {
        float drag = tripStrength(partialTicks);
        return drag > 0.0f && !isTripOf(HempStrain.HIGHLAND) ? drag * OTHER_CAMERA_DRAG : drag;
    }

    /** Shaky hands: offset of the first-person hands and items (x, y), in pose units. */
    public static float @Nullable [] handShake(float partialTicks) {
        float strength = tripStrength(partialTicks);
        if (strength == 0.0f) {
            return null;
        }
        float time = HighVisuals.time(partialTicks);
        float jolt = HAND_JOLT * pulse(partialTicks);
        return new float[] {
                strength * (HAND_TREMOR * Mth.sin(time * 23.0f) + jolt * 0.5f),
                strength * (HAND_TREMOR * Mth.cos(time * 29.0f) - jolt)};
    }

    /**
     * How far the fog closes in, 0..1. Not scaled by the Distortion Effects slider: the short sight
     * is part of the gameplay, like Blindness.
     */
    public static float fog(float partialTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0.0f : player.getEffectBlendFactor(ModEffects.BAD_TRIP, partialTicks);
    }

    private static boolean isTripOf(HempStrain strain) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && BadTrips.strainOf(player) == strain;
    }

    /** Heartbeat 0..1, smooth on both sides of each bump so the edges never flash. */
    public static float pulse(float partialTicks) {
        float phase = Mth.frac(Mth.lerp(partialTicks, beatsO, beats));
        return Math.min(1.0f, bump(phase, 0.0f) + DUB_STRENGTH * bump(phase, DUB_AT));
    }

    private static float bump(float phase, float at) {
        float distance = Math.abs(phase - at);
        distance = Math.min(distance, 1.0f - distance);
        if (distance >= LUB_WIDTH) {
            return 0.0f;
        }
        return 0.5f + 0.5f * Mth.cos(distance / LUB_WIDTH * Mth.PI);
    }

    public static boolean anyScreenEffect(float partialTicks) {
        return tripStrength(partialTicks) > 0.0f || warningStrength(partialTicks) > 0.0f;
    }
}
