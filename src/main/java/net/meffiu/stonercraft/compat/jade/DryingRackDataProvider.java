package net.meffiu.stonercraft.compat.jade;

import java.util.ArrayList;
import java.util.List;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/** Sends the exact drying progress of each slot; the client copy is only updated in steps. */
public enum DryingRackDataProvider implements StreamServerDataProvider<BlockAccessor, DryingRackDataProvider.Data> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(DryingRackBlockEntity.SLOTS)), Data::progress,
            ByteBufCodecs.BOOL, Data::paused,
            Data::new);

    @Override
    public @Nullable Data streamData(BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof DryingRackBlockEntity rack)) {
            return null;
        }
        List<Integer> progress = new ArrayList<>(DryingRackBlockEntity.SLOTS);
        for (int slot = 0; slot < DryingRackBlockEntity.SLOTS; slot++) {
            progress.add(rack.getDryingProgress(slot));
        }
        return new Data(progress, rack.isDryingPaused());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.DRYING_RACK;
    }

    public record Data(List<Integer> progress, boolean paused) {
    }
}
