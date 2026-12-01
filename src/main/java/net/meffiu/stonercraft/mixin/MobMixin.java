package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Good vibes. Targeting, anger and the piglin sensors all ask canAttack, so one answer covers the
 * enderman stare, wolves, bees (hives too) and piglins.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    @ModifyReturnValue(method = "canAttack", at = @At("RETURN"))
    private boolean stonercraft$goodVibes(boolean canAttack, LivingEntity target) {
        return canAttack && !NirvanaAbilities.isCalmedBy((Mob) (Object) this, target);
    }
}
