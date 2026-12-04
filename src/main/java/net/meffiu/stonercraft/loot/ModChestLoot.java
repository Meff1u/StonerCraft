package net.meffiu.stonercraft.loot;

import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Adds fertilizers to vanilla chests as an extra pool, so they can be found but are mostly crafted:
 * village houses (farmers), shipwreck supplies (grow, made from kelp), jungle temples (bloom).
 * The table below is also exported for the website by datagen.
 */
public class ModChestLoot {
    /** One extra pool: rolled once with the chance, then one entry picked by weight. */
    public record ChestLoot(Set<ResourceKey<LootTable>> tables, float chance, List<Entry> entries) {
    }

    public record Entry(Item item, int min, int max, int weight) {
    }

    public static final List<ChestLoot> CHEST_LOOT = List.of(
            new ChestLoot(Set.of(
                    BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
                    BuiltInLootTables.VILLAGE_SAVANNA_HOUSE,
                    BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
                    BuiltInLootTables.VILLAGE_SNOWY_HOUSE,
                    BuiltInLootTables.VILLAGE_DESERT_HOUSE), 0.35f, List.of(
                    new Entry(ModItems.GROW_FERTILIZER, 1, 3, 2),
                    new Entry(ModItems.BLOOM_FERTILIZER, 1, 3, 1))),
            new ChestLoot(Set.of(BuiltInLootTables.SHIPWRECK_SUPPLY), 0.25f, List.of(
                    new Entry(ModItems.GROW_FERTILIZER, 1, 3, 1))),
            new ChestLoot(Set.of(BuiltInLootTables.JUNGLE_TEMPLE), 0.3f, List.of(
                    new Entry(ModItems.BLOOM_FERTILIZER, 2, 4, 1))));

    public static void initialize() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            // Leave tables replaced by data packs alone
            if (!source.isBuiltin()) {
                return;
            }
            for (ChestLoot loot : CHEST_LOOT) {
                if (loot.tables().contains(key)) {
                    table.withPool(pool(loot));
                }
            }
        });
    }

    private static LootPool.Builder pool(ChestLoot loot) {
        LootPool.Builder pool = LootPool.lootPool()
                .when(ConfigOptionCondition.enabled(ConfigOptionCondition.Option.CHEST_LOOT))
                .when(LootItemRandomChanceCondition.randomChance(loot.chance()));
        for (Entry entry : loot.entries()) {
            pool.add(LootItem.lootTableItem(entry.item())
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(entry.min(), entry.max())))
                    .setWeight(entry.weight()));
        }
        return pool;
    }
}
