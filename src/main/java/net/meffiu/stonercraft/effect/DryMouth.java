package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * Cottonmouth: now and then overdoing it leaves the mouth dry. It never runs out; every dose taken
 * while it lasts makes it worse, and only a drink of water (or milk) ends it.
 */
public final class DryMouth {
    // Same odds as Unease, rolled separately: a safe margin, then a small chance that grows with the excess
    public static final float SAFE_EXCESS = BadTrips.SAFE_EXCESS;
    public static final float BASE_CHANCE = 0.002f;
    public static final float CHANCE_PER_EXCESS = 0.025f;
    public static final float MAX_CHANCE = 0.3f;
    public static final float CHANCE_MULTIPLIER_LOW = 1.2f;
    public static final float CHANCE_MULTIPLIER_MEDIUM = 1.0f;
    public static final float CHANCE_MULTIPLIER_HIGH = 0.7f;
    public static final float CHANCE_MULTIPLIER_CURED = 0.7f;

    // Per level (vanilla multiplies by amplifier + 1)
    public static final int MAX_AMPLIFIER = 4;
    public static final double SPEED = -0.025;
    public static final double BREAK_SPEED = -0.06;
    public static final float EXHAUSTION = 0.08f;
    // From this level on there is no sprinting
    public static final int NO_SPRINT_AMPLIFIER = 2;

    public static final String DRY_KEY = "message.stonercraft.dry_mouth";

    private DryMouth() {
    }

    /** Called after {@link BadTrips#onDose}, which has already counted the dose. */
    static void onDose(ServerLevel level, LivingEntity user, DataComponentGetter flower) {
        if (!(user instanceof ServerPlayer player) || !ServerConfig.get().dryMouth()
                || player.hasEffect(ModEffects.NIRVANA)) {
            return;
        }
        MobEffectInstance current = player.getEffect(ModEffects.DRY_MOUTH);
        if (current != null) {
            // Ignoring it makes it worse, with no roll
            if (current.getAmplifier() < MAX_AMPLIFIER) {
                give(player, current.getAmplifier() + 1);
            }
        } else if (level.getRandom().nextFloat() < chance(flower, BadTrips.excess(player, level.getGameTime()))) {
            give(player, 0);
            player.sendOverlayMessage(Component.translatable(DRY_KEY));
        }
    }

    private static void give(ServerPlayer player, int amplifier) {
        player.addEffect(new MobEffectInstance(ModEffects.DRY_MOUTH, MobEffectInstance.INFINITE_DURATION, amplifier));
    }

    private static float chance(DataComponentGetter flower, float excess) {
        float chance = BASE_CHANCE + CHANCE_PER_EXCESS * Math.max(0.0f, excess - SAFE_EXCESS);
        chance *= switch (flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)) {
            case LOW -> CHANCE_MULTIPLIER_LOW;
            case MEDIUM -> CHANCE_MULTIPLIER_MEDIUM;
            case HIGH -> CHANCE_MULTIPLIER_HIGH;
        };
        if (flower.get(ModDataComponents.HEMP_CURED) != null) {
            chance *= CHANCE_MULTIPLIER_CURED;
        }
        return Math.min(MAX_CHANCE, chance);
    }

    /** Called before a consumable is used up: a bottle of plain water ends it. */
    public static void onDrank(ServerPlayer player, ItemStack stack) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion != null && potion.is(Potions.WATER) && player.removeEffect(ModEffects.DRY_MOUTH)) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.WET_WHISTLE);
        }
    }
}
