package net.meffiu.stonercraft.client.item;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.base.SimpleEnergyItem;

/** Item model property stonercraft:battery: charge of a battery item from 0 to 1 (the vaporizer's LED). */
public record BatteryProperty() implements RangeSelectItemModelProperty {
    public static final MapCodec<BatteryProperty> MAP_CODEC = MapCodec.unit(new BatteryProperty());
    private static boolean registered;

    /** Called by the client initializer and the datagen, which needs the codec to write item models. */
    public static void register() {
        if (!registered) {
            Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, StonerCraft.id("battery"), MAP_CODEC);
            registered = true;
        }
    }

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        if (stack.getItem() instanceof SimpleEnergyItem battery) {
            long capacity = battery.getEnergyCapacity(stack);
            return capacity > 0 ? (float) battery.getStoredEnergy(stack) / capacity : 0.0f;
        }
        return 0.0f;
    }

    @Override
    public MapCodec<BatteryProperty> type() {
        return MAP_CODEC;
    }
}
