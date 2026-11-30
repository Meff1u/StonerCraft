package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.AbstractDryingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Shared handling of the blocks that dry flowers: right-click with a fresh flower puts it in,
 * right-click with anything else takes a dried one out; a fresh one comes out only when sneaking.
 */
public abstract class AbstractDryingBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected AbstractDryingBlock(Properties properties) {
        super(properties);
    }

    /** Overlay message with the drying percent, shown instead of taking a fresh flower. */
    protected abstract String progressKey();

    /** Like {@link #progressKey()}, while the drying is paused. */
    protected abstract String pausedKey();

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!AbstractDryingBlockEntity.canDry(stack) || !(level.getBlockEntity(pos) instanceof AbstractDryingBlockEntity dryer)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!dryer.hasFreeSlot()) {
            // A full one swaps: holding fresh flowers still lets the player collect the dried ones
            return dryer.hasDriedFlowers() ? InteractionResult.TRY_WITH_EMPTY_HAND : InteractionResult.PASS;
        }

        if (level instanceof ServerLevel && dryer.addFlower(player, stack)) {
            level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof AbstractDryingBlockEntity dryer) || dryer.isEmpty()) {
            return InteractionResult.PASS;
        }

        // Taking a fresh flower loses its progress, so that needs sneaking
        if (!dryer.hasDriedFlowers() && !player.isSecondaryUseActive()) {
            if (!level.isClientSide()) {
                String key = dryer.isDryingPaused() ? pausedKey() : progressKey();
                player.sendOverlayMessage(Component.translatable(key, dryer.getBestDryingPercent()));
            }
            return InteractionResult.SUCCESS;
        }

        if (level instanceof ServerLevel) {
            ItemStack taken = dryer.takeFlower(player);
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false, Prediction.SERVER_ONLY);
            }
            level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
