package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
            HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                // Two posts with a string tied between them
                shaped(RecipeCategory.DECORATIONS, ModBlocks.DRYING_RACK)
                        .pattern("SsS")
                        .pattern("S S")
                        .define('S', Items.STICK)
                        .define('s', Items.STRING)
                        .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                        .save(output);

                // A glass chamber and neck with a metal bowl on the side
                shaped(RecipeCategory.DECORATIONS, ModBlocks.BONG)
                        .pattern(" G ")
                        .pattern(" GN")
                        .pattern("GGG")
                        .define('G', Items.GLASS)
                        .define('N', Items.IRON_NUGGET)
                        .unlockedBy(getHasName(ModItems.DRIED_HEMP_FLOWER), has(ModItems.DRIED_HEMP_FLOWER))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.ROLLING_PAPER, 3)
                        .requires(Items.PAPER)
                        .unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
                        .save(output);
            }
        };
    }
}
