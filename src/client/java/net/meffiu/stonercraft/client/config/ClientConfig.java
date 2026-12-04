package net.meffiu.stonercraft.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meffiu.stonercraft.config.ConfigFile;

/** What each player sees and hears: {@code config/stonercraft-client.json}. */
public record ClientConfig(
        boolean badTripGuy,
        boolean badTripSounds,
        boolean coughCameraShake,
        boolean nirvanaSound,
        boolean reduceFlashing) {
    public static final ClientConfig DEFAULTS = new ClientConfig(true, true, true, true, false);

    public static final Codec<ClientConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            toggle("badTripGuy", DEFAULTS.badTripGuy()).forGetter(ClientConfig::badTripGuy),
            toggle("badTripSounds", DEFAULTS.badTripSounds()).forGetter(ClientConfig::badTripSounds),
            toggle("coughCameraShake", DEFAULTS.coughCameraShake()).forGetter(ClientConfig::coughCameraShake),
            toggle("nirvanaSound", DEFAULTS.nirvanaSound()).forGetter(ClientConfig::nirvanaSound),
            toggle("reduceFlashing", DEFAULTS.reduceFlashing()).forGetter(ClientConfig::reduceFlashing)
    ).apply(instance, ClientConfig::new));

    private static final ConfigFile<ClientConfig> FILE = ConfigFile.inConfigDir("stonercraft-client.json", CODEC, DEFAULTS);
    private static ClientConfig current = DEFAULTS;

    // Lenient: a missing or broken value falls back to its default instead of failing the whole file
    private static MapCodec<Boolean> toggle(String key, boolean defaultValue) {
        return Codec.BOOL.lenientOptionalFieldOf(key, defaultValue);
    }

    public static void load() {
        current = FILE.load();
    }

    public static ClientConfig get() {
        return current;
    }

    public static void set(ClientConfig config) {
        if (!config.equals(current)) {
            current = config;
            FILE.save(config);
        }
    }
}
