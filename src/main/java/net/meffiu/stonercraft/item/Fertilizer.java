package net.meffiu.stonercraft.item;

import net.meffiu.stonercraft.block.HempGrowthStage;
import org.jspecify.annotations.Nullable;

/**
 * The two hemp fertilizers, each for its own group of growth stages. A plant takes each one once:
 * the stages of its group need fewer growth points, and a ripe plant gives an extra flower.
 */
public enum Fertilizer {
    GROWTH("growth", HempGrowthStage.GERMINATION, HempGrowthStage.VEGETATIVE_LATE),
    BLOOM("bloom", HempGrowthStage.PRE_FLOWER, HempGrowthStage.FLOWERING_LATE);

    public static final float THRESHOLD_MULTIPLIER = 0.8f;
    public static final int BONUS_FLOWERS = 1;
    public static final String ALREADY_FED_KEY = "message.stonercraft.fertilizer.already_fed";

    private final String name;
    private final HempGrowthStage first;
    private final HempGrowthStage last;

    Fertilizer(String name, HempGrowthStage first, HempGrowthStage last) {
        this.name = name;
        this.first = first;
        this.last = last;
    }

    public boolean appliesTo(HempGrowthStage stage) {
        return stage.ordinal() >= first.ordinal() && stage.ordinal() <= last.ordinal();
    }

    /** The fertilizer that works in the given stage, or null for a ripe plant. */
    public static @Nullable Fertilizer forStage(HempGrowthStage stage) {
        for (Fertilizer fertilizer : values()) {
            if (fertilizer.appliesTo(stage)) {
                return fertilizer;
            }
        }
        return null;
    }

    public String translationKey() {
        return "fertilizer.stonercraft." + name;
    }

    /** Overlay message when this fertilizer is used outside its stages. */
    public String wrongStageKey() {
        return "message.stonercraft.fertilizer.wrong_stage." + name;
    }
}
