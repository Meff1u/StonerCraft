package net.meffiu.stonercraft.effect;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.LitJointItem;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.StrainTraits;
import net.meffiu.stonercraft.item.VaporizerItem;
import net.meffiu.stonercraft.network.CoughPayload;
import net.meffiu.stonercraft.network.ModNetworking;
import net.meffiu.stonercraft.network.PlayerAnimationPayload;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Smoke and coughing around a smoker, shared by joints, the bong and the vaporizer. */
public final class Smoking {
    // Chance to cough on a puff with fresh lungs; harsher smoke from worse flowers
    public static final float COUGH_CHANCE_LOW = 0.25f;
    public static final float COUGH_CHANCE_MEDIUM = 0.12f;
    public static final float COUGH_CHANCE_HIGH = 0.05f;
    public static final float COUGH_MULTIPLIER_CURED = 0.5f;
    public static final float MAX_COUGH_CHANCE = 0.85f;

    // Every point of recent smoking raises the chance by this share
    public static final float CHANCE_PER_INTENSITY = 0.25f;
    public static final int INTENSITY_DECAY_TICKS = 8 * 20;

    // The effect lasts the base, plus time per intensity point, plus a random extra
    public static final int COUGH_BASE_TICKS = 3 * 20;
    public static final int COUGH_TICKS_PER_INTENSITY = 20;
    public static final int COUGH_RANDOM_TICKS = 4 * 20;
    public static final int COUGH_MAX_TICKS = 15 * 20;
    // Smoking this much brings level II
    public static final float STRONG_COUGH_INTENSITY = 6.0f;

    public static final int FIT_MIN_TICKS = 2 * 20;
    public static final int FIT_MAX_TICKS = 4 * 20;
    public static final int STRONG_FIT_MIN_TICKS = 30;
    public static final int STRONG_FIT_MAX_TICKS = 50;
    // A held use key would restart the inhale at once, so a fit also blocks it for a moment
    private static final int FIT_BLOCK_TICKS = 20;
    private static final int FIT_PARTICLES = 6;
    // A fit is one to three coughs: chances of at least a second and a third, per level
    private static final float[] DOUBLE_COUGH_CHANCE = {0.5f, 0.8f};
    private static final float[] TRIPLE_COUGH_CHANCE = {0.15f, 0.35f};
    private static final int COUGH_GAP_MIN_TICKS = 6;
    private static final int COUGH_GAP_MAX_TICKS = 8;
    // A lone cough takes any pitch; a run starts high and sinks and fades like breath running out
    private static final float COUGH_MIN_PITCH = 0.8f;
    private static final float COUGH_MAX_PITCH = 1.5f;
    private static final float RUN_MIN_PITCH = 1.15f;
    private static final float RUN_PITCH_STEP = 0.86f;
    private static final float COUGH_VOLUME = 0.8f;
    private static final float RUN_VOLUME_STEP = 0.85f;
    private static final double DRAGON_RANGE = 64.0;

    /** What the smoke comes out of: how harsh it is and how much it adds to the intensity. */
    public enum Tool {
        JOINT(1.0f, 1.0f),
        BONG(1.5f, 2.0f),
        DIRTY_BONG(2.5f, 2.0f),
        VAPORIZER(0.0f, 0.5f),
        DIRTY_VAPORIZER(1.0f, 0.5f);

        private final float coughMultiplier;
        private final float intensity;

        Tool(float coughMultiplier, float intensity) {
            this.coughMultiplier = coughMultiplier;
            this.intensity = intensity;
        }

        public float coughMultiplier() {
            return coughMultiplier;
        }

        public float intensity() {
            return intensity;
        }
    }

    private Smoking() {
    }

    /**
     * Breathes out one puff of this flower or joint and rolls for a cough.
     *
     * @param particles      smoke puffs on a normal exhale
     * @param coughParticles smoke puffs when the puff makes the user cough
     */
    public static void puff(ServerLevel level, LivingEntity user, DataComponentGetter flower, Tool tool,
            int particles, int coughParticles, ParticleOptions smoke) {
        if (user instanceof ServerPlayer player) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.PUFF);
            // No player condition can look for another entity nearby
            if (level.getDragons().stream().anyMatch(dragon -> dragon.closerThan(player, DRAGON_RANGE))) {
                ModCriteria.DEED.trigger(player, DeedTrigger.Deed.PUFF_NEAR_DRAGON);
            }
            switch (tool) {
                case BONG, DIRTY_BONG -> ModCriteria.DEED.trigger(player, DeedTrigger.Deed.BONG_HIT);
                case VAPORIZER, DIRTY_VAPORIZER -> ModCriteria.DEED.trigger(player, DeedTrigger.Deed.VAPE_PUFF);
                case JOINT -> {
                }
            }
        }
        RandomSource random = level.getRandom();
        long now = level.getGameTime();
        // The puff just taken only counts from the next one on
        float intensity = intensity(user, now);
        user.setAttached(ModAttachments.SMOKE_INTENSITY, new ModAttachments.SmokeIntensity(intensity + tool.intensity(), now));

        boolean cough = ServerConfig.get().coughing() && random.nextFloat() < coughChance(flower, tool, intensity);
        exhale(level, user, cough ? coughParticles : particles, cough, smoke);
        if (cough) {
            int duration = Math.min(COUGH_MAX_TICKS, COUGH_BASE_TICKS
                    + Math.round(intensity * COUGH_TICKS_PER_INTENSITY) + random.nextInt(COUGH_RANDOM_TICKS + 1));
            int amplifier = intensity >= STRONG_COUGH_INTENSITY ? 1 : 0;
            user.addEffect(new MobEffectInstance(ModEffects.COUGH, duration, amplifier));
            // The first fit comes with the exhale; the item is mid-finish here, so nothing to interrupt
            fit(level, user, amplifier);
        }
        BadTrips.onDose(level, user, flower, tool.intensity(), true);
        DryMouth.onDose(level, user, flower);
    }

    private static float coughChance(DataComponentGetter flower, Tool tool, float intensity) {
        float chance = switch (flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)) {
            case LOW -> COUGH_CHANCE_LOW;
            case MEDIUM -> COUGH_CHANCE_MEDIUM;
            case HIGH -> COUGH_CHANCE_HIGH;
        };
        if (flower.get(ModDataComponents.HEMP_CURED) != null) {
            chance *= COUGH_MULTIPLIER_CURED;
        }
        HempStrain strain = flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        chance *= StrainTraits.of(strain, flower.get(ModDataComponents.HEMP_FATHER)).harshness();
        return Math.min(MAX_COUGH_CHANCE, chance * tool.coughMultiplier() * (1.0f + CHANCE_PER_INTENSITY * intensity));
    }

    private static float intensity(LivingEntity user, long now) {
        ModAttachments.SmokeIntensity last = user.getAttached(ModAttachments.SMOKE_INTENSITY);
        if (last == null) {
            return 0.0f;
        }
        return Math.max(0.0f, last.value() - (now - last.time()) / (float) INTENSITY_DECAY_TICKS);
    }

    /** Runs the cough effect: the rest of the current fit, then the next fit when it is due. */
    static void tickCough(ServerLevel level, LivingEntity user, int amplifier) {
        ModAttachments.CoughFit fit = user.getAttached(ModAttachments.COUGH_FIT);
        long now = level.getGameTime();
        if (fit == null || now >= fit.next()) {
            interrupt(user);
            smoke(level, user, FIT_PARTICLES, true, ModParticles.SMOKE);
            fit(level, user, amplifier);
        } else if (fit.coughsLeft() > 0 && now >= fit.coughAt()) {
            coughOnce(level, user, fit.pitch(), fit.volume());
            smoke(level, user, FIT_PARTICLES / 2, true, ModParticles.SMOKE);
            user.setAttached(ModAttachments.COUGH_FIT, new ModAttachments.CoughFit(fit.time(), fit.next(),
                    fit.coughsLeft() - 1, now + coughGap(level.getRandom()),
                    fit.pitch() * RUN_PITCH_STEP, fit.volume() * RUN_VOLUME_STEP));
        }
    }

    /** Breaks off whatever the user is smoking. */
    private static void interrupt(LivingEntity user) {
        if (!user.isUsingItem()) {
            return;
        }
        ItemStack used = user.getUseItem();
        if (used.getItem() instanceof LitJointItem || used.getItem() instanceof VaporizerItem) {
            if (user instanceof Player player) {
                player.getCooldowns().addCooldown(used, FIT_BLOCK_TICKS);
            }
            user.stopUsingItem();
        }
    }

    /** Whether a fit just happened, for the bong, which is not an item in use. */
    public static boolean isInCoughingFit(LivingEntity user) {
        ModAttachments.CoughFit fit = user.getAttached(ModAttachments.COUGH_FIT);
        return fit != null && user.hasEffect(ModEffects.COUGH)
                && user.level().getGameTime() - fit.time() < FIT_BLOCK_TICKS;
    }

    /** Starts a fit with its first cough; {@link #tickCough} plays the others. */
    private static void fit(ServerLevel level, LivingEntity user, int amplifier) {
        RandomSource random = level.getRandom();
        int strength = Math.min(amplifier, 1);
        float roll = random.nextFloat();
        int coughs = roll < TRIPLE_COUGH_CHANCE[strength] ? 3 : roll < DOUBLE_COUGH_CHANCE[strength] ? 2 : 1;
        float minPitch = coughs == 1 ? COUGH_MIN_PITCH : RUN_MIN_PITCH;
        float pitch = minPitch + random.nextFloat() * (COUGH_MAX_PITCH - minPitch);
        coughOnce(level, user, pitch, COUGH_VOLUME);
        // Sculk hears it
        user.gameEvent(GameEvent.ENTITY_ACTION);
        int min = amplifier > 0 ? STRONG_FIT_MIN_TICKS : FIT_MIN_TICKS;
        int max = amplifier > 0 ? STRONG_FIT_MAX_TICKS : FIT_MAX_TICKS;
        long now = level.getGameTime();
        user.setAttached(ModAttachments.COUGH_FIT, new ModAttachments.CoughFit(now, now + min + random.nextInt(max - min + 1),
                coughs - 1, now + coughGap(random), pitch * RUN_PITCH_STEP, COUGH_VOLUME * RUN_VOLUME_STEP));
    }

    private static int coughGap(RandomSource random) {
        return COUGH_GAP_MIN_TICKS + random.nextInt(COUGH_GAP_MAX_TICKS - COUGH_GAP_MIN_TICKS + 1);
    }

    /** The sound and the camera kick of a single cough. */
    private static void coughOnce(ServerLevel level, LivingEntity user, float pitch, float volume) {
        level.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.COUGH, user.getSoundSource(), volume, pitch);
        if (user instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, CoughPayload.INSTANCE);
            ModNetworking.sendAnimation(player, PlayerAnimationPayload.Animation.COUGH, InteractionHand.MAIN_HAND);
        }
    }

    private static void exhale(ServerLevel level, LivingEntity user, int count, boolean cough, ParticleOptions smoke) {
        smoke(level, user, count, cough, smoke);
        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.FIRE_EXTINGUISH, user.getSoundSource(), 0.15f, 0.5f + level.getRandom().nextFloat() * 0.2f);
    }

    /** Blows {@code count} smoke particles out of the mouth; a cough spreads them wider. */
    private static void smoke(ServerLevel level, LivingEntity user, int count, boolean cough, ParticleOptions smoke) {
        RandomSource random = level.getRandom();
        Vec3 mouth = mouth(user);
        Vec3 look = user.getLookAngle();
        float spread = cough ? 0.5f : 0.2f;
        // Count 0 makes the offsets a direction, so each particle drifts out of the mouth
        for (int i = 0; i < count; i++) {
            Vec3 dir = look.add((random.nextFloat() - 0.5f) * spread, (random.nextFloat() - 0.3f) * spread, (random.nextFloat() - 0.5f) * spread);
            level.sendParticles(smoke, mouth.x, mouth.y, mouth.z, 0, dir.x, dir.y, dir.z, 0.04 + random.nextFloat() * 0.04);
        }
    }

    public static Vec3 mouth(LivingEntity user) {
        return user.getEyePosition().add(user.getLookAngle().scale(0.3)).add(0.0, -0.1, 0.0);
    }

    private static double side(LivingEntity user, InteractionHand hand) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? user.getMainArm() : user.getMainArm().getOpposite();
        return arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
    }

    /** Roughly the tip of something held in that hand while the arm hangs in front of the body. */
    public static Vec3 heldTip(LivingEntity user, InteractionHand hand) {
        float yaw = user.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
        return user.position().add(forward.scale(0.5)).add(right.scale(0.38 * side(user, hand)))
                .add(0.0, user.getBbHeight() * 0.62, 0.0);
    }

    /** The tip of something held to the mouth (a joint during a puff): in front of the face, a little to its side. */
    public static Vec3 tipAtMouth(LivingEntity user, InteractionHand hand) {
        float yaw = user.getYRot() * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
        return mouth(user).add(user.getLookAngle().scale(0.2)).add(right.scale(0.12 * side(user, hand)));
    }
}
