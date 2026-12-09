package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Filled from any water source. Held use pours: one charge every {@link #POUR_TICKS} onto what the player looks at,
 * one water level into a grow pot, full moisture onto 3x3 farmland, or one level into a growbox tank. Clicking a
 * plant waters what it stands on. The player can sweep across several targets while pouring; only the ones that
 * need water use it up.
 */
public class WateringCanItem extends Item {
    public static final int CAPACITY = 16;
    public static final int POUR_TICKS = 10;
    /** Pouring lasts as long as the use key is held. */
    public static final int USE_TICKS = 72000;
    public static final String WATER_KEY = "tooltip.stonercraft.watering_can_water";
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.watering_can";
    public static final String EMPTY_KEY = "message.stonercraft.watering_can_empty";

    private static final int BAR_COLOR = 0x4C8CF0;
    private static final int DROPS_PER_TICK = 3;
    private static final int TRICKLE_INTERVAL = 3;
    // The rose in the pouring pose, from the feet of a standing player, in blocks (docs/art/watering_can_pose.py)
    private static final double SPOUT_UP = 0.67;
    private static final double SPOUT_FORWARD = 0.61;
    private static final double SPOUT_SIDE = 0.26;
    private static final double STANDING_HEIGHT = 1.8;
    // Must match WaterDropParticle: 0.04 per tick times its gravity, no drag
    private static final double DROP_GRAVITY = 0.036;

    public WateringCanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack can = player.getItemInHand(hand);
        BlockPos pos = aimedWater(level, player);
        if (water(can) == CAPACITY || pos == null || !level.mayInteract(player, pos)) {
            return InteractionResult.PASS;
        }
        // The source stays, like with a glass bottle
        can.set(ModDataComponents.WATERING_CAN_WATER, CAPACITY);
        level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0f, 0.8f);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack can = context.getItemInHand();
        // Aiming into a water channel also hits the farmland around it; filling comes first
        if (player != null && water(can) < CAPACITY && aimedWater(level, player) != null) {
            return InteractionResult.PASS;
        }
        return switch (target(level, context.getClickedPos(), can)) {
            // Anything else, so clicking the bottom of a pond still fills the can
            case NONE -> InteractionResult.PASS;
            case NOT_NEEDED -> InteractionResult.CONSUME;
            case EMPTY -> {
                if (!level.isClientSide() && player != null) {
                    player.sendOverlayMessage(Component.translatable(EMPTY_KEY));
                }
                yield InteractionResult.CONSUME;
            }
            case NEEDS_WATER -> {
                if (player != null) {
                    player.startUsingItem(context.getHand());
                } else if (level instanceof ServerLevel serverLevel) {
                    // Used by a machine: no pouring animation, one charge at once
                    pour(serverLevel, context.getClickedPos(), null, can);
                }
                yield InteractionResult.CONSUME;
            }
        };
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return USE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // The body animation comes from the client (client.animation)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack can, int ticksRemaining) {
        if (!(user instanceof Player player)) {
            user.releaseUsingItem();
            return;
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        Target target = hit.getType() == HitResult.Type.BLOCK ? target(level, hit.getBlockPos(), can) : Target.NONE;
        if (target == Target.NONE || target == Target.EMPTY || !level.mayInteract(player, hit.getBlockPos())) {
            if (target == Target.EMPTY && !level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable(EMPTY_KEY));
            }
            user.releaseUsingItem();
            return;
        }
        int poured = getUseDuration(can, user) - ticksRemaining + 1;
        if (poured % TRICKLE_INTERVAL == 0) {
            // Passing the player: the server skips them, their client plays it at once
            level.playSound(player, hit.getBlockPos(), SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.PLAYERS,
                    0.5f, 0.9f + level.getRandom().nextFloat() * 0.4f);
        }
        if (level.isClientSide()) {
            spawnStream(level, user, hit.getLocation());
        } else if (poured % POUR_TICKS == 0 && target == Target.NEEDS_WATER) {
            pour((ServerLevel) level, hit.getBlockPos(), player, can);
        }
    }

    /** What pouring onto the clicked block would do, without doing it. */
    private static Target target(Level level, BlockPos clicked, ItemStack can) {
        BlockState state = level.getBlockState(clicked);
        boolean needsWater;
        if (state.getBlock() instanceof GrowboxBlock) {
            GrowboxBlockEntity growbox = ModBlockEntities.GROWBOX.getBlockEntity(level, GrowboxBlock.lowerPos(clicked, state));
            if (growbox == null) {
                return Target.NONE;
            }
            // The client doesn't know the tank level, so both sides pour; a full tank just takes no charge
            needsWater = true;
        } else {
            BlockPos soilPos = soilPos(level, clicked);
            BlockState soil = level.getBlockState(soilPos);
            if (soil.getBlock() instanceof GrowPotBlock) {
                needsWater = soil.getValue(GrowPotBlock.WATER) < GrowPotBlock.MAX_WATER;
            } else if (soil.getBlock() instanceof FarmlandBlock) {
                needsWater = hasDryFarmland(level, soilPos);
            } else {
                return Target.NONE;
            }
        }
        if (water(can) == 0) {
            return Target.EMPTY;
        }
        return needsWater ? Target.NEEDS_WATER : Target.NOT_NEEDED;
    }

    /** Pours one charge onto the clicked block; call only when {@link #target} says it needs water. */
    private static void pour(ServerLevel level, BlockPos clicked, @Nullable Player player, ItemStack can) {
        BlockState state = level.getBlockState(clicked);
        BlockPos changed;
        if (state.getBlock() instanceof GrowboxBlock) {
            changed = GrowboxBlock.lowerPos(clicked, state);
            GrowboxBlockEntity growbox = ModBlockEntities.GROWBOX.getBlockEntity(level, changed);
            if (growbox == null || !growbox.addWater(1)) {
                return;
            }
            // On the soil tray, 3 px above the bottom (models/block/template_growbox_lower.json)
            level.sendParticles(ParticleTypes.SPLASH, changed.getX() + 0.5, changed.getY() + 3.0 / 16.0 + 0.05,
                    changed.getZ() + 0.5, 12, 0.25, 0.0, 0.25, 0.0);
        } else {
            changed = soilPos(level, clicked);
            BlockState soil = level.getBlockState(changed);
            if (soil.getBlock() instanceof GrowPotBlock) {
                level.setBlockAndUpdate(changed, soil.setValue(GrowPotBlock.WATER, soil.getValue(GrowPotBlock.WATER) + 1));
                GrowPotBlock.splash(level, changed);
            } else {
                waterFarmland(level, changed);
            }
        }
        if (player == null || !player.hasInfiniteMaterials()) {
            can.set(ModDataComponents.WATERING_CAN_WATER, water(can) - 1);
        }
        level.playSound(null, changed, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3f, 1.4f);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, changed);
    }

    // Drops thrown from the rose so that they land where the player looks; on every client, for every player
    private static void spawnStream(Level level, LivingEntity user, Vec3 target) {
        Vec3 rose = spoutTip(user, user.getUsedItemHand());
        RandomSource random = level.getRandom();
        for (int i = 0; i < DROPS_PER_TICK; i++) {
            Vec3 land = target.add((random.nextDouble() - 0.5) * 0.3, 0.0, (random.nextDouble() - 0.5) * 0.3);
            Vec3 delta = land.subtract(rose);
            int ticks = Math.clamp((int) Math.round(delta.horizontalDistance() * 3.5), 4, 14);
            // n ticks of falling cover n * v - g * n(n+1)/2
            level.addParticle(ModParticles.WATER_DROP, rose.x, rose.y, rose.z, delta.x / ticks,
                    (delta.y + DROP_GRAVITY * ticks * (ticks + 1) / 2.0) / ticks, delta.z / ticks);
        }
    }

    /** The rose of a can held in that hand in the pouring pose. */
    private static Vec3 spoutTip(LivingEntity user, InteractionHand hand) {
        float yaw = user.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? user.getMainArm() : user.getMainArm().getOpposite();
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        // Scaled with the body, so a sneaking player pours from lower down
        return user.position().add(forward.scale(SPOUT_FORWARD)).add(right.scale(SPOUT_SIDE * side))
                .add(0.0, SPOUT_UP * user.getBbHeight() / STANDING_HEIGHT, 0.0);
    }

    private enum Target {
        /** Nothing the can waters. */
        NONE,
        /** Something the can waters, already full. */
        NOT_NEEDED,
        /** Something that needs water, but the can is empty. */
        EMPTY,
        NEEDS_WATER
    }

    /** The water source the player looks at, or null. */
    private static @Nullable BlockPos aimedWater(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        BlockPos pos = hit.getBlockPos();
        return hit.getType() == HitResult.Type.BLOCK && level.getFluidState(pos).is(FluidTags.WATER) ? pos : null;
    }

    // A plant is watered through what it stands on, also from its upper half
    private static BlockPos soilPos(Level level, BlockPos clicked) {
        BlockState state = level.getBlockState(clicked);
        if (state.getBlock() instanceof HempPlantBlock) {
            return HempPlantBlock.lowerPos(clicked, state).below();
        }
        return state.getBlock() instanceof VegetationBlock ? clicked.below() : clicked;
    }

    private static Iterable<BlockPos> farmlandArea(BlockPos center) {
        return BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1));
    }

    private static boolean isDryFarmland(BlockState state) {
        return state.getBlock() instanceof FarmlandBlock && state.getValue(FarmlandBlock.MOISTURE) < FarmlandBlock.MAX_MOISTURE;
    }

    private static boolean hasDryFarmland(Level level, BlockPos center) {
        for (BlockPos pos : farmlandArea(center)) {
            if (isDryFarmland(level.getBlockState(pos))) {
                return true;
            }
        }
        return false;
    }

    private static void waterFarmland(ServerLevel level, BlockPos center) {
        for (BlockPos pos : farmlandArea(center)) {
            BlockState state = level.getBlockState(pos);
            if (isDryFarmland(state)) {
                level.setBlockAndUpdate(pos, state.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE));
                GrowPotBlock.splash(level, pos);
            }
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(WATER_KEY, water(stack), CAPACITY).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return water(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * water(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    private static int water(ItemStack can) {
        return can.getOrDefault(ModDataComponents.WATERING_CAN_WATER, 0);
    }
}
