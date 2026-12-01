package net.meffiu.stonercraft.mixin.client;

import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Third eye: the outline is decided on this client only, so nobody else sees it. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public @Nullable LocalPlayer player;

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void stonercraft$thirdEye(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && NirvanaAbilities.reveals(player, entity)) {
            cir.setReturnValue(true);
        }
    }
}
