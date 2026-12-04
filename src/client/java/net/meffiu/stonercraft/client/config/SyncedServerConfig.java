package net.meffiu.stonercraft.client.config;

import net.meffiu.stonercraft.config.ServerConfig;

/** The config of the server this client plays on, as last sent by it; defaults outside a world. */
public final class SyncedServerConfig {
    private static ServerConfig current = ServerConfig.DEFAULTS;

    private SyncedServerConfig() {
    }

    public static ServerConfig get() {
        return current;
    }

    public static void set(ServerConfig config) {
        current = config;
    }

    public static void reset() {
        current = ServerConfig.DEFAULTS;
    }
}
