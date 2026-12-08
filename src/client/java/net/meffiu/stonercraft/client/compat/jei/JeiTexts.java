package net.meffiu.stonercraft.client.compat.jei;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.Supplier;
import net.meffiu.stonercraft.config.ServerConfig;
import net.minecraft.network.chat.Component;

/** Translation keys of the JEI plugin. Kept free of JEI classes, so datagen can read them without JEI. */
public final class JeiTexts {
    public static final String DRYING = "jei.stonercraft.category.drying";
    public static final String CURING = "jei.stonercraft.category.curing";
    public static final String GROWING = "jei.stonercraft.category.growing";
    public static final String ROLLING = "jei.stonercraft.category.rolling";
    public static final String POLLEN = "jei.stonercraft.category.pollen";
    public static final String COOKING = "jei.stonercraft.category.cooking";

    public static final String TIME = "jei.stonercraft.time";
    public static final String MINUTES = "jei.stonercraft.time.minutes";
    public static final String MINUTES_SECONDS = "jei.stonercraft.time.minutes_seconds";
    public static final String SECONDS = "jei.stonercraft.time.seconds";
    public static final String POWER = "jei.stonercraft.power";
    public static final String NO_POWER = "jei.stonercraft.no_power";
    public static final String PAUSES_IN_RAIN = "jei.stonercraft.pauses_in_rain";
    public static final String CURED_EFFECT = "jei.stonercraft.cured_effect";
    public static final String DRIES_AND_CURES = "jei.stonercraft.dries_and_cures";
    public static final String BEST_QUALITY = "jei.stonercraft.best_quality";
    public static final String FARMLAND = "jei.stonercraft.growing.farmland";
    public static final String GROW_POT = "jei.stonercraft.growing.grow_pot";
    public static final String GROWBOX = "jei.stonercraft.growing.growbox";
    public static final String GROWBOX_SELF_CARE = "jei.stonercraft.growing.growbox_self_care";
    public static final String FLOWERS = "jei.stonercraft.flowers";
    public static final String SEEDS = "jei.stonercraft.seeds";
    public static final String HOLD_USE = "jei.stonercraft.rolling.hold_use";
    public static final String CARRIES_OVER = "jei.stonercraft.rolling.carries_over";
    public static final String BRUSH = "jei.stonercraft.pollen.brush";
    public static final String BRUSH_YIELD = "jei.stonercraft.pollen.brush_yield";
    public static final String CROSS = "jei.stonercraft.pollen.cross";
    public static final String CROSS_YIELD = "jei.stonercraft.pollen.cross_yield";

    public static final String COOKING_BATCH = "jei.stonercraft.cooking.batch";
    public static final String NEEDS_HEAT = "jei.stonercraft.cooking.needs_heat";
    public static final String CARRIES_TO_BUTTER = "jei.stonercraft.cooking.carries_over";

    public static final String INFO_EDIBLES = "jei.stonercraft.info.edibles";
    public static final String INFO_WILD_HEMP = "jei.stonercraft.info.wild_hemp";
    public static final String INFO_GROW_FERTILIZER = "jei.stonercraft.info.grow_fertilizer";
    public static final String INFO_BLOOM_FERTILIZER = "jei.stonercraft.info.bloom_fertilizer";
    public static final String INFO_WATERING_CAN = "jei.stonercraft.info.watering_can";
    public static final String INFO_LIGHTER = "jei.stonercraft.info.lighter";
    public static final String INFO_GROW_LAMP = "jei.stonercraft.info.grow_lamp";
    public static final String INFO_LED_GROW_PANEL = "jei.stonercraft.info.led_grow_panel";

    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_MINUTE = 1200;
    private static final DecimalFormat SECONDS_FORMAT = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private JeiTexts() {
    }

    /** "Time: 6 min 40 s" in real time. */
    public static Component time(int ticks) {
        return Component.translatable(TIME, duration(ticks));
    }

    /** "6 min 40 s", or "1.5 s" under a minute. */
    public static Component duration(int ticks) {
        if (ticks < TICKS_PER_MINUTE) {
            return Component.translatable(SECONDS, SECONDS_FORMAT.format(ticks / (double) TICKS_PER_SECOND));
        }
        if (ticks % TICKS_PER_MINUTE == 0) {
            return Component.translatable(MINUTES, ticks / TICKS_PER_MINUTE);
        }
        return Component.translatable(MINUTES_SECONDS, ticks / TICKS_PER_MINUTE, ticks % TICKS_PER_MINUTE / TICKS_PER_SECOND);
    }

    public static Component power(long energyPerTick) {
        return energyPerTick > 0 ? Component.translatable(POWER, energyPerTick) : Component.translatable(NO_POWER);
    }

    /** "Time: …" for a processing time, with the multiplier of the server the player is on. */
    public static Supplier<Component> processingTime(int baseTicks) {
        return () -> time(ServerConfig.displayed().processingTicks(baseTicks));
    }

    /** The E per tick of a device with the server's multiplier, or "No power" for 0. */
    public static Supplier<Component> energy(long baseEnergyPerTick) {
        return () -> power(baseEnergyPerTick > 0 ? ServerConfig.displayed().energyPerTick(baseEnergyPerTick) : 0);
    }
}
