package net.meffiu.stonercraft.effect;

import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Rules of Nirvana's abilities: gliding (levitation) and seeing living things (third eye). */
public final class NirvanaAbilities {
    // Same cap as vanilla Slow Falling
    public static final double GLIDE_GRAVITY = 0.01;
    // Pressing jump in the middle of a fast fall brakes down to Slow Falling's top speed
    private static final double GLIDE_MAX_FALL_SPEED = 0.5;
    private static final double GLIDE_BRAKE = 0.2;
    public static final double THIRD_EYE_RANGE = 48.0;

    // Only the client knows its own keys before the server does, so the client plugs this in
    private static Predicate<Player> clientJumpHeld = player -> false;

    private NirvanaAbilities() {
    }

    public static void setClientJumpInput(Predicate<Player> jumpHeld) {
        clientJumpHeld = jumpHeld;
    }

    /** Holding jump in the air with Nirvana. */
    public static boolean isGliding(LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.hasEffect(ModEffects.NIRVANA)) {
            return false;
        }
        if (player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable()
                || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) {
            return false;
        }
        return player instanceof ServerPlayer serverPlayer
                ? serverPlayer.getLastClientInput().jump()
                : clientJumpHeld.test(player);
    }

    /** Every tick while gliding: no fall damage builds up and a fast fall slows down. */
    public static void tickGlide(LivingEntity entity) {
        if (!isGliding(entity)) {
            return;
        }
        entity.resetFallDistance();
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < -GLIDE_MAX_FALL_SPEED) {
            double y = movement.y + (-GLIDE_MAX_FALL_SPEED - movement.y) * GLIDE_BRAKE;
            entity.setDeltaMovement(movement.x, y, movement.z);
        }
    }

    /** Living things nearby show through walls; invisible ones stay hidden. */
    public static boolean reveals(Player viewer, Entity target) {
        return viewer.hasEffect(ModEffects.NIRVANA)
                && target != viewer
                && target instanceof LivingEntity
                && !(target instanceof ArmorStand)
                && !target.isInvisible()
                && viewer.distanceToSqr(target) <= THIRD_EYE_RANGE * THIRD_EYE_RANGE;
    }
}
