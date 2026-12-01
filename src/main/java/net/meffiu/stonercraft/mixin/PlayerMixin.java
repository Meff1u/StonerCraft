package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mellow (and Nirvana) slow down hunger; the munchies let you eat even when full; a bad trip stops sprinting. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float stonercraft$mellowExhaustion(float amount) {
        Player player = (Player) (Object) this;
        int levels;
        if (player.hasEffect(ModEffects.NIRVANA)) {
            levels = ModEffects.NIRVANA_CARRIED_LEVEL;
        } else {
            MobEffectInstance mellow = player.getEffect(ModEffects.MELLOW);
            if (mellow == null) {
                return amount;
            }
            levels = mellow.getAmplifier() + 1;
        }
        float reduction = ModEffects.MELLOW_EXHAUSTION_REDUCTION * levels;
        return amount * Math.max(0.0f, 1.0f - reduction);
    }

    // The flag Blindness uses: no sprinting (and, as with Blindness, no critical hits)
    @Inject(method = "isMobilityRestricted", at = @At("HEAD"), cancellable = true)
    private void stonercraft$badTripNoSprint(CallbackInfoReturnable<Boolean> callback) {
        Player player = (Player) (Object) this;
        if (player.hasEffect(ModEffects.UNEASE) || player.hasEffect(ModEffects.BAD_TRIP)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void stonercraft$munchiesAppetite(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> callback) {
        if (((Player) (Object) this).hasEffect(ModEffects.MUNCHIES)) {
            callback.setReturnValue(true);
        }
    }
}
