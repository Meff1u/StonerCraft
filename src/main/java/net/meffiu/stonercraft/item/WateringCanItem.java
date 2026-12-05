package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import org.jspecify.annotations.Nullable;

/**
 * Filled from any water source. Each use pours one charge: one water level into a grow pot, or full
 * moisture onto 3x3 farmland, or one level into a growbox tank. Clicking a plant waters what it stands on.
 */
public class WateringCanItem extends Item {
    public static final int CAPACITY = 16;
    public static final String WATER_KEY = "tooltip.stonercraft.watering_can_water";
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.watering_can";
    public static final String EMPTY_KEY = "message.stonercraft.watering_can_empty";

    private static final int BAR_COLOR = 0x4C8CF0;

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
        // Aiming into a water channel also hits the farmland around it; filling comes first
        if (player != null && water(context.getItemInHand()) < CAPACITY && aimedWater(level, player) != null) {
            return InteractionResult.PASS;
        }
        ItemStack can = context.getItemInHand();
        BlockState clicked = level.getBlockState(context.getClickedPos());
        if (clicked.getBlock() instanceof GrowboxBlock) {
            return waterGrowbox(level, GrowboxBlock.lowerPos(context.getClickedPos(), clicked), player, can);
        }
        BlockPos soilPos = soilPos(level, context.getClickedPos());
        BlockState soil = level.getBlockState(soilPos);
        boolean pot = soil.getBlock() instanceof GrowPotBlock;
        if (!pot && !(soil.getBlock() instanceof FarmlandBlock)) {
            // Anything else, so clicking the bottom of a pond still fills the can
            return InteractionResult.PASS;
        }
        if (pot ? soil.getValue(GrowPotBlock.WATER) == GrowPotBlock.MAX_WATER : !hasDryFarmland(level, soilPos)) {
            return InteractionResult.CONSUME;
        }
        if (water(can) == 0) {
            if (!level.isClientSide() && player != null) {
                player.sendOverlayMessage(Component.translatable(EMPTY_KEY));
            }
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel serverLevel) {
            if (pot) {
                serverLevel.setBlockAndUpdate(soilPos, soil.setValue(GrowPotBlock.WATER, soil.getValue(GrowPotBlock.WATER) + 1));
                GrowPotBlock.splash(serverLevel, soilPos);
            } else {
                waterFarmland(serverLevel, soilPos);
            }
            if (player == null || !player.hasInfiniteMaterials()) {
                can.set(ModDataComponents.WATERING_CAN_WATER, water(can) - 1);
            }
            serverLevel.playSound(null, soilPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3f, 1.4f);
            serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, soilPos);
        }
        return InteractionResult.SUCCESS;
    }

    // One charge is one level of the growbox tank
    private static InteractionResult waterGrowbox(Level level, BlockPos lowerPos, @Nullable Player player, ItemStack can) {
        GrowboxBlockEntity growbox = ModBlockEntities.GROWBOX.getBlockEntity(level, lowerPos);
        if (growbox == null) {
            return InteractionResult.PASS;
        }
        if (water(can) == 0) {
            if (!level.isClientSide() && player != null) {
                player.sendOverlayMessage(Component.translatable(EMPTY_KEY));
            }
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel serverLevel && growbox.addWater(1)) {
            if (player == null || !player.hasInfiniteMaterials()) {
                can.set(ModDataComponents.WATERING_CAN_WATER, water(can) - 1);
            }
            // On the soil tray, 3 px above the bottom (models/block/template_growbox_lower.json)
            serverLevel.sendParticles(ParticleTypes.SPLASH, lowerPos.getX() + 0.5, lowerPos.getY() + 3.0 / 16.0 + 0.05,
                    lowerPos.getZ() + 0.5, 12, 0.25, 0.0, 0.25, 0.0);
            serverLevel.playSound(null, lowerPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3f, 1.4f);
            serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, lowerPos);
        }
        return InteractionResult.SUCCESS;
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
