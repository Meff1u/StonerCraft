package net.meffiu.stonercraft.client.effect;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * The {@code stonercraft:high} post chain. Uniforms declared in a post chain JSON are uploaded once,
 * so the {@code HighConfig} block is swapped for this per-frame buffer in FrontendRenderPassMixin.
 */
public final class HighPostEffect {
    public static final Identifier ID = StonerCraft.id("high");
    public static final String UNIFORM_BLOCK = "HighConfig";
    private static final int SIZE = new Std140SizeCalculator().putVec4().putVec4().putFloat().putFloat().putFloat().putFloat().get();

    // Nirvana trails: time for the previous frame's ghost to fade to 1/e at full strength
    private static final float TRAIL_SECONDS = 0.06f;
    private static final float MIN_FRAME_SECONDS = 0.001f;
    // Reduce Flashing: softer heartbeat throb, shorter trails, fainter kaleidoscope
    private static final float CALM_HEARTBEAT = 0.3f;
    private static final float CALM_TRAIL = 0.4f;
    private static final float CALM_KALEIDOSCOPE = 0.4f;

    private static @Nullable MappableRingBuffer buffer;
    private static @Nullable GpuBuffer current;

    private HighPostEffect() {
    }

    /** Called once per frame before rendering; returns false when no effect is visible. */
    public static boolean prepare(float partialTicks, float realtimeDeltaTicks) {
        if (!HighVisuals.anyScreenEffect(partialTicks)) {
            current = null;
            return false;
        }
        // The persistent "previous" frame is stale if the chain skipped the last frame
        boolean ranLastFrame = current != null;
        if (buffer == null) {
            buffer = new MappableRingBuffer(() -> "StonerCraft HighConfig", GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, SIZE);
        } else if (ranLastFrame) {
            // The previous frame's commands are submitted by now; fence them and move on
            buffer.rotate();
        }
        boolean calm = ClientConfig.get().reduceFlashing();
        float nirvana = HighVisuals.nirvanaScreenStrength(partialTicks);
        float trail = ranLastFrame ? trail(nirvana * (calm ? CALM_TRAIL : 1.0f), realtimeDeltaTicks / 20.0f) : 0.0f;
        current = buffer.currentBuffer();
        try (GpuBufferSlice.MappedView view = current.map(false, true)) {
            Std140Builder.intoBuffer(view.data())
                    .putVec4(
                            HighVisuals.screenStrength(HighVisuals.MELLOW, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.COUCH_LOCK, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.RUSH, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.TRIP, partialTicks))
                    .putVec4(
                            BadTripVisuals.tripStrength(partialTicks),
                            BadTripVisuals.warningStrength(partialTicks),
                            BadTripVisuals.shake(partialTicks),
                            BadTripVisuals.pulse(partialTicks) * (calm ? CALM_HEARTBEAT : 1.0f))
                    .putFloat(nirvana)
                    .putFloat(trail)
                    .putFloat(HighVisuals.time(partialTicks))
                    .putFloat(calm ? CALM_KALEIDOSCOPE : 1.0f);
        }
        return true;
    }

    /**
     * Share of the previous frame kept this frame. Exponential in frame time, so the ghost fades
     * equally fast at any frame rate; weaker Nirvana means a shorter fade.
     */
    private static float trail(float nirvana, float frameSeconds) {
        if (nirvana <= 0.0f) {
            return 0.0f;
        }
        return (float) Math.exp(-Math.max(frameSeconds, MIN_FRAME_SECONDS) / (TRAIL_SECONDS * nirvana));
    }

    public static @Nullable GpuBuffer currentBuffer() {
        return current;
    }
}
