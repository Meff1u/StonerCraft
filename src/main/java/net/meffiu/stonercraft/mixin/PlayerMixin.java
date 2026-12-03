package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.meffiu.stonercraft.effect.CouchLockSleep;
import net.meffiu.stonercraft.effect.DryMouth;
import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mellow (and Nirvana) slow down hunger and a dry mouth speeds it up; the munchies let you eat even when full; a bad trip
 * and a very dry mouth stop sprinting; Couch Lock keeps a daytime sleeper in bed.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float stonercraft$mellowExhaustion(float amount) {
        Player player = (Player) (Object) this;
        MobEffectInstance dry = player.getEffect(ModEffects.DRY_MOUTH);
        if (dry != null) {
            amount *= 1.0f + DryMouth.EXHAUSTION * (dry.getAmplifier() + 1);
        }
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
        MobEffectInstance dry = player.getEffect(ModEffects.DRY_MOUTH);
        if (player.hasEffect(ModEffects.UNEASE) || player.hasEffect(ModEffects.BAD_TRIP)
                || dry != null && dry.getAmplifier() >= DryMouth.NO_SPRINT_AMPLIFIER) {
            callback.setReturnValue(true);
        }
    }

    // Vanilla wakes a sleeper as soon as it is light outside; a couch-locked one sleeps on until the time skip
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z"))
    private boolean stonercraft$couchLockStayAsleep(BedRule rule, Level level, Operation<Boolean> original) {
        return original.call(rule, level) || CouchLockSleep.canStayAsleep(rule, (Player) (Object) this);
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void stonercraft$munchiesAppetite(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> callback) {
        if (((Player) (Object) this).hasEffect(ModEffects.MUNCHIES)) {
            callback.setReturnValue(true);
        }
    }
}
