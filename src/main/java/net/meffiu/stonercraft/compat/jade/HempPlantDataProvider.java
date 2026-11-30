package net.meffiu.stonercraft.compat.jade;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import net.meffiu.stonercraft.block.GrowthLight;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.entity.HempPlantBlockEntity;
import net.meffiu.stonercraft.block.entity.HempPlantData;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/** Sends the hemp plant's stage progress, expected quality, care, fertilizers, light, growth pause and genetics, checked on the server. */
public enum HempPlantDataProvider implements StreamServerDataProvider<BlockAccessor, HempPlantDataProvider.Data> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Data::progress,
            HempQuality.STREAM_CODEC, Data::expectedQuality,
            ByteBufCodecs.optional(ByteBufCodecs.idMapper(i -> HempPlantBlock.GrowthPause.values()[i], Enum::ordinal)), Data::pause,
            ByteBufCodecs.idMapper(i -> GrowthLight.values()[i], Enum::ordinal), Data::light,
            ByteBufCodecs.VAR_INT, Data::totalTicks,
            ByteBufCodecs.VAR_INT, Data::goodLightTicks,
            ByteBufCodecs.VAR_INT, Data::hydratedTicks,
            ByteBufCodecs.BOOL, Data::fedGrowth,
            ByteBufCodecs.BOOL, Data::fedBloom,
            ByteBufCodecs.optional(HempStrain.STREAM_CODEC), Data::father,
            ByteBufCodecs.optional(HempStrain.STREAM_CODEC), Data::pollen,
            ByteBufCodecs.VAR_INT, Data::pollenTaken,
            Data::new);

    @Override
    public @Nullable Data streamData(BlockAccessor accessor) {
        Level level = accessor.getLevel();
        BlockPos lowerPos = HempPlantBlock.lowerPos(accessor.getPosition(), accessor.getBlockState());
        BlockState lowerState = level.getBlockState(lowerPos);
        if (!(lowerState.getBlock() instanceof HempPlantBlock block)
                || !(level.getBlockEntity(lowerPos) instanceof HempPlantBlockEntity plant)) {
            return null;
        }
        HempPlantData data = plant.plantData();
        return new Data(data.getProgress(), plant.expectedQuality(),
                Optional.ofNullable(block.growthPause(level, lowerPos, lowerState, plant)), GrowthLight.of(level, lowerPos),
                data.getTotalTicks(), data.getGoodLightTicks(), data.getHydratedTicks(),
                data.isFed(Fertilizer.GROWTH), data.isFed(Fertilizer.BLOOM),
                Optional.ofNullable(data.getFather()), Optional.ofNullable(data.getPollen()), data.getPollenTaken());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.HEMP_PLANT;
    }

    public record Data(int progress, HempQuality expectedQuality, Optional<HempPlantBlock.GrowthPause> pause,
            GrowthLight light, int totalTicks, int goodLightTicks, int hydratedTicks, boolean fedGrowth, boolean fedBloom,
            Optional<HempStrain> father, Optional<HempStrain> pollen, int pollenTaken) {

        public Set<Fertilizer> fed() {
            Set<Fertilizer> fed = EnumSet.noneOf(Fertilizer.class);
            if (fedGrowth) {
                fed.add(Fertilizer.GROWTH);
            }
            if (fedBloom) {
                fed.add(Fertilizer.BLOOM);
            }
            return fed;
        }
    }
}
