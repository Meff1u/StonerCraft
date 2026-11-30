package net.meffiu.stonercraft.block.entity;

import java.util.EnumSet;
import java.util.Set;

import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * What a growing hemp plant remembers, wherever it grows (in the world or in a growbox): progress
 * of the current stage, care statistics over its whole life, fertilizers and genetics.
 * The care stats decide the harvest quality.
 */
public class HempPlantData {
    private final Runnable onChanged;

    private int progress;
    private int totalTicks;
    private int goodLightTicks;
    private int hydratedTicks;
    private boolean fedGrowth;
    private boolean fedBloom;
    private @Nullable HempStrain father;
    private @Nullable HempStrain pollen;
    private int pollenTaken;

    /** @param onChanged called after every change, usually the owner's {@code setChanged} */
    public HempPlantData(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    /** Records one growth tick and returns the progress of the current stage. */
    public int recordTick(int growthPoints, boolean goodLight, boolean hydrated) {
        totalTicks++;
        if (goodLight) {
            goodLightTicks++;
        }
        if (hydrated) {
            hydratedTicks++;
        }
        progress += growthPoints;
        onChanged.run();
        return progress;
    }

    /** Growth points collected in the current stage. */
    public int getProgress() {
        return progress;
    }

    /** Starts a new stage with the points carried over from the last one. */
    public void resetProgress(int carried) {
        progress = carried;
        onChanged.run();
    }

    /** Growth ticks recorded so far, and how many of them had good light and water. */
    public int getTotalTicks() {
        return totalTicks;
    }

    public int getGoodLightTicks() {
        return goodLightTicks;
    }

    public int getHydratedTicks() {
        return hydratedTicks;
    }

    /** The quality the flowers would have with the care so far. */
    public HempQuality quality(boolean premiumAllowed) {
        return HempQuality.fromCare(totalTicks, goodLightTicks, hydratedTicks, premiumAllowed);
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
        onChanged.run();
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

    public void setFather(@Nullable HempStrain father) {
        this.father = father;
        onChanged.run();
    }

    /** The strain of the pollen the plant was pollinated with, or null when it was not. */
    public @Nullable HempStrain getPollen() {
        return pollen;
    }

    /** Pollinates the plant; new pollen replaces the old. */
    public void pollinate(HempStrain strain) {
        pollen = strain;
        onChanged.run();
    }

    /** Pollen already brushed off this plant. */
    public int getPollenTaken() {
        return pollenTaken;
    }

    public void takePollen() {
        pollenTaken++;
        onChanged.run();
    }

    // The keys are the ones the hemp plant block entity used before this class existed
    public void save(ValueOutput output) {
        output.putInt("progress", progress);
        output.putInt("total_ticks", totalTicks);
        output.putInt("lit_ticks", goodLightTicks);
        output.putInt("hydrated_ticks", hydratedTicks);
        output.putBoolean("fed_growth", fedGrowth);
        output.putBoolean("fed_bloom", fedBloom);
        output.storeNullable("father", HempStrain.CODEC, father);
        output.storeNullable("pollen", HempStrain.CODEC, pollen);
        output.putInt("pollen_taken", pollenTaken);
    }

    public void load(ValueInput input) {
        progress = input.getIntOr("progress", 0);
        totalTicks = input.getIntOr("total_ticks", 0);
        goodLightTicks = input.getIntOr("lit_ticks", 0);
        hydratedTicks = input.getIntOr("hydrated_ticks", 0);
        fedGrowth = input.getBooleanOr("fed_growth", false);
        fedBloom = input.getBooleanOr("fed_bloom", false);
        father = input.read("father", HempStrain.CODEC).orElse(null);
        pollen = input.read("pollen", HempStrain.CODEC).orElse(null);
        pollenTaken = input.getIntOr("pollen_taken", 0);
    }
}
