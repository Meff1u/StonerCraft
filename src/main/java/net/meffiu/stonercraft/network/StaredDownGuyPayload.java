package net.meffiu.stonercraft.network;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent by a client when its Bad Trip Guy vanished because the player stared at it. The figure
 * exists only on the client, so the server cannot see this itself.
 */
public record StaredDownGuyPayload() implements CustomPacketPayload {
    public static final StaredDownGuyPayload INSTANCE = new StaredDownGuyPayload();
    public static final CustomPacketPayload.Type<StaredDownGuyPayload> TYPE =
            new CustomPacketPayload.Type<>(StonerCraft.id("stared_down_guy"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaredDownGuyPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
