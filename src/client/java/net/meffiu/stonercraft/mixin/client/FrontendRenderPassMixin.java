package net.meffiu.stonercraft.mixin.client;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import net.meffiu.stonercraft.client.effect.HighPostEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Feeds the per-frame HighConfig buffer to our post pass instead of the static one from JSON. */
@Mixin(FrontendRenderPass.class)
public abstract class FrontendRenderPassMixin {
    @ModifyVariable(method = "setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;)V",
            at = @At("HEAD"), argsOnly = true)
    private GpuBuffer stonercraft$highConfig(GpuBuffer value, String name) {
        if (HighPostEffect.UNIFORM_BLOCK.equals(name)) {
            GpuBuffer current = HighPostEffect.currentBuffer();
            return current != null ? current : value;
        }
        return value;
    }
}
