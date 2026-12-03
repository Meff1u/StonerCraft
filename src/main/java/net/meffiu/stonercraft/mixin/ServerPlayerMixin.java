package net.meffiu.stonercraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.meffiu.stonercraft.effect.CouchLockSleep;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Couch Lock II lets a player lie down in the daytime. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @WrapOperation(method = "startSleepInBed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z"))
    private boolean stonercraft$couchLockNap(BedRule rule, Level level, Operation<Boolean> original) {
        return original.call(rule, level) || CouchLockSleep.canSleep(rule, (ServerPlayer) (Object) this);
    }
}
