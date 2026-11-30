package net.meffiu.stonercraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

/** The light a hemp plant gets. Any bright light lets it grow, only sun and grow lamps count for quality. */
public enum GrowthLight {
    SUN("sun"),
    LAMP("lamp"),
    WEAK("weak"),
    DARK("dark");

    private static final int MIN_LIGHT = 9;

    private final String name;

    GrowthLight(String name) {
        this.name = name;
    }

    /** The light of the plant whose lower half is at the given position. */
    public static GrowthLight of(LevelReader level, BlockPos pos) {
        // Sky light only, following the time of day and the weather
        if (level.getEffectiveSkyBrightness(pos) >= MIN_LIGHT) {
            return SUN;
        }
        // Checked before the brightness: the edge of a lamp's reach can be dimmer than the minimum
        if (GrowLampBlock.shinesOn(level, pos)) {
            return LAMP;
        }
        return level.getMaxLocalRawBrightness(pos) >= MIN_LIGHT ? WEAK : DARK;
    }

    public boolean canGrow() {
        return this != DARK;
    }

    public boolean isGood() {
        return this == SUN || this == LAMP;
    }

    public String translationKey() {
        return "light.stonercraft." + name;
    }
}
