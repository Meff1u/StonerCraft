package net.meffiu.stonercraft.compat.jade;

import java.util.Optional;

import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.block.entity.HempPlantData;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/** Sends what a growbox is doing, its tank, seed, fertilizer and harvest slots, and the plant inside, for either half. */
public enum GrowboxDataProvider implements StreamServerDataProvider<BlockAccessor, GrowboxDataProvider.Data> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, Plant> PLANT_CODEC = StreamCodec.composite(
            HempStrain.STREAM_CODEC, Plant::mother,
            ByteBufCodecs.idMapper(HempGrowthStage::byAge, HempGrowthStage::age), Plant::stage,
            ByteBufCodecs.VAR_INT, Plant::percent,
            HempQuality.STREAM_CODEC, Plant::expectedQuality,
            ByteBufCodecs.BOOL, Plant::fedGrowth,
            ByteBufCodecs.BOOL, Plant::fedBloom,
            ByteBufCodecs.optional(HempStrain.STREAM_CODEC), Plant::father,
            ByteBufCodecs.optional(HempStrain.STREAM_CODEC), Plant::pollen,
            ByteBufCodecs.VAR_INT, Plant::pollenTaken,
            Plant::new);

    private static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(i -> GrowboxBlockEntity.Status.values()[i], Enum::ordinal), Data::status,
            ByteBufCodecs.VAR_INT, Data::water,
            ByteBufCodecs.VAR_INT, Data::seeds,
            ByteBufCodecs.VAR_INT, Data::growthFertilizer,
            ByteBufCodecs.VAR_INT, Data::bloomFertilizer,
            ByteBufCodecs.VAR_INT, Data::output,
            ByteBufCodecs.optional(PLANT_CODEC), Data::plant,
            Data::new);

    @Override
    public @Nullable Data streamData(BlockAccessor accessor) {
        BlockState state = accessor.getBlockState();
        if (!(state.getBlock() instanceof GrowboxBlock)
                || !(accessor.getLevel().getBlockEntity(GrowboxBlock.lowerPos(accessor.getPosition(), state))
                        instanceof GrowboxBlockEntity growbox)) {
            return null;
        }
        Optional<Plant> plant = Optional.empty();
        if (growbox.hasPlant()) {
            HempPlantData data = growbox.plantData();
            plant = Optional.of(new Plant(growbox.mother(), growbox.stage(), growbox.growthPercent(), growbox.expectedQuality(),
                    data.isFed(Fertilizer.GROWTH), data.isFed(Fertilizer.BLOOM),
                    Optional.ofNullable(data.getFather()), Optional.ofNullable(data.getPollen()), data.getPollenTaken()));
        }
        return new Data(growbox.status(), growbox.getWater(), growbox.seedCount(),
                growbox.fertilizerCount(Fertilizer.GROWTH), growbox.fertilizerCount(Fertilizer.BLOOM), growbox.outputCount(), plant);
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return STREAM_CODEC;
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.GROWBOX;
    }

    public record Data(GrowboxBlockEntity.Status status, int water, int seeds, int growthFertilizer, int bloomFertilizer,
            int output, Optional<Plant> plant) {
    }

    public record Plant(HempStrain mother, HempGrowthStage stage, int percent, HempQuality expectedQuality,
            boolean fedGrowth, boolean fedBloom, Optional<HempStrain> father, Optional<HempStrain> pollen, int pollenTaken) {
    }
}
