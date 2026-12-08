package net.meffiu.stonercraft.datagen;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.crafting.HempFoodRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.data.recipes.TransmuteRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.TransmuteResult;
import net.minecraft.world.level.block.ColorCollection;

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
                // Two drying racks in an iron cabinet with a redstone heater
                shaped(RecipeCategory.REDSTONE, ModBlocks.ELECTRIC_DRYER)
                        .pattern("III")
                        .pattern("D D")
                        .pattern("IRI")
                        .define('I', Items.IRON_INGOT)
                        .define('D', ModBlocks.DRYING_RACK)
                        .define('R', Items.REDSTONE)
                        .unlockedBy(getHasName(ModBlocks.DRYING_RACK), has(ModBlocks.DRYING_RACK))
                        .save(output);

                // The dryer between two jars, with a comparator watching the humidity
                shaped(RecipeCategory.REDSTONE, ModBlocks.CLIMATE_CABINET)
                        .pattern("ICI")
                        .pattern("JDJ")
                        .pattern("III")
                        .define('I', Items.IRON_INGOT)
                        .define('C', Items.COMPARATOR)
                        .define('J', ModBlocks.CURING_JAR)
                        .define('D', ModBlocks.ELECTRIC_DRYER)
                        .unlockedBy(getHasName(ModBlocks.ELECTRIC_DRYER), has(ModBlocks.ELECTRIC_DRYER))
                        .save(output);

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

                // The same shape in stained glass; there is no re-dyeing
                ColorCollection.VALUES.forEach(color ->
                        shaped(RecipeCategory.DECORATIONS, ModBlocks.DYED_BONGS.pick(color))
                                .pattern(" G ")
                                .pattern(" GN")
                                .pattern("GGG")
                                .define('G', Items.STAINED_GLASS.pick(color))
                                .define('N', Items.IRON_NUGGET)
                                .group("dyed_bong")
                                .unlockedBy(getHasName(ModItems.DRIED_HEMP_FLOWER), has(ModItems.DRIED_HEMP_FLOWER))
                                .save(output));

                // A glass jar with a wooden lid
                shaped(RecipeCategory.DECORATIONS, ModBlocks.CURING_JAR)
                        .pattern(" S ")
                        .pattern("G G")
                        .pattern("GGG")
                        .define('S', ItemTags.WOODEN_SLABS)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(ModItems.DRIED_HEMP_FLOWER), has(ModItems.DRIED_HEMP_FLOWER))
                        .save(output);

                // A terracotta pot filled with dirt
                shaped(RecipeCategory.DECORATIONS, ModBlocks.GROW_POT)
                        .pattern("TDT")
                        .pattern(" T ")
                        .define('T', Items.TERRACOTTA)
                        .define('D', Items.DIRT)
                        .unlockedBy(getHasName(ModItems.HEMP_SEEDS), has(ModItems.HEMP_SEEDS))
                        .save(output);

                // A bucket with a spout and a handle
                shaped(RecipeCategory.TOOLS, ModItems.WATERING_CAN)
                        .pattern("NBI")
                        .define('N', Items.IRON_NUGGET)
                        .define('B', Items.BUCKET)
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy(getHasName(ModItems.HEMP_SEEDS), has(ModItems.HEMP_SEEDS))
                        .save(output);

                // An iron pot with two stick handles
                shaped(RecipeCategory.DECORATIONS, ModBlocks.COOKING_POT)
                        .pattern("S S")
                        .pattern("I I")
                        .pattern("III")
                        .define('S', Items.STICK)
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy(getHasName(ModItems.DRIED_HEMP_FLOWER), has(ModItems.DRIED_HEMP_FLOWER))
                        .save(output);

                // Grow lamps: a metal hood over a glowstone bulb behind glass
                shaped(RecipeCategory.DECORATIONS, ModBlocks.COPPER_GROW_LAMP)
                        .pattern("CCC")
                        .pattern(" d ")
                        .pattern(" G ")
                        .define('C', Items.COPPER_INGOT)
                        .define('d', Items.GLOWSTONE_DUST)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, ModBlocks.IRON_GROW_LAMP)
                        .pattern("III")
                        .pattern(" J ")
                        .pattern(" G ")
                        .define('I', Items.IRON_INGOT)
                        .define('J', Items.GLOWSTONE)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(Items.GLOWSTONE), has(Items.GLOWSTONE))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, ModBlocks.GOLDEN_GROW_LAMP)
                        .pattern("AAA")
                        .pattern(" J ")
                        .pattern("GDG")
                        .define('A', Items.GOLD_INGOT)
                        .define('D', Items.DIAMOND)
                        .define('J', Items.GLOWSTONE)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(Items.GLOWSTONE), has(Items.GLOWSTONE))
                        .save(output);

                // The golden lamp rebuilt: driver comparators, an amethyst spectrum filter, a wide glass face
                shaped(RecipeCategory.REDSTONE, ModBlocks.LED_GROW_PANEL)
                        .pattern("IAI")
                        .pattern("CLC")
                        .pattern("GGG")
                        .define('I', Items.IRON_INGOT)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('C', Items.COMPARATOR)
                        .define('L', ModBlocks.GOLDEN_GROW_LAMP)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(ModBlocks.GOLDEN_GROW_LAMP), has(ModBlocks.GOLDEN_GROW_LAMP))
                        .save(output);

                // The top of the ladder: an LED panel over a grow pot, in a glass case on an iron and redstone base
                shaped(RecipeCategory.REDSTONE, ModBlocks.GROWBOX)
                        .pattern("ILI")
                        .pattern("GPG")
                        .pattern("IRI")
                        .define('I', Items.IRON_INGOT)
                        .define('L', ModBlocks.LED_GROW_PANEL)
                        .define('G', Items.GLASS)
                        .define('P', ModBlocks.GROW_POT)
                        .define('R', Items.REDSTONE)
                        .unlockedBy(getHasName(ModBlocks.LED_GROW_PANEL), has(ModBlocks.LED_GROW_PANEL))
                        .save(output);

                // A pen with a copper mouthpiece, a glass window over the chamber and a redstone heater
                shaped(RecipeCategory.TOOLS, ModItems.VAPORIZER)
                        .pattern(" G ")
                        .pattern("CRC")
                        .pattern(" I ")
                        .define('G', Items.GLASS_PANE)
                        .define('C', Items.COPPER_INGOT)
                        .define('R', Items.REDSTONE)
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy(getHasName(ModItems.DRIED_HEMP_FLOWER), has(ModItems.DRIED_HEMP_FLOWER))
                        .save(output);

                // A copper coil on an iron base
                shaped(RecipeCategory.REDSTONE, ModBlocks.CHARGER)
                        .pattern("CRC")
                        .pattern("III")
                        .define('C', Items.COPPER_INGOT)
                        .define('R', Items.REDSTONE)
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);

                // Bone meal with kelp (nitrogen) for vegetation, with charcoal (potash from ash) for flowering
                shapeless(RecipeCategory.MISC, ModItems.GROW_FERTILIZER, 2)
                        .requires(Items.BONE_MEAL)
                        .requires(Items.DRIED_KELP)
                        .unlockedBy(getHasName(ModItems.HEMP_SEEDS), has(ModItems.HEMP_SEEDS))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.BLOOM_FERTILIZER, 2)
                        .requires(Items.BONE_MEAL)
                        .requires(Items.CHARCOAL)
                        .unlockedBy(getHasName(ModItems.HEMP_SEEDS), has(ModItems.HEMP_SEEDS))
                        .save(output);

                // Hemp butter in the dough; the food inherits its strain and quality
                hempFood(ModItems.HEMP_COOKIE, 4,
                        Ingredient.of(ModItems.HEMP_BUTTER), Ingredient.of(Items.WHEAT), Ingredient.of(Items.WHEAT),
                        Ingredient.of(Items.COCOA_BEANS));
                hempFood(ModItems.HEMP_BROWNIE, 2,
                        Ingredient.of(ModItems.HEMP_BUTTER), Ingredient.of(Items.COCOA_BEANS), Ingredient.of(Items.SUGAR),
                        tag(ItemTags.EGGS), Ingredient.of(Items.WHEAT));

                // Flint and steel in an iron case; it comes full of petrol
                shapeless(RecipeCategory.TOOLS, ModItems.LIGHTER)
                        .requires(Items.FLINT_AND_STEEL)
                        .requires(Items.IRON_INGOT, 2)
                        .unlockedBy(getHasName(Items.FLINT_AND_STEEL), has(Items.FLINT_AND_STEEL))
                        .save(output);
                // Blaze powder stands in for petrol: removing the fuel component makes the lighter full again.
                // A full lighter does not match, so no powder is wasted
                TransmuteRecipeBuilder.transmute(RecipeCategory.TOOLS, Ingredient.of(ModItems.LIGHTER),
                                Ingredient.of(Items.BLAZE_POWDER),
                                new TransmuteResult(Optional.of(ModItems.LIGHTER.builtInRegistryHolder()), 1,
                                        DataComponentPatch.builder().remove(ModDataComponents.LIGHTER_FUEL).build()))
                        .unlockedBy(getHasName(ModItems.LIGHTER), has(ModItems.LIGHTER))
                        .save(output, ResourceKey.create(Registries.RECIPE, StonerCraft.id("lighter_refill")));

                shapeless(RecipeCategory.MISC, ModItems.ROLLING_PAPER, 3)
                        .requires(Items.PAPER)
                        .unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
                        .save(output);
            }

            // Vanilla builders only make vanilla recipe classes
            private void hempFood(Item result, int count, Ingredient... ingredients) {
                ResourceKey<Recipe<?>> key =
                        ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(result));
                RecipeUnlockAdvancementBuilder unlock = new RecipeUnlockAdvancementBuilder();
                unlock.unlockedBy(getHasName(ModItems.HEMP_BUTTER), has(ModItems.HEMP_BUTTER));
                HempFoodRecipe recipe = new HempFoodRecipe(
                        RecipeBuilder.createCraftingCommonInfo(true),
                        RecipeBuilder.createCraftingBookInfo(RecipeCategory.FOOD, null),
                        new ItemStackTemplate(result, count),
                        List.of(ingredients));
                output.accept(key, recipe, unlock.build(output, key, RecipeCategory.FOOD));
            }
        };
    }
}
