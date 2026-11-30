package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A humidor that dries and cures in one go, or cures flowers that are already dried. */
public class ClimateCabinetBlock extends AbstractElectricDryingBlock {
    public static final String PROGRESS_KEY = "message.stonercraft.cabinet_progress";
    public static final String PAUSED_KEY = "message.stonercraft.cabinet_progress_paused";

    public ClimateCabinetBlock(Properties properties) {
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
        return new ClimateCabinetBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.CLIMATE_CABINET, ClimateCabinetBlockEntity::serverTick)
                : null;
    }
}
