package net.meffiu.stonercraft.client.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.LedGrowPanelBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.meffiu.stonercraft.block.entity.CookingPotBlockEntity;
import net.meffiu.stonercraft.block.entity.CuringJarBlockEntity;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.meffiu.stonercraft.block.entity.ElectricDryerBlockEntity;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.effect.Edibles;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempCured;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.LighterItem;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.meffiu.stonercraft.item.WateringCanItem;
import net.meffiu.stonercraft.loot.HempHarvestFunction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** Optional JEI plugin, loaded through the {@code jei_mod_plugin} entrypoint only when JEI is installed. */
public class StonerCraftJeiPlugin implements IModPlugin {
    private static final Identifier UID = StonerCraft.id("jei");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    // Seeds, wild hemp and pollen are listed per strain as in the creative tab; flowers and joints stay one entry
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerFromDataComponentTypes(ModBlocks.WILD_HEMP.asItem(), ModDataComponents.HEMP_STRAIN);
        registration.registerFromDataComponentTypes(ModItems.HEMP_POLLEN, ModDataComponents.HEMP_STRAIN);
        registration.registerFromDataComponentTypes(ModItems.HEMP_SEEDS, ModDataComponents.HEMP_STRAIN, ModDataComponents.HEMP_FATHER);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        for (Category category : Category.values()) {
            registration.addRecipeCategories(new ProcessCategory(category.type, Component.translatable(category.titleKey),
                    gui.createDrawableItemLike(category.icon), category.recipes.get()));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (Category category : Category.values()) {
            registration.addRecipes(category.type, category.recipes.get());
        }
        registration.addItemStackInfo(strains(ModBlocks.WILD_HEMP.asItem(), UnaryOperator.identity()),
                Component.translatable(JeiTexts.INFO_WILD_HEMP));
        registration.addIngredientInfo(ModItems.GROW_FERTILIZER,
                Component.translatable(JeiTexts.INFO_GROW_FERTILIZER, Fertilizer.BONUS_FLOWERS));
        registration.addIngredientInfo(ModItems.BLOOM_FERTILIZER,
                Component.translatable(JeiTexts.INFO_BLOOM_FERTILIZER, Fertilizer.BONUS_FLOWERS));
        registration.addIngredientInfo(ModItems.WATERING_CAN,
                Component.translatable(JeiTexts.INFO_WATERING_CAN, WateringCanItem.CAPACITY));
        registration.addIngredientInfo(ModItems.LIGHTER, Component.translatable(JeiTexts.INFO_LIGHTER, LighterItem.MAX_FUEL));
        registration.addItemStackInfo(ModBlocks.GROW_LAMPS.stream().map(ItemStack::new).toList(),
                Component.translatable(JeiTexts.INFO_GROW_LAMP));
        registration.addIngredientInfo(ModBlocks.LED_GROW_PANEL, Component.translatable(JeiTexts.INFO_LED_GROW_PANEL,
                LedGrowPanelBlock.WIDTH, LedGrowPanelBlock.WIDTH, LedGrowPanelBlock.HEIGHT,
                ServerConfig.displayed().energyPerTick(LedGrowPanelBlock.ENERGY_PER_TICK)));
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.HEMP_COOKIE), new ItemStack(ModItems.HEMP_BROWNIE)),
                Component.translatable(JeiTexts.INFO_EDIBLES, JeiTexts.duration(Edibles.ONSET_TICKS),
                        Edibles.Kind.BROWNIE.points()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Category category : Category.values()) {
            registration.addCraftingStation(category.type, category.stations);
        }
    }

    private enum Category {
        DRYING("drying", JeiTexts.DRYING, ModBlocks.DRYING_RACK, Category::drying,
                ModBlocks.DRYING_RACK, ModBlocks.ELECTRIC_DRYER),
        CURING("curing", JeiTexts.CURING, ModBlocks.CURING_JAR, Category::curing,
                ModBlocks.CURING_JAR, ModBlocks.CLIMATE_CABINET),
        COOKING("cooking", JeiTexts.COOKING, ModBlocks.COOKING_POT, Category::cooking,
                ModBlocks.COOKING_POT),
        GROWING("growing", JeiTexts.GROWING, ModBlocks.GROWBOX, Category::growing,
                Items.FARMLAND, ModBlocks.GROW_POT, ModBlocks.GROWBOX),
        ROLLING("rolling", JeiTexts.ROLLING, ModItems.ROLLING_PAPER, Category::rolling,
                ModItems.ROLLING_PAPER),
        POLLEN("pollen", JeiTexts.POLLEN, ModItems.HEMP_POLLEN, Category::pollen,
                Items.BRUSH);

        private final IRecipeType<ProcessRecipe> type;
        private final String titleKey;
        private final ItemLike icon;
        private final Supplier<List<ProcessRecipe>> recipes;
        private final ItemLike[] stations;

        Category(String name, String titleKey, ItemLike icon, Supplier<List<ProcessRecipe>> recipes, ItemLike... stations) {
            this.type = IRecipeType.create(StonerCraft.id(name), ProcessRecipe.class);
            this.titleKey = titleKey;
            this.icon = icon;
            this.recipes = recipes;
            this.stations = stations;
        }

        private static List<ProcessRecipe> drying() {
            List<ItemStack> fresh = strains(ModItems.HEMP_FLOWER, UnaryOperator.identity());
            List<ItemStack> dried = strains(ModItems.DRIED_HEMP_FLOWER, UnaryOperator.identity());
            return List.of(
                    new ProcessRecipe(stack(ModBlocks.DRYING_RACK), List.of(fresh), List.of(dried), List.of(
                            JeiTexts.processingTime(DryingRackBlockEntity.DRYING_TIME),
                            JeiTexts.energy(0),
                            fixed(Component.translatable(JeiTexts.PAUSES_IN_RAIN)))),
                    new ProcessRecipe(stack(ModBlocks.ELECTRIC_DRYER), List.of(fresh), List.of(dried), List.of(
                            JeiTexts.processingTime(ElectricDryerBlockEntity.DRYING_TIME),
                            JeiTexts.energy(ElectricDryerBlockEntity.ENERGY_PER_TICK))));
        }

        private static List<ProcessRecipe> curing() {
            List<ItemStack> fresh = strains(ModItems.HEMP_FLOWER, UnaryOperator.identity());
            List<ItemStack> dried = strains(ModItems.DRIED_HEMP_FLOWER, UnaryOperator.identity());
            List<ItemStack> cured = strains(ModItems.DRIED_HEMP_FLOWER, Category::cured);
            Supplier<Component> effect = fixed(Component.translatable(JeiTexts.CURED_EFFECT));
            return List.of(
                    new ProcessRecipe(stack(ModBlocks.CURING_JAR), List.of(dried), List.of(cured), List.of(
                            JeiTexts.processingTime(CuringJarBlockEntity.CURING_TIME),
                            JeiTexts.energy(0),
                            effect)),
                    new ProcessRecipe(stack(ModBlocks.CLIMATE_CABINET), List.of(dried), List.of(cured), List.of(
                            JeiTexts.processingTime(ClimateCabinetBlockEntity.CURING_TIME),
                            JeiTexts.energy(ClimateCabinetBlockEntity.ENERGY_PER_TICK),
                            effect)),
                    new ProcessRecipe(stack(ModBlocks.CLIMATE_CABINET), List.of(fresh), List.of(cured), List.of(
                            fixed(Component.translatable(JeiTexts.DRIES_AND_CURES)),
                            JeiTexts.processingTime(ClimateCabinetBlockEntity.DRYING_TIME),
                            JeiTexts.energy(ClimateCabinetBlockEntity.ENERGY_PER_TICK),
                            effect)));
        }

        private static List<ProcessRecipe> cooking() {
            return List.of(new ProcessRecipe(stack(ModBlocks.COOKING_POT),
                    List.of(stack(Items.MILK_BUCKET), strains(ModItems.DRIED_HEMP_FLOWER, UnaryOperator.identity())),
                    List.of(strains(ModItems.HEMP_BUTTER, UnaryOperator.identity())),
                    List.of(JeiTexts.processingTime(CookingPotBlockEntity.COOKING_TIME),
                            fixed(Component.translatable(JeiTexts.COOKING_BATCH, CookingPotBlockEntity.CAPACITY)),
                            fixed(Component.translatable(JeiTexts.NEEDS_HEAT)),
                            fixed(Component.translatable(JeiTexts.CARRIES_TO_BUTTER)))));
        }

        private static List<ProcessRecipe> growing() {
            return List.of(
                    growing(stack(Items.FARMLAND), HempQuality.MEDIUM, 0,
                            fixed(Component.translatable(JeiTexts.FARMLAND))),
                    growing(stack(ModBlocks.GROW_POT), HempQuality.HIGH, 0,
                            fixed(Component.translatable(JeiTexts.GROW_POT))),
                    growing(stack(ModBlocks.GROWBOX), HempQuality.HIGH, GrowboxBlockEntity.BONUS_FLOWERS,
                            fixed(Component.translatable(JeiTexts.GROWBOX, GrowboxBlockEntity.BONUS_FLOWERS)),
                            JeiTexts.energy(GrowboxBlockEntity.ENERGY_PER_TICK),
                            fixed(Component.translatable(JeiTexts.GROWBOX_SELF_CARE))));
        }

        @SafeVarargs
        private static ProcessRecipe growing(List<ItemStack> station, HempQuality best, int bonusFlowers, Supplier<Component>... notes) {
            List<Supplier<Component>> lines = new ArrayList<>();
            lines.add(fixed(Component.translatable(JeiTexts.BEST_QUALITY, best.displayName())));
            lines.addAll(Arrays.asList(notes));
            return new ProcessRecipe(station,
                    List.of(strains(ModItems.HEMP_SEEDS, UnaryOperator.identity())),
                    List.of(strains(ModItems.HEMP_FLOWER, stack -> with(stack, ModDataComponents.HEMP_QUALITY, best)),
                            strains(ModItems.HEMP_SEEDS, UnaryOperator.identity())),
                    lines,
                    stack -> List.of(harvestYield(stack, bonusFlowers)));
        }

        // The base loot range plus the bonuses the harvest function adds for this strain and station
        private static Component harvestYield(ItemStack stack, int bonusFlowers) {
            if (stack.is(ModItems.HEMP_SEEDS)) {
                return Component.translatable(JeiTexts.SEEDS, HempHarvestFunction.RIPE_SEEDS_MIN, HempHarvestFunction.RIPE_SEEDS_MAX);
            }
            // Only pure strains are listed here, so their flower bonus is a whole number
            int bonus = Math.round(stack.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT).traits().flowerBonus())
                    + bonusFlowers;
            return Component.translatable(JeiTexts.FLOWERS,
                    Math.max(HempHarvestFunction.MIN_RIPE_FLOWERS, HempHarvestFunction.FLOWERS_MIN + bonus),
                    HempHarvestFunction.FLOWERS_MAX + bonus);
        }

        private static List<ProcessRecipe> rolling() {
            return List.of(new ProcessRecipe(List.of(),
                    List.of(stack(ModItems.ROLLING_PAPER), strains(ModItems.DRIED_HEMP_FLOWER, UnaryOperator.identity())),
                    List.of(strains(ModItems.JOINT, UnaryOperator.identity())),
                    List.of(fixed(Component.translatable(JeiTexts.HOLD_USE, JeiTexts.duration(RollingPaperItem.ROLL_TICKS))),
                            fixed(Component.translatable(JeiTexts.CARRIES_OVER)))));
        }

        // Brushing a flowering plant of each strain, then every pollen on every other mother
        private static List<ProcessRecipe> pollen() {
            List<ProcessRecipe> recipes = new ArrayList<>();
            for (HempStrain strain : HempStrain.values()) {
                recipes.add(new ProcessRecipe(stack(Items.BRUSH),
                        List.of(List.of(strain(ModBlocks.WILD_HEMP.asItem(), strain), strain(ModItems.HEMP_SEEDS, strain))),
                        List.of(List.of(strain(ModItems.HEMP_POLLEN, strain))),
                        List.of(fixed(Component.translatable(JeiTexts.BRUSH)),
                                fixed(Component.translatable(JeiTexts.BRUSH_YIELD, HempPollen.POLLEN_PER_PLANT)))));
            }
            for (HempStrain mother : HempStrain.values()) {
                for (HempStrain father : HempStrain.values()) {
                    if (father == mother) {
                        continue;
                    }
                    ItemStack hybrid = with(strain(ModItems.HEMP_SEEDS, mother), ModDataComponents.HEMP_FATHER, father);
                    recipes.add(new ProcessRecipe(List.of(),
                            List.of(List.of(strain(ModItems.HEMP_POLLEN, father)), List.of(strain(ModItems.HEMP_SEEDS, mother))),
                            List.of(List.of(hybrid)),
                            List.of(fixed(Component.translatable(JeiTexts.CROSS)),
                                    fixed(Component.translatable(JeiTexts.CROSS_YIELD,
                                            HempHarvestFunction.POLLINATED_SEEDS_MIN, HempHarvestFunction.POLLINATED_SEEDS_MAX)))));
                }
            }
            return recipes;
        }

        private static Supplier<Component> fixed(Component text) {
            return () -> text;
        }

        private static ItemStack cured(ItemStack stack) {
            return with(stack, ModDataComponents.HEMP_CURED, HempCured.INSTANCE);
        }
    }

    /** One stack of the item for every strain, in strain order (the order linked slots rely on). */
    private static List<ItemStack> strains(Item item, UnaryOperator<ItemStack> extra) {
        return Arrays.stream(HempStrain.values()).map(strain -> extra.apply(strain(item, strain))).toList();
    }

    private static ItemStack strain(Item item, HempStrain strain) {
        return with(new ItemStack(item), ModDataComponents.HEMP_STRAIN, strain);
    }

    private static <T> ItemStack with(ItemStack stack, DataComponentType<T> type, T value) {
        stack.set(type, value);
        return stack;
    }

    private static List<ItemStack> stack(ItemLike item) {
        return List.of(new ItemStack(item));
    }
}
