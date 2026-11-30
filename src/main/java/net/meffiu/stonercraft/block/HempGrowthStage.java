package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.util.StringRepresentable;

/**
 * Growth stages of a cultivated hemp plant, with the growth points each stage needs
 * before the plant moves on. The block stores a stage as its age (the declaration order).
 *
 * Timing: a random tick hits a block about every 1365 game ticks (randomTickSpeed 3),
 * sun light >= 9 lasts roughly 58% of a day and hydrated farmland gives 3 points per lit tick,
 * so the 60 points below take about 2 Minecraft days on a good field (less with night light).
 */
public enum HempGrowthStage implements StringRepresentable {
    GERMINATION("germination", 3, 4),
    SEEDLING("seedling", 6, 6),
    VEGETATIVE_EARLY("vegetative_early", 9, 9),
    VEGETATIVE_LATE("vegetative_late", 9, 22),
    PRE_FLOWER("pre_flower", 9, 26),
    FLOWERING_EARLY("flowering_early", 12, 28),
    FLOWERING_LATE("flowering_late", 12, 30),
    RIPE("ripe", 0, 30);

    private static final HempGrowthStage[] VALUES = values();

    private final String serializedName;
    private final int growthPoints;
    private final int height;

    HempGrowthStage(String serializedName, int growthPoints, int height) {
        this.serializedName = serializedName;
        this.growthPoints = growthPoints;
        this.height = height;
    }

    public static HempGrowthStage byAge(int age) {
        return VALUES[age];
    }

    public int age() {
        return ordinal();
    }

    /** Points needed to leave this stage for the given strain, which speeds up or slows down flowering. */
    public int requiredPoints(HempStrain strain) {
        if (!isFlowering()) {
            return growthPoints;
        }
        return Math.max(1, Math.round(growthPoints / strain.floweringSpeed()));
    }

    /** Share of the plant's whole life cycle already grown, from 0 to 1, given the progress within this stage. */
    public float overallProgress(HempStrain strain, int stageProgress) {
        if (isRipe()) {
            return 1.0f;
        }
        int done = Math.min(stageProgress, requiredPoints(strain));
        int total = 0;
        for (HempGrowthStage stage : VALUES) {
            int points = stage.requiredPoints(strain);
            if (stage.ordinal() < ordinal()) {
                done += points;
            }
            total += points;
        }
        return (float) done / total;
    }

    public String translationKey() {
        return "block.stonercraft.hemp_plant.stage." + serializedName;
    }

    /** Total height of the plant's outline shape in pixels, above 16 for two-block stages. */
    public int height() {
        return height;
    }

    /** From late vegetation on the plant is two blocks tall. */
    public boolean isDouble() {
        return ordinal() >= VEGETATIVE_LATE.ordinal();
    }

    /** Flowering stages, the ones a strain's flowering speed applies to. */
    public boolean isFlowering() {
        return this == FLOWERING_EARLY || this == FLOWERING_LATE;
    }

    public boolean isRipe() {
        return this == RIPE;
    }

    public HempGrowthStage next() {
        return isRipe() ? RIPE : VALUES[ordinal() + 1];
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
