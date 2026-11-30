package net.meffiu.stonercraft.block;

import java.util.Map;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A wooden frame with a string between two posts. Right-click with a fresh flower hangs it,
 * right-click with anything else takes a dried one off; a fresh one comes off only when sneaking.
 * No GUI: the flowers are rendered on the string.
 */
public class DryingRackBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final String PROGRESS_KEY = "message.stonercraft.drying_progress";
    public static final String PAUSED_KEY = "message.stonercraft.drying_progress_paused";

    // Matches models/block/template_drying_rack.json in its north orientation (string along the X axis)
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
            Block.box(1.0, 0.0, 7.0, 3.0, 14.0, 9.0),
            Block.box(13.0, 0.0, 7.0, 15.0, 14.0, 9.0),
            Block.box(0.0, 0.0, 3.0, 4.0, 2.0, 13.0),
            Block.box(12.0, 0.0, 3.0, 16.0, 2.0, 13.0),
            Block.box(0.0, 14.0, 7.0, 16.0, 16.0, 9.0)
    ));

    public DryingRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!DryingRackBlockEntity.canDry(stack) || !(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!rack.hasFreeSlot()) {
            // A full rack swaps: holding fresh flowers still lets the player collect the dried ones
            return rack.hasDriedFlowers() ? InteractionResult.TRY_WITH_EMPTY_HAND : InteractionResult.PASS;
        }

        if (level instanceof ServerLevel && rack.hangFlower(player, stack)) {
            level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack) || rack.isEmpty()) {
            return InteractionResult.PASS;
        }

        // Taking a fresh flower loses its progress, so that needs sneaking
        if (!rack.hasDriedFlowers() && !player.isSecondaryUseActive()) {
            if (!level.isClientSide()) {
                String key = rack.isDryingPaused() ? PAUSED_KEY : PROGRESS_KEY;
                player.sendOverlayMessage(Component.translatable(key, rack.getBestDryingPercent()));
            }
            return InteractionResult.SUCCESS;
        }

        if (level instanceof ServerLevel) {
            ItemStack taken = rack.takeFlower(player);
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DryingRackBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.DRYING_RACK, DryingRackBlockEntity::serverTick)
                : null;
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
