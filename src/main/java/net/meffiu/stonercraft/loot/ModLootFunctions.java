package net.meffiu.stonercraft.loot;

import com.mojang.serialization.MapCodec;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public class ModLootFunctions {
    public static final MapCodec<HempHarvestFunction> HEMP_HARVEST = register("hemp_harvest", HempHarvestFunction.MAP_CODEC);

    private static <T extends LootItemFunction> MapCodec<T> register(String name, MapCodec<T> codec) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, StonerCraft.id(name), codec);
    }

    public static void initialize() {
    }
}
