package net.meffiu.stonercraft.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Gameplay settings decided by the server: {@code config/stonercraft-server.json}, one file for every world.
 * Clients get the values in {@link net.meffiu.stonercraft.network.ServerConfigPayload}.
 */
public record ServerConfig(
        boolean badTrips,
        boolean dryMouth,
        boolean nirvana,
        boolean coughing,
        boolean wanderingTraderSeeds,
        boolean chestLoot,
        boolean farmerTrades,
        boolean wildHempWorldgen,
        float growthSpeed,
        float processingTime,
        float energyUse,
        float effectDuration) {
    public static final Range GROWTH_SPEED = new Range(0.25f, 10f);
    public static final Range PROCESSING_TIME = new Range(0.1f, 10f);
    public static final Range ENERGY_USE = new Range(0.1f, 10f);
    public static final Range EFFECT_DURATION = new Range(0.25f, 4f);

    public static final ServerConfig DEFAULTS = new ServerConfig(
            true, true, true, true, true, true, true, true, 1f, 1f, 1f, 1f);

    public static final Codec<ServerConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            toggle("badTrips", DEFAULTS.badTrips()).forGetter(ServerConfig::badTrips),
            toggle("dryMouth", DEFAULTS.dryMouth()).forGetter(ServerConfig::dryMouth),
            toggle("nirvana", DEFAULTS.nirvana()).forGetter(ServerConfig::nirvana),
            toggle("coughing", DEFAULTS.coughing()).forGetter(ServerConfig::coughing),
            toggle("wanderingTraderSeeds", DEFAULTS.wanderingTraderSeeds()).forGetter(ServerConfig::wanderingTraderSeeds),
            toggle("chestLoot", DEFAULTS.chestLoot()).forGetter(ServerConfig::chestLoot),
            toggle("farmerTrades", DEFAULTS.farmerTrades()).forGetter(ServerConfig::farmerTrades),
            toggle("wildHempWorldgen", DEFAULTS.wildHempWorldgen()).forGetter(ServerConfig::wildHempWorldgen),
            multiplier("growthSpeed", GROWTH_SPEED).forGetter(ServerConfig::growthSpeed),
            multiplier("processingTime", PROCESSING_TIME).forGetter(ServerConfig::processingTime),
            multiplier("energyUse", ENERGY_USE).forGetter(ServerConfig::energyUse),
            multiplier("effectDuration", EFFECT_DURATION).forGetter(ServerConfig::effectDuration)
    ).apply(instance, ServerConfig::new));

    private static final ConfigFile<ServerConfig> FILE = ConfigFile.inConfigDir("stonercraft-server.json", CODEC, DEFAULTS);
    // Set from the client thread by the settings screen in single player, read on the server thread
    private static volatile ServerConfig current = DEFAULTS;
    // On a client, code shared with the server must use the values the server sent, not the local file
    private static Supplier<ServerConfig> clientView = () -> current;

    /** The allowed values of a multiplier; the default is always 1. */
    public record Range(float min, float max) {
        public float clamp(float value) {
            return Float.isNaN(value) ? 1f : Mth.clamp(value, min, max);
        }
    }

    private static MapCodec<Boolean> toggle(String key, boolean defaultValue) {
        return Codec.BOOL.lenientOptionalFieldOf(key, defaultValue);
    }

    private static MapCodec<Float> multiplier(String key, Range range) {
        return Codec.FLOAT.xmap(value -> {
            float clamped = range.clamp(value);
            if (clamped != value) {
                StonerCraft.LOGGER.warn("Server config: {} = {} is outside {}-{}, using {}", key, value, range.min(), range.max(), clamped);
            }
            return clamped;
        }, value -> value).lenientOptionalFieldOf(key, 1f);
    }

    public static void load() {
        current = FILE.load();
    }

    /** The config of this server; on a client only the settings screen should read it. */
    public static ServerConfig get() {
        return current;
    }

    /** The config that applies in this level: the server's own, or on a client the one the server sent. */
    public static ServerConfig get(@Nullable Level level) {
        return level != null && level.isClientSide() ? clientView.get() : current;
    }

    /** The config shown in tooltips and recipe viewers: on a client the server's, elsewhere this server's own. */
    public static ServerConfig displayed() {
        return clientView.get();
    }

    public static void setClientView(Supplier<ServerConfig> view) {
        clientView = view;
    }

    public static void set(ServerConfig config) {
        if (!config.equals(current)) {
            current = config;
            FILE.save(config);
        }
    }

    /** Drying, curing and cooking time. */
    public int processingTicks(int baseTicks) {
        return Math.max(1, Math.round(baseTicks * processingTime));
    }

    /** Energy a device draws per tick; never free, so a device always needs redstone or energy. */
    public long energyPerTick(long baseEnergy) {
        return Math.max(1, Math.round(baseEnergy * energyUse));
    }

    /** Effect time from a puff or an edible, and its caps. */
    public int effectTicks(int baseTicks) {
        return Math.max(1, Math.round(baseTicks * effectDuration));
    }

    /** Ticks between growth steps of a device with its own timer (the growbox). */
    public int growthInterval(int baseTicks) {
        return Math.max(1, Math.round(baseTicks / growthSpeed));
    }

    /**
     * Growth steps a plant takes on one random tick: the whole part of the multiplier, plus one more by chance
     * for the fraction. A plant always lives through the same number of steps, so care stats stay comparable.
     */
    public int growthSteps(RandomSource random) {
        int steps = (int) growthSpeed;
        return random.nextFloat() < growthSpeed - steps ? steps + 1 : steps;
    }
}
