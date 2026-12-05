package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meffiu.stonercraft.block.entity.BongBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * The flower packed in a bong's bowl and how many hits it still gives, on the placed bong and the
 * carried one alike. The template keeps every component of the dried flower, so a hit reads them as usual.
 */
public record BongLoad(ItemStackTemplate flower, int hitsLeft) {
    public static final Codec<BongLoad> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStackTemplate.CODEC.fieldOf("flower").forGetter(BongLoad::flower),
            ExtraCodecs.POSITIVE_INT.fieldOf("hits_left").forGetter(BongLoad::hitsLeft)
    ).apply(instance, BongLoad::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, BongLoad> STREAM_CODEC = StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC, BongLoad::flower,
            ByteBufCodecs.VAR_INT, BongLoad::hitsLeft,
            BongLoad::new
    );

    public static BongLoad fresh(ItemStack flower) {
        return new BongLoad(ItemStackTemplate.fromNonEmptyStack(flower, 1), BongBlockEntity.HITS_PER_FLOWER);
    }

    /** Only a flower nobody has smoked yet can be taken back out. */
    public boolean isUntouched() {
        return hitsLeft == BongBlockEntity.HITS_PER_FLOWER;
    }

    public ItemStack createFlower() {
        return flower.create();
    }
}
