package net.meffiu.stonercraft.effect;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.network.CoughPayload;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Smoke and coughing around a smoker, shared by joints and the bong. */
public final class Smoking {
    // Harsher smoke from worse flowers
    private static final float COUGH_CHANCE_LOW = 0.4f;
    private static final float COUGH_CHANCE_MEDIUM = 0.2f;
    private static final float COUGH_CHANCE_HIGH = 0.05f;
    private static final float COUGH_MULTIPLIER_CURED = 0.5f;

    private Smoking() {
    }

    /** Chance to cough on a puff of this flower or joint. */
    public static float coughChance(DataComponentGetter flower) {
        float chance = switch (flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)) {
            case LOW -> COUGH_CHANCE_LOW;
            case MEDIUM -> COUGH_CHANCE_MEDIUM;
            case HIGH -> COUGH_CHANCE_HIGH;
        };
        return flower.get(ModDataComponents.HEMP_CURED) != null ? chance * COUGH_MULTIPLIER_CURED : chance;
    }

    /** Blows {@code count} smoke particles out of the mouth; a cough spreads them wider. */
    public static void exhale(ServerLevel level, LivingEntity user, int count, boolean cough) {
        exhale(level, user, count, cough, ParticleTypes.WHITE_SMOKE);
    }

    public static void exhale(ServerLevel level, LivingEntity user, int count, boolean cough, ParticleOptions smoke) {
        RandomSource random = level.getRandom();
        Vec3 mouth = mouth(user);
        Vec3 look = user.getLookAngle();
        float spread = cough ? 0.5f : 0.2f;
        // Count 0 makes the offsets a direction, so each particle drifts out of the mouth
        for (int i = 0; i < count; i++) {
            Vec3 dir = look.add((random.nextFloat() - 0.5f) * spread, (random.nextFloat() - 0.3f) * spread, (random.nextFloat() - 0.5f) * spread);
            level.sendParticles(smoke, mouth.x, mouth.y, mouth.z, 0, dir.x, dir.y, dir.z, 0.04 + random.nextFloat() * 0.04);
        }
        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.FIRE_EXTINGUISH, user.getSoundSource(), 0.15f, 0.5f + random.nextFloat() * 0.2f);
    }

    public static void cough(ServerLevel level, LivingEntity user) {
        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.PANDA_SNEEZE, user.getSoundSource(), 0.8f, 0.7f + level.getRandom().nextFloat() * 0.15f);
        if (user instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, CoughPayload.INSTANCE);
        }
    }

    public static Vec3 mouth(LivingEntity user) {
        return user.getEyePosition().add(user.getLookAngle().scale(0.3)).add(0.0, -0.1, 0.0);
    }
}
