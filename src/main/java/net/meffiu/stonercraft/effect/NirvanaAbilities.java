package net.meffiu.stonercraft.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Rules of Nirvana's abilities: gliding (levitation), seeing living things (third eye) and good vibes. */
public final class NirvanaAbilities {
    // Same cap as vanilla Slow Falling
    public static final double GLIDE_GRAVITY = 0.01;
    // Pressing jump in the middle of a fast fall brakes down to Slow Falling's top speed
    private static final double GLIDE_MAX_FALL_SPEED = 0.5;
    private static final double GLIDE_BRAKE = 0.2;
    public static final double THIRD_EYE_RANGE = 48.0;
    // Good vibes: these never turn on a player in Nirvana unless attacked first
    public static final TagKey<EntityType<?>> CALM_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, StonerCraft.id("nirvana_calm"));
    private static final double PACK_HEIGHT = 10.0;
    // Advancement deeds: a glide this far down, and a stare checked as strictly as the enderman does
    private static final double LONG_GLIDE_BLOCKS = 30.0;
    private static final double STARE_RANGE = 32.0;
    private static final double STARE_CONE = 0.025;
    private static final int STARE_CHECK_TICKS = 10;

    // Only the client knows its own keys before the server does, so the client plugs this in
    private static Predicate<Player> clientJumpHeld = player -> false;

    private NirvanaAbilities() {
    }

    public static void initialize() {
        // Before the damage, so the mob's own revenge already finds it provoked
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof Mob victim && victim.is(CALM_MOBS)
                    && source.getEntity() instanceof Player player && player.hasEffect(ModEffects.NIRVANA)) {
                provoke(victim, player);
            }
            return true;
        });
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

    /** Every tick of every living entity. */
    public static void tick(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            trackLongGlide(player);
            trackStare(player);
        }
        tickGlide(entity);
    }

    /** While gliding no fall damage builds up and a fast fall slows down. */
    private static void tickGlide(LivingEntity entity) {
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

    /** Height lost while gliding adds up until the player lands. */
    private static void trackLongGlide(ServerPlayer player) {
        if (!player.hasEffect(ModEffects.NIRVANA) || player.onGround() || player.isInWater()) {
            player.removeAttached(ModAttachments.GLIDE);
            return;
        }
        ModAttachments.Glide glide = player.getAttached(ModAttachments.GLIDE);
        double descended = glide == null ? 0.0 : glide.descended();
        if (glide != null && isGliding(player)) {
            descended += Math.max(0.0, glide.lastY() - player.getY());
        }
        if (descended >= LONG_GLIDE_BLOCKS) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.LONG_GLIDE);
        }
        player.setAttached(ModAttachments.GLIDE, new ModAttachments.Glide(player.getY(), descended));
    }

    /** Looking a calm enderman in the eyes. */
    private static void trackStare(ServerPlayer player) {
        if (player.tickCount % STARE_CHECK_TICKS != 0 || !player.hasEffect(ModEffects.NIRVANA)) {
            return;
        }
        boolean stared = !player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(STARE_RANGE),
                mob -> mob.is(EntityTypes.ENDERMAN) && isCalmedBy(mob, player)
                        && mob.isLookingAtMe(player, STARE_CONE, true, false, mob.getEyeY())).isEmpty();
        if (stared) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.STARED_AT_ENDERMAN);
        }
    }

    /** Whether this mob leaves the target alone because of the target's good vibes. */
    public static boolean isCalmedBy(Mob mob, LivingEntity target) {
        if (!(target instanceof Player player) || !player.hasEffect(ModEffects.NIRVANA) || !mob.is(CALM_MOBS)) {
            return false;
        }
        Map<UUID, Long> provoked = mob.getAttached(ModAttachments.PROVOKED_BY);
        return provoked == null || provoked.getOrDefault(player.getUUID(), 0L) <= mob.level().getGameTime();
    }

    /** Animals follow a player in Nirvana as if they held their food. */
    public static boolean drawsAnimals(LivingEntity entity) {
        return entity.hasEffect(ModEffects.NIRVANA);
    }

    /**
     * The attacked mob and its kind around it may fight back. This only lifts the calm: who actually
     * gets angry is still up to vanilla's own pack alerts.
     */
    private static void provoke(Mob victim, Player player) {
        double range = victim.getAttributeValue(Attributes.FOLLOW_RANGE);
        long until = victim.level().getGameTime() + HighEffects.NIRVANA_TICKS;
        for (Mob mob : victim.level().getEntitiesOfClass(Mob.class,
                victim.getBoundingBox().inflate(range, PACK_HEIGHT, range),
                other -> other.getType() == victim.getType())) {
            Map<UUID, Long> provoked = new HashMap<>(mob.getAttachedOrElse(ModAttachments.PROVOKED_BY, Map.of()));
            provoked.put(player.getUUID(), until);
            mob.setAttached(ModAttachments.PROVOKED_BY, Map.copyOf(provoked));
        }
    }

    /** Mobs nearby show through walls; invisible ones stay hidden, and so do players, who could not counter it. */
    public static boolean reveals(Player viewer, Entity target) {
        return viewer.hasEffect(ModEffects.NIRVANA)
                && target instanceof LivingEntity
                && !(target instanceof Player)
                && !(target instanceof ArmorStand)
                && !target.isInvisible()
                && viewer.distanceToSqr(target) <= THIRD_EYE_RANGE * THIRD_EYE_RANGE;
    }
}
