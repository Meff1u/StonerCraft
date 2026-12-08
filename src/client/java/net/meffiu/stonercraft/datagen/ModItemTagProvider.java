package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meffiu.stonercraft.block.entity.ChargerBlockEntity;
import net.meffiu.stonercraft.item.HempEdibleItem;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        ResourceKey<Item> hempSeeds = itemKey(ModItems.HEMP_SEEDS);

        // Same animals as vanilla seeds
        builder(ItemTags.CHICKEN_FOOD).add(hempSeeds);
        builder(ItemTags.PARROT_FOOD).add(hempSeeds);

        builder(HempEdibleItem.TAG).add(itemKey(ModItems.HEMP_COOKIE), itemKey(ModItems.HEMP_BROWNIE));

        builder(ChargerBlockEntity.REDSTONE_CHARGEABLE).add(itemKey(ModItems.VAPORIZER));

        builder(JointItem.IGNITERS).add(itemKey(Items.FLINT_AND_STEEL), itemKey(Items.FIRE_CHARGE), itemKey(ModItems.LIGHTER));
    }

    private static ResourceKey<Item> itemKey(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }
}
