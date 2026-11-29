package net.meffiu.stonercraft.block;

import net.minecraft.util.StringRepresentable;

/**
 * Growth stages of a cultivated hemp plant, with the growth points each stage needs
 * before the plant moves on.
 *
 * Timing: a random tick hits a block about every 1365 game ticks (randomTickSpeed 3),
 * light >= 9 lasts roughly 58% of a day and hydrated farmland gives 3 points per lit tick,
 * so the 60 points below take about 2 Minecraft days on a good field.
 */
public enum HempGrowthStage implements StringRepresentable {
    GERMINATION("germination", 3, 4),
    SEEDLING("seedling", 6, 6),
    VEGETATIVE_EARLY("vegetative_early", 9, 9),
    VEGETATIVE_LATE("vegetative_late", 9, 12),
    PRE_FLOWER("pre_flower", 9, 14),
    FLOWERING_EARLY("flowering_early", 12, 15),
    FLOWERING_LATE("flowering_late", 12, 16),
    RIPE("ripe", 0, 16);

    private static final HempGrowthStage[] VALUES = values();

    private final String serializedName;
    private final int growthPoints;
    private final int height;

    HempGrowthStage(String serializedName, int growthPoints, int height) {
        this.serializedName = serializedName;
        this.growthPoints = growthPoints;
        this.height = height;
    }

    /** Points needed to leave this stage. */
    public int growthPoints() {
        return growthPoints;
    }

    /** Height of the outline shape in pixels. */
    public int height() {
        return height;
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
