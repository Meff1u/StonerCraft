package net.meffiu.stonercraft.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meffiu.stonercraft.client.effect.BadTripVisuals;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shaky hands during a bad trip. The pose stack is fresh every frame, so the offset does not leak. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void stonercraft$shakyHands(float partialTicks, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
            PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, CallbackInfo callback) {
        float[] shake = BadTripVisuals.handShake(partialTicks);
        if (shake != null) {
            poseStack.translate(shake[0], shake[1], 0.0f);
        }
    }
}
