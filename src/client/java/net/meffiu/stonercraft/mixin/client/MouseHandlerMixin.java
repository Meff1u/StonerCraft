package net.meffiu.stonercraft.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Couch-lock makes the camera lag behind the mouse. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @WrapOperation(method = "turnPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void stonercraft$couchLockTurn(LocalPlayer player, double dx, double dy, Operation<Void> original,
            @Local(argsOnly = true) double seconds) {
        double[] turn = HighVisuals.smoothTurn(dx, dy, seconds);
        original.call(player, turn[0], turn[1]);
    }
}
