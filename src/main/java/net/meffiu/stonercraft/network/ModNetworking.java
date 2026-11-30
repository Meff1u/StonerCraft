package net.meffiu.stonercraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(CoughPayload.TYPE, CoughPayload.STREAM_CODEC);
    }
}
