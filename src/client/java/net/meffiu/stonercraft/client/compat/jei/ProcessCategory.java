package net.meffiu.stonercraft.client.compat.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;

/**
 * Shared layout of all StonerCraft categories: the station above the arrow,
 * inputs on the left, outputs on the right and the notes below.
 */
public class ProcessCategory implements IRecipeCategory<ProcessRecipe> {
    private static final int WIDTH = 160;
    private static final int SLOT = 18;
    private static final int ARROW_WIDTH = 24;
    private static final int GAP = 4;
    private static final int ROW_Y = 20;
    private static final int NOTES_Y = ROW_Y + SLOT + 4;
    private static final int TEXT_COLOR = 0xFF555555;

    private final IRecipeType<ProcessRecipe> type;
    private final Component title;
    private final IDrawable icon;
    private final int height;

    public ProcessCategory(IRecipeType<ProcessRecipe> type, Component title, IDrawable icon, List<ProcessRecipe> recipes) {
        this.type = type;
        this.title = title;
        this.icon = icon;
        // The height is fixed per category, so it fits the recipe with the most wrapped note lines
        Font font = Minecraft.getInstance().font;
        int lines = recipes.stream()
                .mapToInt(recipe -> recipe.notes().stream().mapToInt(note -> font.split(note, WIDTH).size()).sum())
                .max().orElse(0);
        this.height = NOTES_Y + lines * lineHeight(font);
    }

    @Override
    public IRecipeType<ProcessRecipe> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ProcessRecipe recipe, IFocusGroup focuses) {
        int arrowX = arrowX(recipe);
        if (!recipe.stations().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, arrowX + (ARROW_WIDTH - SLOT) / 2 + 1, 1)
                    .addItemStacks(recipe.stations())
                    .setStandardSlotBackground();
        }

        List<IRecipeSlotBuilder> slots = new ArrayList<>();
        int x = arrowX - GAP - recipe.inputs().size() * SLOT;
        for (List<ItemStack> input : recipe.inputs()) {
            slots.add(slot(builder, RecipeIngredientRole.INPUT, x, input));
            x += SLOT;
        }
        x = arrowX + ARROW_WIDTH + GAP;
        for (List<ItemStack> output : recipe.outputs()) {
            slots.add(slot(builder, RecipeIngredientRole.OUTPUT, x, output)
                    .addRichTooltipCallback((view, tooltip) -> view.getDisplayedItemStack()
                            .ifPresent(stack -> recipe.outputTooltip().apply(stack).forEach(tooltip::add))));
            x += SLOT;
        }
        linkStrainSlots(builder, recipe, slots);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ProcessRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(arrowX(recipe), ROW_Y + 1);
        if (!recipe.notes().isEmpty()) {
            builder.addText(new ArrayList<FormattedText>(recipe.notes()), WIDTH, height - NOTES_Y)
                    .setPosition(0, NOTES_Y)
                    .setColor(TEXT_COLOR)
                    .setTextAlignment(HorizontalAlignment.CENTER);
        }
    }

    private static IRecipeSlotBuilder slot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, List<ItemStack> stacks) {
        return builder.addSlot(role, x + 1, ROW_Y + 1).addItemStacks(stacks).setStandardSlotBackground();
    }

    // Every slot with the most alternatives lists the strains in the same order, so they cycle together
    private static void linkStrainSlots(IRecipeLayoutBuilder builder, ProcessRecipe recipe, List<IRecipeSlotBuilder> slots) {
        List<List<ItemStack>> lists = new ArrayList<>(recipe.inputs());
        lists.addAll(recipe.outputs());
        int most = lists.stream().mapToInt(List::size).max().orElse(0);
        if (most < 2) {
            return;
        }
        List<IRecipeSlotBuilder> linked = new ArrayList<>();
        for (int i = 0; i < lists.size(); i++) {
            if (lists.get(i).size() == most) {
                linked.add(slots.get(i));
            }
        }
        if (linked.size() > 1) {
            builder.createFocusLink(linked);
        }
    }

    // Centres the whole row: inputs, arrow, outputs
    private static int arrowX(ProcessRecipe recipe) {
        int rowWidth = (recipe.inputs().size() + recipe.outputs().size()) * SLOT + 2 * GAP + ARROW_WIDTH;
        return (WIDTH - rowWidth) / 2 + recipe.inputs().size() * SLOT + GAP;
    }

    private static int lineHeight(Font font) {
        return font.lineHeight + 1;
    }
}
