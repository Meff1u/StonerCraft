package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Mellow slows down hunger. */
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
}
