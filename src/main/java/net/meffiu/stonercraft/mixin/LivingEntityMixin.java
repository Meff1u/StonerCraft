package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Collection;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nirvana: gliding and the soft landing. Natural expiry is reported while vanilla iterates the active
 * effects, so the new effect is added after the loop instead of from the removal callback.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private boolean stonercraft$nirvanaEnded;

    @ModifyReturnValue(method = "getEffectiveGravity", at = @At("RETURN"))
    private double stonercraft$glideGravity(double gravity) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getDeltaMovement().y <= 0.0 && NirvanaAbilities.isGliding(self)) {
            return Math.min(gravity, NirvanaAbilities.GLIDE_GRAVITY);
        }
        return gravity;
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void stonercraft$nirvanaTick(CallbackInfo ci) {
        NirvanaAbilities.tick((LivingEntity) (Object) this);
    }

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
