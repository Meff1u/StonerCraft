package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Colours the third eye's outlines; real Glowing keeps its team colour. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void stonercraft$thirdEyeColor(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && !entity.isCurrentlyGlowing()
                && NirvanaAbilities.reveals(minecraft.player, entity)) {
            state.outlineColor = HighVisuals.thirdEyeColor(partialTicks);
        }
    }
}
