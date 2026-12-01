package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Good vibes: animals with brain-based AI (goats, camels, axolotls) walk up too. */
@Mixin(TemptingSensor.class)
public abstract class TemptingSensorMixin {
    @ModifyReturnValue(method = "playerHoldingTemptation", at = @At("RETURN"))
    private boolean stonercraft$followNirvana(boolean holding, PathfinderMob mob, Player player) {
        return holding || NirvanaAbilities.drawsAnimals(player);
    }
}
