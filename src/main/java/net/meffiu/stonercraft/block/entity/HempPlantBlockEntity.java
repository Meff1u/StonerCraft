package net.meffiu.stonercraft.block.entity;

import java.util.EnumSet;
import java.util.Set;

import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Growth progress of the current stage, care statistics and fertilizers of a hemp plant.
 * The care stats are counted over the whole life of the plant and decide the harvest quality.
 */
public class HempPlantBlockEntity extends BlockEntity {
    private int progress;
    private int totalTicks;
    private int goodLightTicks;
    private int hydratedTicks;
    private boolean fedGrowth;
    private boolean fedBloom;

    public HempPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEMP_PLANT, pos, state);
    }

    /** Records one random tick and returns the progress of the current stage. */
    public int recordTick(int growthPoints, boolean goodLight, boolean hydrated) {
        totalTicks++;
        if (goodLight) {
            goodLightTicks++;
        }
        if (hydrated) {
            hydratedTicks++;
        }
        progress += growthPoints;
        setChanged();
        return progress;
    }

    /** Growth points collected in the current stage. */
    public int getProgress() {
        return progress;
    }

    /** Random ticks recorded so far, and how many of them had good light and water. */
    public int getTotalTicks() {
        return totalTicks;
    }

    public int getGoodLightTicks() {
        return goodLightTicks;
    }

    public int getHydratedTicks() {
        return hydratedTicks;
    }

    /** The quality the flowers would have if the plant were harvested with its care so far. */
    public HempQuality expectedQuality() {
        return HempQuality.fromCare(totalTicks, goodLightTicks, hydratedTicks);
    }

    public void resetProgress() {
        progress = 0;
        setChanged();
    }

    public boolean isFed(Fertilizer fertilizer) {
        return switch (fertilizer) {
            case GROWTH -> fedGrowth;
            case BLOOM -> fedBloom;
        };
    }

    public void feed(Fertilizer fertilizer) {
        switch (fertilizer) {
            case GROWTH -> fedGrowth = true;
            case BLOOM -> fedBloom = true;
        }
        setChanged();
    }

    public Set<Fertilizer> fedFertilizers() {
        Set<Fertilizer> fed = EnumSet.noneOf(Fertilizer.class);
        for (Fertilizer fertilizer : Fertilizer.values()) {
            if (isFed(fertilizer)) {
                fed.add(fertilizer);
            }
        }
        return fed;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("total_ticks", totalTicks);
        output.putInt("lit_ticks", goodLightTicks);
        output.putInt("hydrated_ticks", hydratedTicks);
        output.putBoolean("fed_growth", fedGrowth);
        output.putBoolean("fed_bloom", fedBloom);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        totalTicks = input.getIntOr("total_ticks", 0);
        goodLightTicks = input.getIntOr("lit_ticks", 0);
        hydratedTicks = input.getIntOr("hydrated_ticks", 0);
        fedGrowth = input.getBooleanOr("fed_growth", false);
        fedBloom = input.getBooleanOr("fed_bloom", false);
    }
}
