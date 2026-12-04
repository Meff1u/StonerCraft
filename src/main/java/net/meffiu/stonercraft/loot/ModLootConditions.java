package net.meffiu.stonercraft.loot;

import com.mojang.serialization.MapCodec;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ModLootConditions {
    public static final MapCodec<ConfigOptionCondition> CONFIG_OPTION = register("config_option", ConfigOptionCondition.MAP_CODEC);

    private static <T extends LootItemCondition> MapCodec<T> register(String name, MapCodec<T> codec) {
        return Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, StonerCraft.id(name), codec);
    }

    public static void initialize() {
    }
}
