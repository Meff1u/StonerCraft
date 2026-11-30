package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.item.FertilizerItem;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * A glass box two blocks tall that grows one hemp plant on its own: a built-in lamp, a water tank
 * and a seed slot. It runs on redstone or energy from other mods, and hoppers can feed it seeds
 * and take the harvest from below. The lower half holds the block entity; the upper one only the lamp.
 */
public class GrowboxBlock extends BaseEntityBlock implements PollenSource {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int LIGHT = 12;

    public static final String PROGRESS_KEY = "message.stonercraft.growbox_progress";
    public static final String EMPTY_KEY = "message.stonercraft.growbox_empty";

    public GrowboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(LIT, false));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        GrowboxBlockEntity growbox = getBlockEntity(level, lowerPos(pos, state));
        if (growbox == null || stack.isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(ModItems.HEMP_SEEDS)) {
            if (!growbox.canTakeSeeds(stack)) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel) {
                growbox.addSeeds(player, stack);
                level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        // Fertilizer the plant cannot take now is stocked for later; usable fertilizer goes on through the item
        if (stack.getItem() instanceof FertilizerItem fertilizer && growbox.canStockFertilizer(fertilizer.fertilizer())) {
            if (level instanceof ServerLevel) {
                growbox.stockFertilizer(player, fertilizer.fertilizer(), stack);
                level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.WATER_BUCKET)) {
            // A full tank still takes the click, so the bucket does not spill its water next to it
            if (level instanceof ServerLevel serverLevel && growbox.addWater(GrowboxBlockEntity.BUCKET_LEVELS)) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                serverLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                serverLevel.gameEvent(player, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        // Fertilizers, pollen, the brush and the watering can do their own work through the item
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        GrowboxBlockEntity growbox = getBlockEntity(level, lowerPos(pos, state));
        if (growbox == null) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel) {
            ItemStack taken = growbox.takeOutput();
            if (!taken.isEmpty()) {
                if (!player.getInventory().add(taken)) {
                    player.drop(taken, false, Prediction.SERVER_ONLY);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 1.0f);
            } else if (growbox.hasPlant()) {
                player.sendOverlayMessage(Component.translatable(PROGRESS_KEY, growbox.growthPercent()));
            } else {
                player.sendOverlayMessage(Component.translatable(EMPTY_KEY));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        BlockPos lower = lowerPos(pos, state);
        GrowboxBlockEntity growbox = getBlockEntity(level, lower);
        if (!level.isClientSide() && growbox != null) {
            growbox.setRedstone(hasSignal(level, lower));
        }
    }

    /** A signal into either half powers the box. */
    public static boolean hasSignal(Level level, BlockPos lowerPos) {
        return level.hasNeighborSignal(lowerPos) || level.hasNeighborSignal(lowerPos.above());
    }

    // Same rule as DoublePlantBlock: a half without its partner turns into air. Only the lower half
    // has loot and contents, so the box drops once however it is broken.
    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        boolean lower = state.getValue(HALF) == DoubleBlockHalf.LOWER;
        Direction towardsPartner = lower ? Direction.UP : Direction.DOWN;
        if (directionToNeighbour == towardsPartner
                && !(neighbourState.is(this) && neighbourState.getValue(HALF) != state.getValue(HALF))) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxY() || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack itemStack) {
        level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
    }

    // In creative the lower half must vanish without dropping the box (as in DoublePlantBlock)
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos lower = pos.below();
            BlockState lowerState = level.getBlockState(lower);
            if (lowerState.is(this) && lowerState.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(lower, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, lower, Block.getId(lowerState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @Nullable String pollenRefusalKey(BlockGetter level, BlockPos pos, BlockState state) {
        GrowboxBlockEntity growbox = getBlockEntity(level, lowerPos(pos, state));
        if (growbox == null || !growbox.hasPlant() || !growbox.stage().isBlooming()) {
            return HempPollen.NOT_FLOWERING_KEY;
        }
        return growbox.plantData().getPollenTaken() >= HempPollen.POLLEN_PER_PLANT ? HempPollen.PLANT_EXHAUSTED_KEY : null;
    }

    // Pollen carries only the mother, so a hybrid's pollen is its mother strain
    @Override
    public HempStrain takePollen(ServerLevel level, BlockPos pos, BlockState state) {
        GrowboxBlockEntity growbox = getBlockEntity(level, lowerPos(pos, state));
        if (growbox == null || !growbox.hasPlant()) {
            return HempStrain.DEFAULT;
        }
        growbox.plantData().takePollen();
        return growbox.mother();
    }

    /** Position of the lower half of the box this half belongs to. */
    public static BlockPos lowerPos(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    private static @Nullable GrowboxBlockEntity getBlockEntity(BlockGetter level, BlockPos pos) {
        return ModBlockEntities.GROWBOX.getBlockEntity(level, pos);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new GrowboxBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.GROWBOX, GrowboxBlockEntity::serverTick)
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
        builder.add(FACING, HALF, LIT);
    }
}
