package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        ResourceKey<Block> hempPlant = BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.HEMP_PLANT).orElseThrow();

        // Without this, farmland under the plant dries out and turns back into dirt
        builder(BlockTags.MAINTAINS_FARMLAND).add(hempPlant);
        builder(BlockTags.CROPS).add(hempPlant);

        builder(CookingPotBlock.HEAT_SOURCES)
                .forceAddTag(BlockTags.CAMPFIRES)
                .add(BuiltInRegistries.BLOCK.getResourceKey(Blocks.MAGMA_BLOCK).orElseThrow())
                // Cooking for Blockheads ovens have a hob on top; optional, so the tag loads without the mod
                .addOptionalTag(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("cookingforblockheads", "ovens")));
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.COOKING_POT).orElseThrow());

        for (Block lamp : ModBlocks.GROW_LAMPS) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(lamp).orElseThrow());
        }
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.LED_GROW_PANEL).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.GROW_POT).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.CHARGER).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.ELECTRIC_DRYER).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_PICKAXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.GROWBOX).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_AXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.DRYING_RACK).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_AXE).add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.CLIMATE_CABINET).orElseThrow());
    }
}
