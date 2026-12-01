package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.client.effect.HighPostEffect;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Requests the high post chain; the list is rebuilt every frame in update(). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void stonercraft$requestHighEffect(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (HighPostEffect.prepare(deltaTracker.getGameTimeDeltaPartialTick(false), deltaTracker.getRealtimeDeltaTicks())) {
            ((GameRenderer) (Object) this).getRequestedPostEffects().add(HighPostEffect.ID);
        }
    }
}
