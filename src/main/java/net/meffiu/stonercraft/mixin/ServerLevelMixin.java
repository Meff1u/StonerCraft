package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.effect.BadTrips;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A night slept through also sleeps off a bad trip; vanilla only wakes everyone this way after one. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "wakeUpAllPlayers", at = @At("HEAD"))
    private void stonercraft$sleptItOff(CallbackInfo ci) {
        for (ServerPlayer player : ((ServerLevel) (Object) this).players()) {
            if (player.isSleeping()) {
                BadTrips.onWokeUp(player);
            }
        }
    }
}
