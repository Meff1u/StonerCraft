package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mellow slows down hunger; the munchies let you eat even when full. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float stonercraft$mellowExhaustion(float amount) {
        MobEffectInstance mellow = ((Player) (Object) this).getEffect(ModEffects.MELLOW);
        if (mellow == null) {
            return amount;
        }
        float reduction = ModEffects.MELLOW_EXHAUSTION_REDUCTION * (mellow.getAmplifier() + 1);
        return amount * Math.max(0.0f, 1.0f - reduction);
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void stonercraft$munchiesAppetite(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> callback) {
        if (((Player) (Object) this).hasEffect(ModEffects.MUNCHIES)) {
            callback.setReturnValue(true);
        }
    }
}
