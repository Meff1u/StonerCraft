package net.meffiu.stonercraft.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.item.HempEdibleItem;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * Eaten hemp waits before it works, then lasts much longer than smoke. Portions add up: each gives points,
 * and the points of a strain set its level for as long as that effect lasts. Doses and points are saved with
 * the player, so a relog does not lose them; milk and death do.
 */
public final class Edibles {
    public static final String ONSET_KEY = "message.stonercraft.edible.onset";
    public static final int ONSET_TICKS = 90 * 20;
    public static final float DURATION_MULTIPLIER_HIGH = 1.5f;
    // Edibles last longer than smoke, so they have their own limit
    public static final int MAX_TICKS = 12 * 60 * 20;
    // Points that levels I, II and III take
    private static final int[] LEVEL_POINTS = {1, 3, 6};

    /** How strong a food is: its points, the time it gives and how much it adds to the bad trip excess. */
    public enum Kind {
        COOKIE(1, 3 * 60 * 20, 1.0f),
        BROWNIE(3, 6 * 60 * 20, 2.0f);

        private final int points;
        private final int ticks;
        private final float intensity;

        Kind(int points, int ticks, float intensity) {
            this.points = points;
            this.ticks = ticks;
            this.intensity = intensity;
        }

        public int points() {
            return points;
        }

        public int ticks() {
            return ticks;
        }

        public float intensity() {
            return intensity;
        }
    }

    /** The food as eaten (genetics and quality are its components) and when it kicks in. */
    public record PendingDose(ItemStackTemplate food, long applyAt) {
        public static final Codec<PendingDose> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ItemStackTemplate.CODEC.fieldOf("food").forGetter(PendingDose::food),
                Codec.LONG.fieldOf("apply_at").forGetter(PendingDose::applyAt)
        ).apply(instance, PendingDose::new));
    }

    private Edibles() {
    }

    /** The points a strain needs for level I, II and III. */
    public static int pointsFor(int amplifier) {
        return LEVEL_POINTS[amplifier];
    }

    public static void eat(ServerPlayer player, ItemStack food) {
        List<PendingDose> doses = new ArrayList<>(player.getAttachedOrElse(ModAttachments.PENDING_DOSES, List.of()));
        if (!doses.isEmpty()) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.IMPATIENT_BITE);
        }
        doses.add(new PendingDose(ItemStackTemplate.fromNonEmptyStack(food), player.level().getGameTime() + ONSET_TICKS));
        player.setAttached(ModAttachments.PENDING_DOSES, List.copyOf(doses));
    }

    /** Runs after a player's effects have ticked, where adding another effect is safe. */
    public static void tick(ServerPlayer player) {
        List<PendingDose> doses = player.getAttached(ModAttachments.PENDING_DOSES);
        if (doses == null || !player.isAlive()) {
            return;
        }
        long now = player.level().getGameTime();
        List<PendingDose> waiting = doses.stream().filter(dose -> dose.applyAt() > now).toList();
        if (waiting.size() == doses.size()) {
            return;
        }
        if (waiting.isEmpty()) {
            player.removeAttached(ModAttachments.PENDING_DOSES);
        } else {
            player.setAttached(ModAttachments.PENDING_DOSES, waiting);
        }
        for (PendingDose dose : doses) {
            if (dose.applyAt() <= now) {
                kickIn(player, dose.food().create());
            }
        }
    }

    /**
     * Adds a portion's points to a strain and returns the level reached (0 = I). A portion only counts up
     * to what its quality can reach, so common food cannot be saved up for a premium bite.
     */
    static int addPoints(LivingEntity user, HempStrain strain, int points, int maxAmplifier) {
        Map<HempStrain, Integer> all = new HashMap<>(user.getAttachedOrElse(ModAttachments.EDIBLE_POINTS, Map.of()));
        int before = all.getOrDefault(strain, 0);
        int total = Math.max(before, Math.min(before + points, LEVEL_POINTS[maxAmplifier]));
        all.put(strain, total);
        user.setAttached(ModAttachments.EDIBLE_POINTS, Map.copyOf(all));

        int level = 0;
        while (level < maxAmplifier && total >= LEVEL_POINTS[level + 1]) {
            level++;
        }
        return level;
    }

    /** Points last as long as the effect they built, however it ends. */
    public static void onEffectRemoved(LivingEntity user, MobEffectInstance effect) {
        Map<HempStrain, Integer> all = user.getAttached(ModAttachments.EDIBLE_POINTS);
        if (all == null) {
            return;
        }
        Map<HempStrain, Integer> left = new HashMap<>(all);
        left.keySet().removeIf(strain -> effect.is(HighEffects.effectOf(strain)));
        if (left.size() < all.size()) {
            user.setAttached(ModAttachments.EDIBLE_POINTS, Map.copyOf(left));
        }
    }

    private static void kickIn(ServerPlayer player, ItemStack food) {
        if (!(food.getItem() instanceof HempEdibleItem edible)) {
            return;
        }
        player.sendOverlayMessage(Component.translatable(ONSET_KEY, food.getHoverName()));
        HighEffects.applyEdible(player, food, edible.kind());
        // Food kicks in on its own, so it never cuts a warning short
        BadTrips.onDose(player.level(), player, food, edible.kind().intensity(), false);
        DryMouth.onDose(player.level(), player, food);
    }
}
