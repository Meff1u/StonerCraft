package net.meffiu.stonercraft.client.effect;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.meffiu.stonercraft.StonerCraft;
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
    private static final int SIZE = new Std140SizeCalculator().putVec4().putFloat().get();

    private static @Nullable MappableRingBuffer buffer;
    private static @Nullable GpuBuffer current;

    private HighPostEffect() {
    }

    /** Called once per frame before rendering; returns false when no effect is visible. */
    public static boolean prepare(float partialTicks) {
        if (!HighVisuals.anyScreenEffect(partialTicks)) {
            current = null;
            return false;
        }
        if (buffer == null) {
            buffer = new MappableRingBuffer(() -> "StonerCraft HighConfig", GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, SIZE);
        } else if (current != null) {
            // The previous frame's commands are submitted by now; fence them and move on
            buffer.rotate();
        }
        current = buffer.currentBuffer();
        try (GpuBufferSlice.MappedView view = current.map(false, true)) {
            Std140Builder.intoBuffer(view.data())
                    .putVec4(
                            HighVisuals.screenStrength(HighVisuals.MELLOW, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.COUCH_LOCK, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.RUSH, partialTicks),
                            HighVisuals.screenStrength(HighVisuals.TRIP, partialTicks))
                    .putFloat(HighVisuals.time(partialTicks));
        }
        return true;
    }

    public static @Nullable GpuBuffer currentBuffer() {
        return current;
    }
}
