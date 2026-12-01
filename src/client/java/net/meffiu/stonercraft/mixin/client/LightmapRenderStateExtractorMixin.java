package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Trip and Nirvana give a weak night vision; vanilla only checks its own Night Vision effect here. */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    @Inject(method = "extract", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/client/renderer/state/LightmapRenderState;nightVisionColor:Lorg/joml/Vector3fc;"))
    private void stonercraft$tripNightVision(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        renderState.nightVisionEffectIntensity = Math.max(renderState.nightVisionEffectIntensity,
                HighVisuals.tripNightVision(partialTicks));
    }
}
