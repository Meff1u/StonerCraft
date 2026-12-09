package net.meffiu.stonercraft.network;

import io.netty.buffer.ByteBuf;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.config.ServerConfig;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The server's config, sent on join and after a reload, so clients can show the values in effect. */
public record ServerConfigPayload(ServerConfig config) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerConfigPayload> TYPE = new CustomPacketPayload.Type<>(StonerCraft.id("server_config"));
    public static final StreamCodec<ByteBuf, ServerConfigPayload> STREAM_CODEC =
            ByteBufCodecs.fromCodec(ServerConfig.CODEC, NbtAccounter::defaultQuota).map(ServerConfigPayload::new, ServerConfigPayload::config);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
