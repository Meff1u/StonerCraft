package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rush makes the field of view pulse. */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void stonercraft$rushFov(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
        if (((AbstractClientPlayer) (Object) this).isScoping()) {
            return;
        }
        cir.setReturnValue(cir.getReturnValueF() * HighVisuals.fovModifier(effectScale));
    }
}
