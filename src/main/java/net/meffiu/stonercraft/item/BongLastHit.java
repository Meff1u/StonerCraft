package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Who took the last hit from a bong and when: a hit by someone else soon after counts as passing it. */
public record BongLastHit(UUID player, long gameTime) {
    public static final Codec<BongLastHit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("player").forGetter(BongLastHit::player),
            Codec.LONG.fieldOf("game_time").forGetter(BongLastHit::gameTime)
    ).apply(instance, BongLastHit::new));
    public static final StreamCodec<ByteBuf, BongLastHit> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, BongLastHit::player,
            ByteBufCodecs.VAR_LONG, BongLastHit::gameTime,
            BongLastHit::new
    );
}
