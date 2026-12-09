package net.meffiu.stonercraft.client.item;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.client.animation.ModPlayerAnimations;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Item model property stonercraft:lighter: 0 shut, 1 lid open, 2 burning, from what the holder's other hand is
 * lighting (see ModPlayerAnimations#lighterPhase). Client-side only, so the lid never touches the saved item.
 */
public record LighterProperty() implements RangeSelectItemModelProperty {
    public static final MapCodec<LighterProperty> MAP_CODEC = MapCodec.unit(new LighterProperty());
    private static boolean registered;

    /** Called by the client initializer and the datagen, which needs the codec to write item models. */
    public static void register() {
        if (!registered) {
            Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, StonerCraft.id("lighter"), MAP_CODEC);
            registered = true;
        }
    }

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        if (level == null || !(owner instanceof LivingEntity living)) {
            return ModPlayerAnimations.LIGHTER_SHUT;
        }
        return ModPlayerAnimations.lighterPhase(living, level.getGameTime());
    }

    @Override
    public MapCodec<LighterProperty> type() {
        return MAP_CODEC;
    }
}
