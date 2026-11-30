package net.meffiu.stonercraft.client.network;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.meffiu.stonercraft.network.CoughPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public class ModClientNetworking {
    // Pitch change per tick of a cough: a quick jerk up, then a slower settle back
    private static final float[] COUGH_KICK = {-3.0f, -2.5f, -1.5f, 1.0f, 1.0f, 1.0f};

    private static int coughTick = COUGH_KICK.length;

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(CoughPayload.TYPE, (payload, context) -> coughTick = 0);
        ClientTickEvents.END_CLIENT_TICK.register(ModClientNetworking::tickCough);
    }

    private static void tickCough(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (coughTick >= COUGH_KICK.length || player == null) {
            return;
        }
        player.setXRot(Mth.clamp(player.getXRot() + COUGH_KICK[coughTick], -90.0f, 90.0f));
        coughTick++;
    }
}
