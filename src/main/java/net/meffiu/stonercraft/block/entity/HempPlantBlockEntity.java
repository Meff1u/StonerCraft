package net.meffiu.stonercraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Growth progress of the current stage and care statistics of a hemp plant.
 * The care stats are counted over the whole life of the plant and will drive harvest quality.
 */
public class HempPlantBlockEntity extends BlockEntity {
    private int progress;
    private int totalTicks;
    private int litTicks;
    private int hydratedTicks;

    public HempPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEMP_PLANT, pos, state);
    }

    /** Records one random tick and returns the progress of the current stage. */
    public int recordTick(int growthPoints, boolean lit, boolean hydrated) {
        totalTicks++;
        if (lit) {
            litTicks++;
        }
        if (hydrated) {
            hydratedTicks++;
        }
        progress += growthPoints;
        setChanged();
        return progress;
    }

    public void resetProgress() {
        progress = 0;
        setChanged();
    }

    public int getTotalTicks() {
        return totalTicks;
    }

    public int getLitTicks() {
        return litTicks;
    }

    public int getHydratedTicks() {
        return hydratedTicks;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("total_ticks", totalTicks);
        output.putInt("lit_ticks", litTicks);
        output.putInt("hydrated_ticks", hydratedTicks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        totalTicks = input.getIntOr("total_ticks", 0);
        litTicks = input.getIntOr("lit_ticks", 0);
        hydratedTicks = input.getIntOr("hydrated_ticks", 0);
    }
}
