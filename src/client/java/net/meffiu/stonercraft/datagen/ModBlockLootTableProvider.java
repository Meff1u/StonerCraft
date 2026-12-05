package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.WildHempBlock;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.loot.HempHarvestFunction;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EntryGroup;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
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
        generatePottedWildHemp();
        generateHempPlant();
        dropSelf(ModBlocks.DRYING_RACK);
        ModBlocks.BONGS.forEach(this::generateBong);
        dropSelf(ModBlocks.CURING_JAR);
        dropSelf(ModBlocks.GROW_POT);
        dropSelf(ModBlocks.COOKING_POT);
        ModBlocks.GROW_LAMPS.forEach(this::dropSelf);
        dropSelf(ModBlocks.LED_GROW_PANEL);
        dropSelf(ModBlocks.CHARGER);
        dropSelf(ModBlocks.ELECTRIC_DRYER);
        dropSelf(ModBlocks.CLIMATE_CABINET);
        // Only the lower half, so the box drops once
        add(ModBlocks.GROWBOX, createSinglePropConditionTable(ModBlocks.GROWBOX, GrowboxBlock.HALF, DoubleBlockHalf.LOWER));
    }

    // Shears keep the plant itself, otherwise it gives 1-2 seeds and maybe a flower; every drop keeps the strain
    // A broken bong drops with its water, flower and dirt, like one picked up by hand
    private void generateBong(Block bong) {
        add(bong, LootTable.lootTable().withPool(applyExplosionCondition(bong, LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(bong)
                        .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(ModDataComponents.BONG_WATER)
                                .include(ModDataComponents.BONG_LOAD)
                                .include(ModDataComponents.BONG_RESIDUE)
                                .include(ModDataComponents.BONG_LIT_UNTIL)
                                .include(ModDataComponents.BONG_LAST_HIT))))));
    }

    private void generateWildHemp() {
        LootTable.Builder table = createShearsDispatchTable(ModBlocks.WILD_HEMP, EntryGroup.list(
                countedItem(ModItems.HEMP_SEEDS, 1, 2),
                countedItem(ModItems.HEMP_FLOWER, 0, 1)
        ));
        applyStrain(table, ModBlocks.WILD_HEMP);
        add(ModBlocks.WILD_HEMP, applyExplosionDecay(ModBlocks.WILD_HEMP, table));
    }

    // Like vanilla potted plants: the pot and the plant, which keeps its strain
    private void generatePottedWildHemp() {
        Block block = ModBlocks.POTTED_WILD_HEMP;
        LootPool.Builder plant = applyExplosionCondition(ModBlocks.WILD_HEMP, LootPool.lootPool()
                .add(LootItem.lootTableItem(ModBlocks.WILD_HEMP)));
        applyStrain(plant, block);
        add(block, LootTable.lootTable()
                .withPool(applyExplosionCondition(Blocks.FLOWER_POT, LootPool.lootPool()
                        .add(LootItem.lootTableItem(Blocks.FLOWER_POT))))
                .withPool(plant));
    }

    // A ripe plant gives flowers and new seeds, an unripe one only returns its seed.
    // Only the lower half drops, so a two-block plant is harvested once. The harvest function adds
    // the strain and fertilizer bonuses to the base flower count, sets the quality and the father,
    // and gives more seeds when the plant was pollinated.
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
        LootPool.Builder flowers = LootPool.lootPool()
                .when(isLower)
                .when(isRipe)
                .add(countedItem(ModItems.HEMP_FLOWER, HempHarvestFunction.FLOWERS_MIN, HempHarvestFunction.FLOWERS_MAX)
                        .apply(HempHarvestFunction.harvest(HempHarvestFunction.Part.FLOWERS)));

        LootTable.Builder table = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(isLower)
                        .add(countedItem(ModItems.HEMP_SEEDS, HempHarvestFunction.RIPE_SEEDS_MIN, HempHarvestFunction.RIPE_SEEDS_MAX).when(isRipe)
                                .otherwise(LootItem.lootTableItem(ModItems.HEMP_SEEDS)))
                        .apply(HempHarvestFunction.harvest(HempHarvestFunction.Part.SEEDS)))
                .withPool(flowers);
        applyStrain(table, ModBlocks.HEMP_PLANT);
        add(ModBlocks.HEMP_PLANT, applyExplosionDecay(ModBlocks.HEMP_PLANT, table));
    }

    // Items already default to the default strain, so only the other strains need the component set
    private <T extends FunctionUserBuilder<T>> void applyStrain(T builder, Block block) {
        for (HempStrain strain : HempStrain.values()) {
            if (strain != HempStrain.DEFAULT) {
                builder.apply(SetComponentsFunction.setComponent(ModDataComponents.HEMP_STRAIN, strain).when(hasStrain(block, strain)));
            }
        }
    }

    private LootItemCondition.Builder hasStrain(Block block, HempStrain strain) {
        return MatchBlock.blockMatches(
                blocks,
                block,
                StatePropertiesPredicate.Builder.properties().hasProperty(WildHempBlock.STRAIN, strain)
        );
    }

    private static LootItem.Builder<?> countedItem(Item item, int min, int max) {
        return LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)));
    }
}
