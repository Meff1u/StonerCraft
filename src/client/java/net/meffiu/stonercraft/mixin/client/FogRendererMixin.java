package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.client.effect.BadTripVisuals;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A bad trip closes the world in; only ever brings fog nearer, so water, lava and Blindness still win. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void stonercraft$badTripFog(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker,
            float darkenWorldAmount, ClientLevel level, boolean shouldCreateBossFog, CallbackInfoReturnable<FogData> callback) {
        float fog = BadTripVisuals.fog(deltaTracker.getGameTimeDeltaPartialTick(false));
        if (fog <= 0.0f) {
            return;
        }
        FogData data = callback.getReturnValue();
        data.environmentalStart = Math.min(data.environmentalStart, Mth.lerp(fog, data.environmentalStart, BadTripVisuals.FOG_START));
        data.environmentalEnd = Math.min(data.environmentalEnd, Mth.lerp(fog, data.environmentalEnd, BadTripVisuals.FOG_END));
        data.skyEnd = Math.min(data.skyEnd, Mth.lerp(fog, data.skyEnd, BadTripVisuals.FOG_END));
        data.cloudEnd = Math.min(data.cloudEnd, Mth.lerp(fog, data.cloudEnd, BadTripVisuals.FOG_END));
    }
}
