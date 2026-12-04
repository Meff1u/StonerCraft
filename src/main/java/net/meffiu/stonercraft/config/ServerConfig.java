package net.meffiu.stonercraft.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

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
        boolean wildHempWorldgen) {
    public static final ServerConfig DEFAULTS = new ServerConfig(true, true, true, true, true, true, true, true);

    public static final Codec<ServerConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            toggle("badTrips", DEFAULTS.badTrips()).forGetter(ServerConfig::badTrips),
            toggle("dryMouth", DEFAULTS.dryMouth()).forGetter(ServerConfig::dryMouth),
            toggle("nirvana", DEFAULTS.nirvana()).forGetter(ServerConfig::nirvana),
            toggle("coughing", DEFAULTS.coughing()).forGetter(ServerConfig::coughing),
            toggle("wanderingTraderSeeds", DEFAULTS.wanderingTraderSeeds()).forGetter(ServerConfig::wanderingTraderSeeds),
            toggle("chestLoot", DEFAULTS.chestLoot()).forGetter(ServerConfig::chestLoot),
            toggle("farmerTrades", DEFAULTS.farmerTrades()).forGetter(ServerConfig::farmerTrades),
            toggle("wildHempWorldgen", DEFAULTS.wildHempWorldgen()).forGetter(ServerConfig::wildHempWorldgen)
    ).apply(instance, ServerConfig::new));

    private static final ConfigFile<ServerConfig> FILE = ConfigFile.inConfigDir("stonercraft-server.json", CODEC, DEFAULTS);
    // Set from the client thread by the settings screen in single player, read on the server thread
    private static volatile ServerConfig current = DEFAULTS;

    private static MapCodec<Boolean> toggle(String key, boolean defaultValue) {
        return Codec.BOOL.lenientOptionalFieldOf(key, defaultValue);
    }

    public static void load() {
        current = FILE.load();
    }

    public static ServerConfig get() {
        return current;
    }

    public static void set(ServerConfig config) {
        if (!config.equals(current)) {
            current = config;
            FILE.save(config);
        }
    }
}
