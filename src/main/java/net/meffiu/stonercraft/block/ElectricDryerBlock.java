package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.ElectricDryerBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A steel cabinet that dries flowers faster than the rack, whatever the weather. */
public class ElectricDryerBlock extends AbstractElectricDryingBlock {
    public static final String PROGRESS_KEY = "message.stonercraft.dryer_progress";
    public static final String PAUSED_KEY = "message.stonercraft.dryer_progress_paused";

    public ElectricDryerBlock(Properties properties) {
        super(properties);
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectricDryerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.ELECTRIC_DRYER, ElectricDryerBlockEntity::serverTick)
                : null;
    }
}
