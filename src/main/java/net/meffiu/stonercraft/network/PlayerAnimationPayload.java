package net.meffiu.stonercraft.network;

import io.netty.buffer.ByteBuf;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/**
 * Plays a one-off body animation on a player for everyone who can see them.
 * Animations held with the use key don't need it: vanilla already syncs the item in use.
 */
public record PlayerAnimationPayload(int entityId, Animation animation, InteractionHand hand) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerAnimationPayload> TYPE =
            new CustomPacketPayload.Type<>(StonerCraft.id("player_animation"));
    public static final StreamCodec<ByteBuf, PlayerAnimationPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlayerAnimationPayload::entityId,
            ByteBufCodecs.idMapper(i -> Animation.values()[i], Animation::ordinal), PlayerAnimationPayload::animation,
            ByteBufCodecs.idMapper(i -> InteractionHand.values()[i], InteractionHand::ordinal), PlayerAnimationPayload::hand,
            PlayerAnimationPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum Animation {
        /** Joint lit with an igniter from the other hand. */
        LIGHT_IGNITER,
        /** Joint lit on a fire, campfire, candle or lava. */
        LIGHT_FIRE,
        /** A single cough of a fit. */
        COUGH
    }
}
