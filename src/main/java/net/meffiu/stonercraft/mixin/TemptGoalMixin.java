package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Good vibes: animals with goal-based AI walk up. */
@Mixin(TemptGoal.class)
public abstract class TemptGoalMixin {
    @ModifyReturnValue(method = "shouldFollow", at = @At("RETURN"))
    private boolean stonercraft$followNirvana(boolean shouldFollow, LivingEntity player) {
        return shouldFollow || NirvanaAbilities.drawsAnimals(player);
    }
}
