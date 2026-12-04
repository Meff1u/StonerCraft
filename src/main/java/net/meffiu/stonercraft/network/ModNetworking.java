package net.meffiu.stonercraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(CoughPayload.TYPE, CoughPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerConfigPayload.TYPE, ServerConfigPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StaredDownGuyPayload.TYPE, StaredDownGuyPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StaredDownGuyPayload.TYPE, (payload, context) -> {
            // The client only claims it; the effect is the one thing the server can check
            if (context.player().hasEffect(ModEffects.BAD_TRIP)) {
                ModCriteria.DEED.trigger(context.player(), DeedTrigger.Deed.STARED_DOWN_GUY);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendServerConfig(handler.getPlayer()));
    }

    /** Sends the current server config to every player, after it changed. */
    public static void sendServerConfig(MinecraftServer server) {
        server.getPlayerList().getPlayers().forEach(ModNetworking::sendServerConfig);
    }

    private static void sendServerConfig(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, ServerConfigPayload.TYPE)) {
            ServerPlayNetworking.send(player, new ServerConfigPayload(ServerConfig.get()));
        }
    }
}
