package net.meffiu.stonercraft.network;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Tells a client that its player coughed, so it can kick the camera. */
public record CoughPayload() implements CustomPacketPayload {
    public static final CoughPayload INSTANCE = new CoughPayload();
    public static final CustomPacketPayload.Type<CoughPayload> TYPE = new CustomPacketPayload.Type<>(StonerCraft.id("cough"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CoughPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
