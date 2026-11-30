package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * The flower loaded into a vaporizer and how many puffs it still gives. The template keeps every
 * component of the dried flower (strain, father, quality, curing), so a puff reads them as usual.
 */
public record VaporizerChamber(ItemStackTemplate flower, int puffsLeft) {
    public static final Codec<VaporizerChamber> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStackTemplate.CODEC.fieldOf("flower").forGetter(VaporizerChamber::flower),
            ExtraCodecs.POSITIVE_INT.fieldOf("puffs_left").forGetter(VaporizerChamber::puffsLeft)
    ).apply(instance, VaporizerChamber::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, VaporizerChamber> STREAM_CODEC = StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC, VaporizerChamber::flower,
            ByteBufCodecs.VAR_INT, VaporizerChamber::puffsLeft,
            VaporizerChamber::new
    );

    public static VaporizerChamber fresh(ItemStack flower) {
        return new VaporizerChamber(ItemStackTemplate.fromNonEmptyStack(flower, 1), VaporizerItem.PUFFS_PER_FLOWER);
    }

    public boolean isUntouched() {
        return puffsLeft == VaporizerItem.PUFFS_PER_FLOWER;
    }

    public ItemStack createFlower() {
        return flower.create();
    }
}
