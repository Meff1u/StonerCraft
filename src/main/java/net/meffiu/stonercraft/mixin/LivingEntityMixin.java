package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Collection;
import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.Edibles;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nirvana's gliding, eaten doses kicking in, and what follows an effect that ran out: Nirvana's soft landing and the stages of a
 * bad trip. Natural expiry is reported while vanilla iterates the active effects, so new effects are
 * added after the loop instead of from the removal callback.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private boolean stonercraft$nirvanaEnded;
    @Unique
    private boolean stonercraft$uneaseEnded;
    @Unique
    private boolean stonercraft$badTripEnded;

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
    private void stonercraft$noteRunOut(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        for (MobEffectInstance effect : effects) {
            Edibles.onEffectRemoved((LivingEntity) (Object) this, effect);
            // Milk and /effect clear remove it with time left; only running out counts
            if (effect.isInfiniteDuration() || effect.getDuration() > 0) {
                continue;
            }
            if (effect.is(ModEffects.NIRVANA)) {
                stonercraft$nirvanaEnded = true;
            } else if (effect.is(ModEffects.UNEASE)) {
                stonercraft$uneaseEnded = true;
            } else if (effect.is(ModEffects.BAD_TRIP)) {
                stonercraft$badTripEnded = true;
            }
        }
    }

    @Inject(method = "tickEffects", at = @At("TAIL"))
    private void stonercraft$afterEffects(CallbackInfo ci) {
        if (stonercraft$nirvanaEnded) {
            stonercraft$nirvanaEnded = false;
            HighEffects.softLanding((LivingEntity) (Object) this);
        }
        if ((Object) this instanceof ServerPlayer player) {
            if (stonercraft$uneaseEnded) {
                stonercraft$uneaseEnded = false;
                BadTrips.onWarningRanOut(player);
            }
            if (stonercraft$badTripEnded) {
                stonercraft$badTripEnded = false;
                BadTrips.onSatOut(player);
            }
            BadTrips.tick(player);
            Edibles.tick(player);
        }
    }
}
