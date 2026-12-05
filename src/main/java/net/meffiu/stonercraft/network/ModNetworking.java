package net.meffiu.stonercraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.effect.ModEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(CoughPayload.TYPE, CoughPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerConfigPayload.TYPE, ServerConfigPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerAnimationPayload.TYPE, PlayerAnimationPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StaredDownGuyPayload.TYPE, StaredDownGuyPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StaredDownGuyPayload.TYPE, (payload, context) -> {
            // The client only claims it; the effect is the one thing the server can check
            if (context.player().hasEffect(ModEffects.BAD_TRIP)) {
                ModCriteria.DEED.trigger(context.player(), DeedTrigger.Deed.STARED_DOWN_GUY);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendServerConfig(handler.getPlayer()));
    }

    /** Plays a body animation on the player, for them and everyone who sees them. */
    public static void sendAnimation(Player player, PlayerAnimationPayload.Animation animation, InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        PlayerAnimationPayload payload = new PlayerAnimationPayload(player.getId(), animation, hand);
        sendAnimation(serverPlayer, payload);
        PlayerLookup.tracking(player).forEach(viewer -> sendAnimation(viewer, payload));
    }

    private static void sendAnimation(ServerPlayer viewer, PlayerAnimationPayload payload) {
        if (ServerPlayNetworking.canSend(viewer, PlayerAnimationPayload.TYPE)) {
            ServerPlayNetworking.send(viewer, payload);
        }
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
