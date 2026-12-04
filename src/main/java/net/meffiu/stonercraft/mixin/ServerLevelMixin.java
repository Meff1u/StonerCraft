package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.CouchLockSleep;
import net.meffiu.stonercraft.effect.HighEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.ClockTimeMarker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A night slept through also sleeps off the high; vanilla only wakes everyone this way after one.
 * A day slept through on Couch Lock ends at nightfall instead of the next morning.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/clock/ServerClockManager;moveToTimeMarker(Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/clock/ServerClockManager$MoveResult;"),
            index = 1)
    private ResourceKey<ClockTimeMarker> stonercraft$couchLockWakeUp(ResourceKey<ClockTimeMarker> marker) {
        return CouchLockSleep.wakeUpMarker((ServerLevel) (Object) this, marker);
    }

    @Inject(method = "wakeUpAllPlayers", at = @At("HEAD"))
    private void stonercraft$sleptItOff(CallbackInfo ci) {
        for (ServerPlayer player : ((ServerLevel) (Object) this).players()) {
            if (player.isSleeping()) {
                HighEffects.sleepOff(player);
            }
        }
    }
}
