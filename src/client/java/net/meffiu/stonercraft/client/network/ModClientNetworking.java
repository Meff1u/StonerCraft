package net.meffiu.stonercraft.client.network;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.meffiu.stonercraft.client.animation.ModPlayerAnimations;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.config.SyncedServerConfig;
import net.meffiu.stonercraft.network.CoughPayload;
import net.meffiu.stonercraft.network.PlayerAnimationPayload;
import net.meffiu.stonercraft.network.ServerConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public class ModClientNetworking {
    // Pitch change per tick of a cough: a quick jerk up, then a slower settle back
    private static final float[] COUGH_JERK = {-3.0f, -2.5f, -1.5f};
    // Shares of the jerk given back each tick; they add up to 1, so the head ends where it started
    private static final float[] COUGH_SETTLE = {0.2f, 0.2f, 0.2f, 0.15f, 0.125f, 0.125f};

    private static int coughTick = COUGH_JERK.length + COUGH_SETTLE.length;
    private static float coughJerked;

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(CoughPayload.TYPE, (payload, context) -> {
            if (!ClientConfig.get().coughCameraShake()) {
                return;
            }
            coughTick = 0;
            coughJerked = 0.0f;
        });
        ClientTickEvents.END_CLIENT_TICK.register(ModClientNetworking::tickCough);
        ClientPlayNetworking.registerGlobalReceiver(PlayerAnimationPayload.TYPE, (payload, context) -> {
            if (context.client().level != null
                    && context.client().level.getEntity(payload.entityId()) instanceof AbstractClientPlayer player) {
                ModPlayerAnimations.play(player, payload.animation(), payload.hand());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
                (payload, context) -> SyncedServerConfig.set(payload.config()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SyncedServerConfig.reset());
    }

    private static void tickCough(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (coughTick >= COUGH_JERK.length + COUGH_SETTLE.length || player == null) {
            return;
        }
        float before = player.getXRot();
        float change = coughTick < COUGH_JERK.length
                ? COUGH_JERK[coughTick]
                : -coughJerked * COUGH_SETTLE[coughTick - COUGH_JERK.length];
        player.setXRot(Mth.clamp(before + change, -90.0f, 90.0f));
        // Counts what was really applied, so looking straight up (the clamp) cannot leave the head tilted
        if (coughTick < COUGH_JERK.length) {
            coughJerked += player.getXRot() - before;
        }
        coughTick++;
    }
}
