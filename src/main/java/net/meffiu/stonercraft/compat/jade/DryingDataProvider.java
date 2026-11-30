package net.meffiu.stonercraft.compat.jade;

import java.util.ArrayList;
import java.util.List;
import net.meffiu.stonercraft.block.entity.AbstractDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/** Sends the exact drying progress of each slot; the client copy is only updated in steps. */
public enum DryingDataProvider implements StreamServerDataProvider<BlockAccessor, DryingDataProvider.Data> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(ClimateCabinetBlockEntity.SLOTS)), Data::progress,
            ByteBufCodecs.BOOL, Data::paused,
            Data::new);

    @Override
    public @Nullable Data streamData(BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof AbstractDryingBlockEntity dryer)) {
            return null;
        }
        List<Integer> progress = new ArrayList<>(dryer.getItems().size());
        for (int slot = 0; slot < dryer.getItems().size(); slot++) {
            progress.add(dryer.getDryingProgress(slot));
        }
        return new Data(progress, dryer.isDryingPaused());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.DRYING;
    }

    public record Data(List<Integer> progress, boolean paused) {
    }
}
