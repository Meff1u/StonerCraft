package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.ModAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Milk also washes out edibles that have not kicked in yet; they are not effects at that point. */
@Mixin(ClearAllStatusEffectsConsumeEffect.class)
public abstract class ClearAllStatusEffectsMixin {
    @Inject(method = "apply", at = @At("HEAD"))
    private void stonercraft$clearPendingDoses(Level level, ItemStack stack, LivingEntity user, CallbackInfoReturnable<Boolean> cir) {
        user.removeAttached(ModAttachments.PENDING_DOSES);
    }
}
