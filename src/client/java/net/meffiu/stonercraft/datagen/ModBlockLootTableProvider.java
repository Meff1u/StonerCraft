package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EntryGroup;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {
    public ModBlockLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        generateWildHemp();
        generateHempPlant();
        dropSelf(ModBlocks.DRYING_RACK);
    }

    // Shears keep the plant itself, otherwise it gives 1-2 seeds and maybe a flower
    private void generateWildHemp() {
        LootTable.Builder table = createShearsDispatchTable(ModBlocks.WILD_HEMP, EntryGroup.list(
                countedItem(ModItems.HEMP_SEEDS, 1, 2),
                countedItem(ModItems.HEMP_FLOWER, 0, 1)
        ));
        add(ModBlocks.WILD_HEMP, applyExplosionDecay(ModBlocks.WILD_HEMP, table));
    }

    // A ripe plant gives flowers and new seeds, an unripe one only returns its seed.
    // Only the lower half drops, so a two-block plant is harvested once.
    private void generateHempPlant() {
        LootItemCondition.Builder isLower = MatchBlock.blockMatches(
                blocks,
                ModBlocks.HEMP_PLANT,
                StatePropertiesPredicate.Builder.properties().hasProperty(HempPlantBlock.HALF, DoubleBlockHalf.LOWER)
        );
        LootItemCondition.Builder isRipe = MatchBlock.blockMatches(
                blocks,
                ModBlocks.HEMP_PLANT,
                StatePropertiesPredicate.Builder.properties().hasProperty(HempPlantBlock.AGE, HempGrowthStage.RIPE.age())
        );
        LootTable.Builder table = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(isLower)
                        .add(countedItem(ModItems.HEMP_SEEDS, 1, 2).when(isRipe)
                                .otherwise(LootItem.lootTableItem(ModItems.HEMP_SEEDS))))
                .withPool(LootPool.lootPool()
                        .when(isLower)
                        .when(isRipe)
                        .add(countedItem(ModItems.HEMP_FLOWER, 2, 4)
                                .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                        .include(ModDataComponents.HEMP_QUALITY))));
        add(ModBlocks.HEMP_PLANT, applyExplosionDecay(ModBlocks.HEMP_PLANT, table));
    }

    private static LootItem.Builder<?> countedItem(Item item, int min, int max) {
        return LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)));
    }
}
