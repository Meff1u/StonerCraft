package net.meffiu.stonercraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** A flat panel under the ceiling. Unlike the lamps it also speeds plants up, even in sunlight. */
public class LedGrowPanelBlock extends Block implements ElectricLight {
    public static final int RADIUS = 2;
    public static final int WIDTH = RADIUS * 2 + 1;
    // Measured down to the lower half of a plant, like the lamps
    public static final int HEIGHT = 4;
    public static final long ENERGY_PER_TICK = 4;

    // Matches models/block/template_led_grow_panel.json
    private static final VoxelShape SHAPE = Block.column(16.0, 14.0, 16.0);

    public LedGrowPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    /** Whether a working panel reaches the plant whose lower half is at the given position. */
    public static boolean shinesOn(LevelReader level, BlockPos plantPos) {
        int blockLight = level.getBrightness(LightLayer.BLOCK, plantPos);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= HEIGHT; dy++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    pos.setWithOffset(plantPos, dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    // Less light than the distance allows means something solid is in the way
                    if (state.getBlock() instanceof LedGrowPanelBlock && state.getValue(LIT)
                            && blockLight >= LIGHT - (Math.abs(dx) + dy + Math.abs(dz))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public long energyPerTick() {
        return ENERGY_PER_TICK;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIT, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN)
                || ElectricLight.isHeldByEnergy(level, pos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (directionToNeighbour == Direction.UP && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        ElectricLight.updateRedstone(level, pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
