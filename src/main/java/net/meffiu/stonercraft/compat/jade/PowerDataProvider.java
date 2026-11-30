package net.meffiu.stonercraft.compat.jade;

import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.power.PowerSource;
import net.meffiu.stonercraft.power.Powered;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/**
 * Sends what powers a device; only the server knows. The stored energy itself is shown by Jade's
 * own energy bar, which reads Team Reborn Energy storages.
 */
public enum PowerDataProvider implements StreamServerDataProvider<BlockAccessor, PowerSource> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, PowerSource> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> PowerSource.values()[id], PowerSource::ordinal).cast();

    @Override
    public @Nullable PowerSource streamData(BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof Powered device) {
            return device.power().source();
        }
        // The upper half of a growbox has no block entity of its own
        BlockState state = accessor.getBlockState();
        if (state.getBlock() instanceof GrowboxBlock
                && accessor.getLevel().getBlockEntity(GrowboxBlock.lowerPos(accessor.getPosition(), state)) instanceof Powered device) {
            return device.power().source();
        }
        return null;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, PowerSource> streamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.POWER;
    }
}
