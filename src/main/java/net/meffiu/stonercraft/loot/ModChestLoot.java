package net.meffiu.stonercraft.loot;

import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Adds fertilizers to vanilla chests as an extra pool, so they can be found but are mostly crafted:
 * village houses (farmers), shipwreck supplies (grow, made from kelp), jungle temples (bloom).
 */
public class ModChestLoot {
    private static final Set<ResourceKey<LootTable>> VILLAGE_HOUSES = Set.of(
            BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
            BuiltInLootTables.VILLAGE_SAVANNA_HOUSE,
            BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
            BuiltInLootTables.VILLAGE_SNOWY_HOUSE,
            BuiltInLootTables.VILLAGE_DESERT_HOUSE);

    private static final float VILLAGE_CHANCE = 0.35f;
    private static final float SHIPWRECK_CHANCE = 0.25f;
    private static final float JUNGLE_TEMPLE_CHANCE = 0.3f;

    public static void initialize() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            // Leave tables replaced by data packs alone
            if (!source.isBuiltin()) {
                return;
            }
            if (VILLAGE_HOUSES.contains(key)) {
                table.withPool(chancePool(VILLAGE_CHANCE)
                        .add(fertilizer(ModItems.GROW_FERTILIZER, 1, 3).setWeight(2))
                        .add(fertilizer(ModItems.BLOOM_FERTILIZER, 1, 3).setWeight(1)));
            } else if (BuiltInLootTables.SHIPWRECK_SUPPLY.equals(key)) {
                table.withPool(chancePool(SHIPWRECK_CHANCE).add(fertilizer(ModItems.GROW_FERTILIZER, 1, 3)));
            } else if (BuiltInLootTables.JUNGLE_TEMPLE.equals(key)) {
                table.withPool(chancePool(JUNGLE_TEMPLE_CHANCE).add(fertilizer(ModItems.BLOOM_FERTILIZER, 2, 4)));
            }
        });
    }

    private static LootPool.Builder chancePool(float chance) {
        return LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(chance));
    }

    private static UniformContainerBase.Builder<?> fertilizer(Item item, int min, int max) {
        return LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)));
    }
}
