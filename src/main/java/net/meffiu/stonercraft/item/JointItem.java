package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.effect.Smoking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.meffiu.stonercraft.network.ModNetworking;
import net.meffiu.stonercraft.network.PlayerAnimationPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * An unlit joint: lit by an igniter in the other hand or by clicking fire, a lit campfire or lava.
 * A lighter takes a held use (lid, wheel, flame to the tip); the other igniters light it at once.
 */
public class JointItem extends Item {
    public static final TagKey<Item> IGNITERS = TagKey.create(Registries.ITEM, StonerCraft.id("joint_igniters"));
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.joint";
    public static final String PUFFS_LEFT_KEY = "tooltip.stonercraft.joint_puffs_left";
    public static final int MAX_PUFFS = 4;
    // Lighting with a lighter, in ticks of the held use; the item model and the light_lighter animation follow them
    public static final int LIGHTER_TICKS = 24;
    public static final int LIGHTER_OPEN_TICK = 5;
    public static final int LIGHTER_STRIKE_TICK = 9;

    private static final int BAR_COLOR = 0xE8A048;

    public JointItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionHand otherHand = opposite(hand);
        ItemStack igniter = player.getItemInHand(otherHand);
        if (!igniter.is(IGNITERS) || player.isUnderWater()) {
            return InteractionResult.PASS;
        }
        if (Igniters.isLighter(igniter)) {
            // The lighter takes a moment: lid, wheel, flame to the tip (finishUsingItem lights it)
            if (!LighterItem.hasFuel(igniter)) {
                return LighterItem.sparkEmpty(level, player);
            }
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        Igniters.wear(igniter, player, otherHand);
        ItemStack joint = player.getItemInHand(hand);
        return InteractionResult.SUCCESS.heldItemTransformedTo(light(level, player, hand, joint,
                Igniters.sound(igniter), PlayerAnimationPayload.Animation.LIGHT_IGNITER));
    }

    /** Only lighting with a lighter is a held use. */
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return Igniters.isLighter(user.getItemInHand(otherHand(user, stack))) ? LIGHTER_TICKS : 0;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // The body animation comes from the client (client.animation)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            return;
        }
        if (!Igniters.canIgnite(user.getItemInHand(otherHand(user, stack))) || user.isUnderWater()) {
            user.stopUsingItem();
            return;
        }
        int held = LIGHTER_TICKS - ticksRemaining;
        if (held == LIGHTER_OPEN_TICK) {
            LighterItem.playOpen(level, user);
        } else if (held == LIGHTER_STRIKE_TICK) {
            LighterItem.playStrike(level, user);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        InteractionHand lighterHand = otherHand(user, stack);
        ItemStack lighter = user.getItemInHand(lighterHand);
        // Checked again: the other hand may have changed while use was held
        if (!(user instanceof Player player) || !Igniters.isLighter(lighter) || !LighterItem.hasFuel(lighter)) {
            return stack;
        }
        InteractionHand hand = opposite(lighterHand);
        if (level instanceof ServerLevel serverLevel) {
            Igniters.wear(lighter, player, lighterHand);
            LighterItem.playClose(level, player);
            Vec3 tip = Smoking.tipAtMouth(player, hand);
            serverLevel.sendParticles(ParticleTypes.SMALL_FLAME, tip.x, tip.y, tip.z, 3, 0.02, 0.02, 0.02, 0.005);
            if (player instanceof ServerPlayer serverPlayer) {
                ModCriteria.DEED.trigger(serverPlayer, DeedTrigger.Deed.LIT_WITH_LIGHTER);
            }
        }
        return light(level, player, hand, stack, null, null);
    }

    // Let go before the flame reached the tip: the lid snaps shut, nothing is used
    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingTime) {
        if (!level.isClientSide() && LIGHTER_TICKS - remainingTime >= LIGHTER_OPEN_TICK) {
            LighterItem.playClose(level, user);
        }
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || player.isUnderWater()
                || !(isFireSource(level, pos) || isFireSource(level, pos.relative(context.getClickedFace())))) {
            return InteractionResult.PASS;
        }
        player.setItemInHand(context.getHand(), light(level, player, context.getHand(), context.getItemInHand(),
                SoundEvents.FIRECHARGE_USE, PlayerAnimationPayload.Animation.LIGHT_FIRE));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        if (puffs(stack) > 0) {
            builder.accept(puffsLeftLine(stack));
        }
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return puffs(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    /** Splits one joint off the stack and returns what the hand holds afterwards. */
    private static ItemStack light(Level level, Player player, InteractionHand hand, ItemStack joint,
            @Nullable SoundEvent sound, PlayerAnimationPayload.@Nullable Animation animation) {
        ItemStack lit = joint.transmuteCopy(ModItems.LIT_JOINT, 1);
        lit.set(ModDataComponents.LAST_PUFF, level.getGameTime());
        if (sound != null) {
            // Passing the player: the server skips them, their client plays it at once
            level.playSound(player, player.getX(), player.getY(), player.getZ(),
                    sound, player.getSoundSource(), 0.8f, 0.9f + level.getRandom().nextFloat() * 0.3f);
        }
        if (animation != null && !level.isClientSide()) {
            ModNetworking.sendAnimation(player, animation, hand);
        }
        return ItemUtils.createFilledResult(joint, player, lit, false);
    }

    private static boolean isFireSource(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.FIRE) || level.getFluidState(pos).is(FluidTags.LAVA)) {
            return true;
        }
        boolean lightable = state.is(BlockTags.CAMPFIRES) || state.is(BlockTags.CANDLES) || state.is(BlockTags.CANDLE_CAKES);
        return lightable && state.getValueOrElse(BlockStateProperties.LIT, false);
    }

    static int puffs(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.JOINT_PUFFS, 0);
    }

    static int barWidth(ItemStack stack) {
        return Mth.clamp(Math.round(13.0f * (MAX_PUFFS - puffs(stack)) / MAX_PUFFS), 0, 13);
    }

    static Component puffsLeftLine(ItemStack stack) {
        return Component.translatable(PUFFS_LEFT_KEY, MAX_PUFFS - puffs(stack), MAX_PUFFS).withStyle(ChatFormatting.GRAY);
    }

    static int barColor() {
        return BAR_COLOR;
    }

    /** The hand that is not holding this stack. */
    static InteractionHand otherHand(LivingEntity user, ItemStack stack) {
        return user.getMainHandItem() == stack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    static InteractionHand opposite(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }
}
