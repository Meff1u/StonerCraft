package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {
    public ModBlockLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        // Shears keep the plant itself (for replanting), otherwise it gives 1-3 flowers
        LootPoolEntryContainer.Builder<?> flowers = applyExplosionDecay(
                ModBlocks.WILD_HEMP,
                LootItem.lootTableItem(ModItems.HEMP_FLOWER).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
        );
        add(ModBlocks.WILD_HEMP, createShearsDispatchTable(ModBlocks.WILD_HEMP, flowers));
    }
}
