package net.meffiu.stonercraft.block.entity;

import java.util.EnumSet;
import java.util.Set;

import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Growth progress of the current stage, care statistics, fertilizers and genetics of a hemp plant.
 * The care stats are counted over the whole life of the plant and decide the harvest quality.
 * The mother strain is the block state; the father (from the seed) and the pollen live here.
 */
public class HempPlantBlockEntity extends BlockEntity {
    private int progress;
    private int totalTicks;
    private int goodLightTicks;
    private int hydratedTicks;
    private boolean fedGrowth;
    private boolean fedBloom;
    private @Nullable HempStrain father;
    private @Nullable HempStrain pollen;
    private int pollenTaken;
    private int potTicks;
    private boolean potted;

    public HempPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEMP_PLANT, pos, state);
    }

    /** Records one random tick and returns the progress of the current stage. */
    public int recordTick(int growthPoints, boolean goodLight, boolean hydrated, boolean inPot) {
        potted = inPot;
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

    /** Counts a growing tick in a grow pot; true when the plant used up a water level. */
    public boolean drinkFromPot(int ticksPerLevel) {
        boolean emptied = ++potTicks >= ticksPerLevel;
        if (emptied) {
            potTicks = 0;
        }
        setChanged();
        return emptied;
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
        return HempQuality.fromCare(totalTicks, goodLightTicks, hydratedTicks, isPotted());
    }

    // The remembered flag covers a harvest caused by breaking the pot: by then the soil is already gone.
    // The live check covers ripe plants saved before the flag existed, as they no longer tick.
    private boolean isPotted() {
        return potted || level != null && level.getBlockState(worldPosition.below()).getBlock() instanceof GrowPotBlock;
    }

    /** Starts a new stage with the points carried over from the last one. */
    public void resetProgress(int carried) {
        progress = carried;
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

    /** The father strain the plant grew from, or null for a pure strain. */
    public @Nullable HempStrain getFather() {
        return father;
    }

    /** The strain of the pollen the plant was pollinated with, or null when it was not. */
    public @Nullable HempStrain getPollen() {
        return pollen;
    }

    /** Pollinates the plant; new pollen replaces the old. */
    public void pollinate(HempStrain strain) {
        pollen = strain;
        setChanged();
    }

    /** Pollen already brushed off this plant. */
    public int getPollenTaken() {
        return pollenTaken;
    }

    public void takePollen() {
        pollenTaken++;
        setChanged();
    }

    // Planting seeds hands their components to the block entity
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        // The mother is the block state; reading it here only keeps it out of the leftover components
        HempStrain mother = components.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        father = HempStrain.fatherOf(mother, components.get(ModDataComponents.HEMP_FATHER));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (father != null) {
            components.set(ModDataComponents.HEMP_FATHER, father);
        }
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
        output.storeNullable("father", HempStrain.CODEC, father);
        output.storeNullable("pollen", HempStrain.CODEC, pollen);
        output.putInt("pollen_taken", pollenTaken);
        output.putInt("pot_ticks", potTicks);
        output.putBoolean("potted", potted);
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
        father = input.read("father", HempStrain.CODEC).orElse(null);
        pollen = input.read("pollen", HempStrain.CODEC).orElse(null);
        pollenTaken = input.getIntOr("pollen_taken", 0);
        potTicks = input.getIntOr("pot_ticks", 0);
        potted = input.getBooleanOr("potted", false);
    }
}
