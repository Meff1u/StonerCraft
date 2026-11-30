package net.meffiu.stonercraft.block;

import java.util.Map;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** A wooden frame with a string between two posts. No GUI: the flowers are rendered on the string. */
public class DryingRackBlock extends AbstractDryingBlock {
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
    protected String progressKey() {
        return PROGRESS_KEY;
    }

    @Override
    protected String pausedKey() {
        return PAUSED_KEY;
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
}
