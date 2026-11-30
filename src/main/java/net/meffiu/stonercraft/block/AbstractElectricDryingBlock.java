package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.AbstractElectricDryingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/**
 * A powered drying cabinet with a window. Hoppers fill it from the top and sides and empty it from
 * below. Runs on redstone or energy from other mods.
 */
public abstract class AbstractElectricDryingBlock extends AbstractDryingBlock {
    public static final int MAX_FILL = 4;

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    // Shelves with flowers on them, each one stands for a quarter of the slots
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, MAX_FILL);
    public static final BooleanProperty DONE = BooleanProperty.create("done");

    protected AbstractElectricDryingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(FILL, 0).setValue(DONE, false));
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AbstractElectricDryingBlockEntity dryer) {
            dryer.setRedstone(level.hasNeighborSignal(pos));
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, FILL, DONE);
    }
}
