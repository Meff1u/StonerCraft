package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        ResourceKey<Item> hempSeeds = BuiltInRegistries.ITEM.getResourceKey(ModItems.HEMP_SEEDS).orElseThrow();

        // Same animals as vanilla seeds
        builder(ItemTags.CHICKEN_FOOD).add(hempSeeds);
        builder(ItemTags.PARROT_FOOD).add(hempSeeds);
    }
}
