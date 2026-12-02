package net.meffiu.stonercraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.effect.ModEffects;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(CoughPayload.TYPE, CoughPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StaredDownGuyPayload.TYPE, StaredDownGuyPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StaredDownGuyPayload.TYPE, (payload, context) -> {
            // The client only claims it; the effect is the one thing the server can check
            if (context.player().hasEffect(ModEffects.BAD_TRIP)) {
                ModCriteria.DEED.trigger(context.player(), DeedTrigger.Deed.STARED_DOWN_GUY);
            }
        });
    }
}
