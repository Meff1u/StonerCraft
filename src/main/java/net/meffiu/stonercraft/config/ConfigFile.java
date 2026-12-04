package net.meffiu.stonercraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.meffiu.stonercraft.StonerCraft;

/**
 * A JSON config file read and written through a codec. A missing file is created with the defaults.
 * After a successful read the file is written back, so options added in a newer version show up
 * in an old file. A file that cannot be read is left alone and the defaults are used.
 */
public final class ConfigFile<T> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path path;
    private final Codec<T> codec;
    private final T defaults;

    public ConfigFile(Path path, Codec<T> codec, T defaults) {
        this.path = path;
        this.codec = codec;
        this.defaults = defaults;
    }

    /** A file in the game's {@code config} folder. */
    public static <T> ConfigFile<T> inConfigDir(String fileName, Codec<T> codec, T defaults) {
        return new ConfigFile<>(FabricLoader.getInstance().getConfigDir().resolve(fileName), codec, defaults);
    }

    public T load() {
        if (!Files.exists(path)) {
            save(defaults);
            return defaults;
        }
        Optional<T> value;
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonElement json = JsonParser.parseReader(reader);
            value = codec.parse(JsonOps.INSTANCE, json).resultOrPartial(
                    error -> StonerCraft.LOGGER.warn("Problem in config {}: {}", path, error));
        } catch (IOException | JsonParseException e) {
            StonerCraft.LOGGER.error("Could not read config {}, using defaults", path, e);
            return defaults;
        }
        if (value.isEmpty()) {
            StonerCraft.LOGGER.error("Could not read config {}, using defaults", path);
            return defaults;
        }
        save(value.get());
        return value.get();
    }

    public void save(T value) {
        try {
            JsonElement json = codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(json) + System.lineSeparator());
        } catch (IOException | IllegalStateException e) {
            StonerCraft.LOGGER.error("Could not save config {}", path, e);
        }
    }
}
