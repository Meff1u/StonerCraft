package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.effect.BadTrips;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.item.HempEdibleItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Munchies make food more filling (eating on a full bar with them is a deed), and food calms a bad trip. */
@Mixin(FoodProperties.class)
public abstract class FoodPropertiesMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void stonercraft$secondHelping(Level level, LivingEntity user, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        // Golden apples and the like can always be eaten, munchies or not
        if (user instanceof ServerPlayer player && player.hasEffect(ModEffects.MUNCHIES)
                && !player.getFoodData().needsFood() && !((FoodProperties) (Object) this).canAlwaysEat()) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.SECOND_HELPING);
        }
    }

    @Inject(method = "onConsume", at = @At("TAIL"))
    private void stonercraft$calmDown(Level level, LivingEntity user, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        if (user instanceof ServerPlayer player && !stack.is(HempEdibleItem.TAG)) {
            BadTrips.onAte(player);
        }
    }

    @Inject(method = "onConsume", at = @At("TAIL"))
    private void stonercraft$munchiesSaturation(Level level, LivingEntity user, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        if (!(user instanceof Player player) || !player.hasEffect(ModEffects.MUNCHIES)) {
            return;
        }
        FoodData food = player.getFoodData();
        float bonus = ((FoodProperties) (Object) this).saturation() * ModEffects.MUNCHIES_SATURATION_BONUS;
        // Vanilla never lets saturation exceed the food level
        food.setSaturation(Math.min(food.getSaturationLevel() + bonus, food.getFoodLevel()));
    }
}
