package net.meffiu.stonercraft.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * A shapeless recipe whose result inherits genetics, quality and curing from the hemp ingredient.
 * Staying a ShapelessRecipe lets recipe viewers and Cooking for Blockheads read it as one.
 */
public class HempFoodRecipe extends ShapelessRecipe {
    // The parent keeps its copies private, and the codecs need them
    private final ItemStackTemplate result;
    private final List<Ingredient> ingredients;

    private static final MapCodec<HempFoodRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients)
    ).apply(instance, HempFoodRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, HempFoodRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), recipe -> recipe.ingredients,
            HempFoodRecipe::new);

    // getSerializer() is typed to the parent class, so the codecs are widened to it
    public static final RecipeSerializer<ShapelessRecipe> SERIALIZER = new RecipeSerializer<>(
            MAP_CODEC.xmap(recipe -> recipe, recipe -> (HempFoodRecipe) recipe),
            STREAM_CODEC.map(recipe -> recipe, recipe -> (HempFoodRecipe) recipe));

    public HempFoodRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
            ItemStackTemplate result, List<Ingredient> ingredients) {
        super(commonInfo, bookInfo, result, ingredients);
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack food = super.assemble(input);
        for (ItemStack ingredient : input.items()) {
            if (ingredient.get(ModDataComponents.HEMP_STRAIN) != null) {
                copy(ingredient, food, ModDataComponents.HEMP_STRAIN);
                copy(ingredient, food, ModDataComponents.HEMP_FATHER);
                copy(ingredient, food, ModDataComponents.HEMP_QUALITY);
                copy(ingredient, food, ModDataComponents.HEMP_CURED);
                break;
            }
        }
        return food;
    }

    private static <T> void copy(ItemStack from, ItemStack to, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            to.set(type, value);
        }
    }
}
