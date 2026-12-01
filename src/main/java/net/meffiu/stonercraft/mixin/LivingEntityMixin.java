package net.meffiu.stonercraft.mixin;

import java.util.Collection;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Soft landing after Nirvana. Natural expiry is reported while vanilla iterates the active effects,
 * so the new effect is added after the loop instead of from the removal callback.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private boolean stonercraft$nirvanaEnded;

    @Inject(method = "onEffectsRemoved", at = @At("HEAD"))
    private void stonercraft$noteNirvanaEnd(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        for (MobEffectInstance effect : effects) {
            // Milk and /effect clear remove it with time left; only running out counts
            if (effect.is(ModEffects.NIRVANA) && !effect.isInfiniteDuration() && effect.getDuration() <= 0) {
                stonercraft$nirvanaEnded = true;
            }
        }
    }

    @Inject(method = "tickEffects", at = @At("TAIL"))
    private void stonercraft$softLanding(CallbackInfo ci) {
        if (stonercraft$nirvanaEnded) {
            stonercraft$nirvanaEnded = false;
            HighEffects.softLanding((LivingEntity) (Object) this);
        }
    }
}
