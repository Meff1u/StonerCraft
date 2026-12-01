package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.DryMouth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A bottle of water is the cure for a dry mouth; the stack is read before it is used up. */
@Mixin(Consumable.class)
public abstract class ConsumableMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void stonercraft$quenchThirst(Level level, LivingEntity user, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide() && user instanceof ServerPlayer player) {
            DryMouth.onDrank(player, stack);
        }
    }
}
