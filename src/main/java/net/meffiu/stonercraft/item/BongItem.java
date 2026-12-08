package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.entity.BongBlockEntity;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.Smoking;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A bong carried in the hand. What use does depends on the other hand: an igniter takes a hit, a
 * dried flower packs the bowl, a water bottle fills it, and anything else places the bong. The
 * igniter is only worn when it lights a cold bowl, like lighting a joint once.
 */
public class BongItem extends BlockItem {
    public static final int HIT_TICKS = BongBlockEntity.LIFT_TICKS + BongBlockEntity.INHALE_TICKS;
    public static final int PACK_TICKS = 20;
    // A cold bowl lit with a lighter: lid open, wheel and flame over the bowl (it catches on the lift tick), lid shut
    public static final int LIGHTER_OPEN_TICK = 2;
    public static final int LIGHTER_STRIKE_TICK = 5;
    public static final int LIGHTER_FLAME_END_TICK = 14;
    public static final int LIGHTER_CLOSE_TICK = 16;
    private static final int HIT_COOLDOWN = 20;
    // A hit this soon after another player's counts as passing the bong
    private static final int SHARE_WINDOW_TICKS = 30 * 20;
    private static final int BUBBLE_INTERVAL = 4;
    // Points of the bong held at the mouth (see held)
    private static final double NECK_HEIGHT = 24.0;
    private static final Vec3 WATER = new Vec3(0.2, -7.2, 8.8);
    private static final Vec3 MOUTHPIECE = new Vec3(0.0, 0.9, 5.3);
    private static final Vec3 BOWL = new Vec3(3.7, -3.2, 9.7);
    private static final int EXHALE_PARTICLES = 24;
    private static final int COUGH_PARTICLES = 32;
    private static final int BAR_COLOR = 0x8FD3E8;

    public static final String TOOLTIP_KEY = "tooltip.stonercraft.bong";
    public static final String WATER_KEY = "tooltip.stonercraft.bong.water";
    public static final String BOWL_KEY = "tooltip.stonercraft.bong.bowl";
    public static final String BOWL_EMPTY_KEY = "tooltip.stonercraft.bong.bowl_empty";
    public static final String HITS_LEFT_KEY = "tooltip.stonercraft.bong.hits_left";
    public static final String EMPTY_BOWL_MESSAGE_KEY = "message.stonercraft.bong_empty_bowl";

    public BongItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** What use does with this bong, decided by the other hand. */
    public enum Action {
        HIT,
        PACK,
        FILL,
        /** Nothing in the other hand the bong works with: it is placed. */
        NONE;

        public static Action of(ItemStack other) {
            if (other.is(JointItem.IGNITERS)) {
                return HIT;
            }
            if (other.is(ModItems.DRIED_HEMP_FLOWER) || other.is(ModItems.HEMP_FLOWER)) {
                return PACK;
            }
            return BongBlock.isWaterBottle(other) ? FILL : NONE;
        }
    }

    /** The action for a bong held by the user, whichever hand it is in. */
    public static Action actionOf(LivingEntity user, ItemStack bong) {
        return Action.of(user.getItemInHand(otherHand(user, bong)));
    }

    private static InteractionHand otherHand(LivingEntity user, ItemStack bong) {
        return user.getMainHandItem() == bong ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public static boolean isLit(ItemStack bong, long gameTime) {
        Long litUntil = bong.get(ModDataComponents.BONG_LIT_UNTIL);
        return litUntil != null && gameTime < litUntil;
    }

    // Aimed at a block, the other hand decides between using the bong and placing it
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && actionOf(player, context.getItemInHand()) != Action.NONE) {
            // Passing on lets the game call use for the same hand
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bong = player.getItemInHand(hand);
        InteractionHand otherHand = JointItem.opposite(hand);
        ItemStack other = player.getItemInHand(otherHand);
        return switch (Action.of(other)) {
            case FILL -> fill(level, player, bong, other, otherHand);
            case PACK -> {
                if (!other.is(ModItems.DRIED_HEMP_FLOWER)) {
                    yield fail(level, player, RollingPaperItem.NEEDS_DRYING_KEY);
                }
                if (bong.has(ModDataComponents.BONG_LOAD)) {
                    yield InteractionResult.PASS;
                }
                player.startUsingItem(hand);
                yield InteractionResult.CONSUME;
            }
            case HIT -> {
                if (bong.getOrDefault(ModDataComponents.BONG_WATER, BongBlock.Water.EMPTY) == BongBlock.Water.EMPTY) {
                    yield fail(level, player, BongBlock.NEEDS_WATER_KEY);
                }
                if (!bong.has(ModDataComponents.BONG_LOAD)) {
                    yield fail(level, player, EMPTY_BOWL_MESSAGE_KEY);
                }
                if (player.isUnderWater()) {
                    yield InteractionResult.FAIL;
                }
                if (!isLit(bong, level.getGameTime()) && !Igniters.canIgnite(other)) {
                    yield LighterItem.sparkEmpty(level, player);
                }
                player.startUsingItem(hand);
                yield InteractionResult.CONSUME;
            }
            case NONE -> InteractionResult.PASS;
        };
    }

    private static InteractionResult fill(Level level, Player player, ItemStack bong, ItemStack bottle, InteractionHand bottleHand) {
        if (bong.getOrDefault(ModDataComponents.BONG_WATER, BongBlock.Water.EMPTY) == BongBlock.Water.CLEAN) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            player.setItemInHand(bottleHand, ItemUtils.createFilledResult(bottle, player, new ItemStack(Items.GLASS_BOTTLE)));
            bong.set(ModDataComponents.BONG_WATER, BongBlock.Water.CLEAN);
            bong.remove(ModDataComponents.BONG_RESIDUE);
        }
        player.playSound(SoundEvents.BOTTLE_EMPTY, 1.0f, 1.0f);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fail(Level level, Player player, String messageKey) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(messageKey));
        }
        return InteractionResult.FAIL;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return actionOf(user, stack) == Action.PACK ? PACK_TICKS : HIT_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // The body animation comes from the client (client.animation)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Action action = actionOf(user, stack);
        if (action == Action.PACK) {
            if (ticksRemaining % 6 == 0) {
                serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BUNDLE_INSERT,
                        user.getSoundSource(), 0.4f, 1.4f + serverLevel.getRandom().nextFloat() * 0.3f);
            }
            return;
        }
        // The other hand let go of the igniter
        if (action != Action.HIT) {
            user.stopUsingItem();
            return;
        }
        int held = HIT_TICKS - ticksRemaining;
        lighterSounds(serverLevel, user, stack, held);
        if (held < BongBlockEntity.LIFT_TICKS) {
            return;
        }
        if (held == BongBlockEntity.LIFT_TICKS && !isLit(stack, serverLevel.getGameTime())) {
            light(serverLevel, user, stack);
        }
        if (held % BUBBLE_INTERVAL == 0) {
            float progress = (held - BongBlockEntity.LIFT_TICKS) / (float) BongBlockEntity.INHALE_TICKS;
            bubble(serverLevel, user, stack, progress);
        }
    }

    /** The bowl catches as the bong reaches the mouth; a cold bowl costs the igniter one use. */
    private static void light(ServerLevel level, LivingEntity user, ItemStack bong) {
        InteractionHand igniterHand = otherHand(user, bong);
        ItemStack igniter = user.getItemInHand(igniterHand);
        if (!Igniters.canIgnite(igniter)) {
            user.stopUsingItem();
            return;
        }
        Igniters.wear(igniter, user, igniterHand);
        bong.set(ModDataComponents.BONG_LIT_UNTIL, level.getGameTime() + BongBlock.BURN_OUT_TICKS);
        // The lighter's strike was heard already
        if (!Igniters.isLighter(igniter)) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), Igniters.sound(igniter), user.getSoundSource(),
                    0.8f, 0.9f + level.getRandom().nextFloat() * 0.3f);
        }
    }

    /**
     * Whether this hit lights the bowl with a lighter: the lid, wheel and flame of the bong_hit_lighter
     * animation and the item model follow LIGHTER_*_TICK. A bowl that is still lit needs no flame.
     */
    public static boolean lightsWithLighter(LivingEntity user, ItemStack bong, int held, long gameTime) {
        if (!Igniters.isLighter(user.getItemInHand(otherHand(user, bong)))) {
            return false;
        }
        if (held < BongBlockEntity.LIFT_TICKS) {
            return !isLit(bong, gameTime);
        }
        // Lit on the lift tick of this very hit
        Long litUntil = bong.get(ModDataComponents.BONG_LIT_UNTIL);
        return litUntil != null && litUntil == gameTime - (held - BongBlockEntity.LIFT_TICKS) + BongBlock.BURN_OUT_TICKS;
    }

    private static void lighterSounds(ServerLevel level, LivingEntity user, ItemStack bong, int held) {
        if (held != LIGHTER_OPEN_TICK && held != LIGHTER_STRIKE_TICK && held != LIGHTER_CLOSE_TICK) {
            return;
        }
        if (!lightsWithLighter(user, bong, held, level.getGameTime())) {
            return;
        }
        if (held == LIGHTER_OPEN_TICK) {
            LighterItem.playOpen(level, user);
        } else if (held == LIGHTER_STRIKE_TICK) {
            LighterItem.playStrike(level, user);
        } else {
            LighterItem.playClose(level, user);
        }
    }

    /** Bubbles in the water and smoke filling the neck, getting busier as the inhale goes on. */
    private static void bubble(ServerLevel level, LivingEntity user, ItemStack bong, float progress) {
        RandomSource random = level.getRandom();
        boolean dirty = isDirty(bong);
        // Dirty water bubbles lower and heavier
        float basePitch = dirty ? 0.6f : 0.8f;
        Vec3 water = held(user, bong, WATER);
        level.playSound(null, water.x, water.y, water.z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, user.getSoundSource(),
                0.5f + progress * 0.4f, basePitch + progress * 0.6f + random.nextFloat() * 0.1f);
        level.sendParticles(ModParticles.BUBBLE, water.x, water.y, water.z, 3, 0.04, 0.03, 0.04, 0.0);
        Vec3 neck = water.lerp(held(user, bong, MOUTHPIECE), 0.3 + 0.6 * progress);
        level.sendParticles(dirty ? ModParticles.DIRTY_SMOKE : ModParticles.SMOKE, neck.x, neck.y, neck.z, 1, 0.02, 0.04, 0.02, 0.002);
        Vec3 bowl = held(user, bong, BOWL);
        level.sendParticles(ModParticles.SMOKE, bowl.x, bowl.y, bowl.z, 1, 0.02, 0.0, 0.02, 0.005);
    }

    /**
     * A point of the bong at the mouth, from the body: {toward the off hand, up from the neck, forward},
     * in model pixels. Taken from the bong_hit pose (docs/art/player_animations.py), so it follows the
     * body and not where the player looks.
     */
    private static Vec3 held(LivingEntity user, ItemStack bong, Vec3 offset) {
        InteractionHand hand = user.getMainHandItem() == bong ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? user.getMainArm() : user.getMainArm().getOpposite();
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        // Model pixels to blocks: the player renderer scales the model by 0.9375 (crouching lowers the box)
        double pixel = 0.9375 / 16.0 * user.getBbHeight() / 1.8;
        float yaw = user.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
        return user.position()
                .add(0.0, (NECK_HEIGHT + offset.y) * pixel, 0.0)
                .add(forward.scale(offset.z * pixel))
                .add(right.scale(-offset.x * side * pixel));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        switch (actionOf(user, stack)) {
            case PACK -> pack(level, user, stack);
            case HIT -> {
                if (level instanceof ServerLevel serverLevel && stack.has(ModDataComponents.BONG_LOAD)) {
                    hit(serverLevel, user, stack);
                }
                if (user instanceof Player player) {
                    player.getCooldowns().addCooldown(stack, HIT_COOLDOWN);
                }
            }
            default -> {
            }
        }
        return stack;
    }

    private static void pack(Level level, LivingEntity user, ItemStack bong) {
        ItemStack flower = user.getItemInHand(otherHand(user, bong));
        if (!flower.is(ModItems.DRIED_HEMP_FLOWER) || bong.has(ModDataComponents.BONG_LOAD)) {
            return;
        }
        if (!level.isClientSide()) {
            bong.set(ModDataComponents.BONG_LOAD, BongLoad.fresh(flower));
            flower.consume(1, user);
        }
        user.playSound(SoundEvents.BUNDLE_INSERT, 1.0f, 1.2f);
    }

    private static void hit(ServerLevel level, LivingEntity user, ItemStack bong) {
        BongLoad load = bong.get(ModDataComponents.BONG_LOAD);
        if (load == null) {
            return;
        }
        long now = level.getGameTime();
        ItemStack flower = load.createFlower();
        for (int i = 0; i < BongBlockEntity.PUFFS_PER_HIT; i++) {
            HighEffects.applyPuff(user, flower);
        }
        boolean dirty = isDirty(bong);
        Smoking.puff(level, user, flower, dirty ? Smoking.Tool.DIRTY_BONG : Smoking.Tool.BONG,
                EXHALE_PARTICLES, COUGH_PARTICLES, dirty ? ModParticles.HUGE_DIRTY_SMOKE : ModParticles.HUGE_SMOKE);
        Vec3 mouth = Smoking.mouth(user);
        level.sendParticles(dirty ? ModParticles.HUGE_DIRTY_SMOKE : ModParticles.HUGE_SMOKE,
                mouth.x, mouth.y, mouth.z, 4, 0.1, 0.05, 0.1, 0.005);
        if (user instanceof ServerPlayer player) {
            shareHit(level, player, bong, now);
        }

        int residue = bong.getOrDefault(ModDataComponents.BONG_RESIDUE, 0) + 1;
        bong.set(ModDataComponents.BONG_RESIDUE, residue);
        if (residue >= BongBlockEntity.HITS_UNTIL_DIRTY && bong.get(ModDataComponents.BONG_WATER) == BongBlock.Water.CLEAN) {
            bong.set(ModDataComponents.BONG_WATER, BongBlock.Water.DIRTY);
        }
        if (load.hitsLeft() > 1) {
            bong.set(ModDataComponents.BONG_LOAD, new BongLoad(load.flower(), load.hitsLeft() - 1));
            bong.set(ModDataComponents.BONG_LIT_UNTIL, now + BongBlock.BURN_OUT_TICKS);
        } else {
            bong.remove(ModDataComponents.BONG_LOAD);
            bong.remove(ModDataComponents.BONG_LIT_UNTIL);
        }
    }

    /** Rewards both players when one takes a hit shortly after the other: the bong was passed. */
    private static void shareHit(ServerLevel level, ServerPlayer player, ItemStack bong, long now) {
        BongLastHit last = bong.get(ModDataComponents.BONG_LAST_HIT);
        if (last != null && !last.player().equals(player.getUUID()) && now - last.gameTime() <= SHARE_WINDOW_TICKS) {
            ModCriteria.DEED.trigger(player, DeedTrigger.Deed.SHARED_BONG);
            ServerPlayer first = level.getServer().getPlayerList().getPlayer(last.player());
            if (first != null) {
                ModCriteria.DEED.trigger(first, DeedTrigger.Deed.SHARED_BONG);
            }
        }
        bong.set(ModDataComponents.BONG_LAST_HIT, new BongLastHit(player.getUUID(), now));
    }

    private static boolean isDirty(ItemStack bong) {
        return bong.get(ModDataComponents.BONG_WATER) == BongBlock.Water.DIRTY;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        BongBlock.Water water = stack.getOrDefault(ModDataComponents.BONG_WATER, BongBlock.Water.EMPTY);
        builder.accept(Component.translatable(WATER_KEY, Component.translatable(water.translationKey()))
                .withStyle(water == BongBlock.Water.DIRTY ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        builder.accept(bowlLine(stack.get(ModDataComponents.BONG_LOAD)));
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    private static Component bowlLine(@Nullable BongLoad load) {
        if (load == null) {
            return Component.translatable(BOWL_KEY, Component.translatable(BOWL_EMPTY_KEY)).withStyle(ChatFormatting.GRAY);
        }
        ItemStack flower = load.createFlower();
        Component genetics = HempStrain.geneticsName(
                flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT), flower.get(ModDataComponents.HEMP_FATHER));
        Component quality = flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW).displayName();
        Component hits = Component.translatable(HITS_LEFT_KEY, load.hitsLeft(), BongBlockEntity.HITS_PER_FLOWER);
        return Component.translatable(BOWL_KEY, Component.empty().append(genetics).append(", ").append(quality).append(", ").append(hits))
                .withStyle(ChatFormatting.GRAY);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(ModDataComponents.BONG_LOAD);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        BongLoad load = stack.get(ModDataComponents.BONG_LOAD);
        return load == null ? 0 : Mth.ceil(13.0f * load.hitsLeft() / BongBlockEntity.HITS_PER_FLOWER);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
