package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hold use with a dried flower in the other hand to roll a joint; either hand may hold the paper. */
public class RollingPaperItem extends Item {
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.rolling_paper";
    public static final String NEEDS_DRYING_KEY = "message.stonercraft.flower_needs_drying";

    public static final int ROLL_TICKS = 30;
    private static final int RUSTLE_INTERVAL = 8;

    public RollingPaperItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack other = player.getItemInHand(opposite(hand));
        if (other.is(ModItems.DRIED_HEMP_FLOWER)) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        if (other.is(ModItems.HEMP_FLOWER)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable(NEEDS_DRYING_KEY));
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return ROLL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // The body animation comes from the client (client.animation)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        ItemStack flower = user.getItemInHand(opposite(user.getUsedItemHand()));
        if (!flower.is(ModItems.DRIED_HEMP_FLOWER)) {
            user.stopUsingItem();
            return;
        }
        if (ticksRemaining % RUSTLE_INTERVAL != 0) {
            return;
        }
        // Passing the player: the server skips them, their client plays it at once
        level.playSound(user instanceof Player player ? player : null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.BOOK_PAGE_TURN, user.getSoundSource(), 0.7f, 1.1f + level.getRandom().nextFloat() * 0.3f);
        spawnCrumbs(level, user, flower);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack paper, Level level, LivingEntity user) {
        InteractionHand flowerHand = opposite(user.getUsedItemHand());
        ItemStack flower = user.getItemInHand(flowerHand);
        if (!(user instanceof Player player) || !flower.is(ModItems.DRIED_HEMP_FLOWER)) {
            return paper;
        }
        ItemStack joint = new ItemStack(ModItems.JOINT);
        joint.set(ModDataComponents.HEMP_STRAIN, flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT));
        joint.set(ModDataComponents.HEMP_QUALITY, flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW));
        joint.set(ModDataComponents.HEMP_FATHER, flower.get(ModDataComponents.HEMP_FATHER));
        if (flower.has(ModDataComponents.HEMP_CURED)) {
            joint.set(ModDataComponents.HEMP_CURED, HempCured.INSTANCE);
        }
        flower.consume(1, player);
        return ItemUtils.createFilledResult(paper, player, joint, false);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    private static void spawnCrumbs(Level level, LivingEntity user, ItemStack flower) {
        Vec3 hands = user.getEyePosition().add(user.getLookAngle().scale(0.5)).add(0.0, -0.35, 0.0);
        ItemParticleOption crumb = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(flower));
        for (int i = 0; i < 2; i++) {
            level.addParticle(crumb, hands.x, hands.y, hands.z,
                    (level.getRandom().nextFloat() - 0.5) * 0.05, 0.02, (level.getRandom().nextFloat() - 0.5) * 0.05);
        }
    }

    private static InteractionHand opposite(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }
}
