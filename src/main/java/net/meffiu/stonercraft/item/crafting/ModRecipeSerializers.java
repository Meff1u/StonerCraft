package net.meffiu.stonercraft.item.crafting;

import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModRecipeSerializers {
    public static void initialize() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, StonerCraft.id("hemp_food"), HempFoodRecipe.SERIALIZER);
        // Clients no longer get recipes on their own; recipe viewers need these
        RecipeSynchronization.synchronizeRecipeSerializer(HempFoodRecipe.SERIALIZER);
    }
}
