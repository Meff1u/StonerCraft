package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.ElectricDryerBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/**
 * A cabinet with a window that dries flowers faster than the rack, whatever the weather. Hoppers
 * fill it from the top and sides and empty it from below. Runs on redstone or energy from other mods.
 */
public class ElectricDryerBlock extends AbstractDryingBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    // Trays with flowers on them, each tray stands for two slots
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 4);
    public static final BooleanProperty DONE = BooleanProperty.create("done");

    public static final String PROGRESS_KEY = "message.stonercraft.dryer_progress";
    public static final String PAUSED_KEY = "message.stonercraft.dryer_progress_paused";

    public ElectricDryerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(FILL, 0).setValue(DONE, false));
    }

    @Override
    protected String progressKey() {
        return PROGRESS_KEY;
    }

    @Override
    protected String pausedKey() {
        return PAUSED_KEY;
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ElectricDryerBlockEntity dryer) {
            dryer.setRedstone(level.hasNeighborSignal(pos));
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectricDryerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.ELECTRIC_DRYER, ElectricDryerBlockEntity::serverTick)
                : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, FILL, DONE);
    }
}
