package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.item.HempPollen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets the vanilla brush collect pollen from hemp: the brushing itself (animation, sound, dust) stays vanilla. */
@Mixin(BrushItem.class)
public abstract class BrushItemMixin {
    @Inject(method = "onUseTick", at = @At("TAIL"))
    private void stonercraft$collectPollen(Level level, LivingEntity user, ItemStack brush, int ticksRemaining, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel) || !(user instanceof Player player) || !player.isUsingItem()) {
            return;
        }
        int timeElapsed = ((BrushItem) (Object) this).getUseDuration(brush, user) - ticksRemaining + 1;
        if (timeElapsed != HempPollen.BRUSH_TICKS) {
            return;
        }
        // The brush's own raycast uses collision shapes, so it looks through plants at the ground below;
        // the outline (like the crosshair) finds the plant
        if (player.pick(player.blockInteractionRange(), 1.0f, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && HempPollen.brush(serverLevel, player, brush, hit)) {
            player.releaseUsingItem();
        }
    }
}
