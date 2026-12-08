package net.meffiu.stonercraft.item;

import java.util.List;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.EnergyStorage;

public class ModCreativeTabs {
    public static final String STONERCRAFT_TAB_TITLE = "itemGroup.stonercraft";

    public static final ResourceKey<CreativeModeTab> STONERCRAFT_TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, StonerCraft.id("stonercraft"));

    // The order vanilla's creative menu lists colours in
    private static final List<DyeColor> DYED_BONG_ORDER = List.of(
            DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK,
            DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
            DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
            DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);

    public static final CreativeModeTab STONERCRAFT_TAB = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModItems.HEMP_FLOWER))
            .title(Component.translatable(STONERCRAFT_TAB_TITLE))
            .displayItems((parameters, output) -> {
                acceptStrains(output, ModBlocks.WILD_HEMP.asItem());
                acceptStrains(output, ModItems.HEMP_SEEDS);
                acceptHybridSeeds(output);
                acceptStrains(output, ModItems.HEMP_POLLEN);
                output.accept(ModItems.HEMP_FLOWER);
                output.accept(ModItems.DRIED_HEMP_FLOWER);
                output.accept(ModItems.GROW_FERTILIZER);
                output.accept(ModItems.BLOOM_FERTILIZER);
                ModBlocks.GROW_LAMPS.forEach(output::accept);
                output.accept(ModBlocks.LED_GROW_PANEL);
                output.accept(ModBlocks.GROWBOX);
                output.accept(ModBlocks.GROW_POT);
                output.accept(ModItems.WATERING_CAN);
                output.accept(ModBlocks.DRYING_RACK);
                output.accept(ModBlocks.ELECTRIC_DRYER);
                output.accept(ModBlocks.CURING_JAR);
                output.accept(ModBlocks.CLIMATE_CABINET);
                output.accept(ModBlocks.COOKING_POT);
                output.accept(ModItems.HEMP_BUTTER);
                output.accept(ModItems.HEMP_COOKIE);
                output.accept(ModItems.HEMP_BROWNIE);
                output.accept(ModItems.ROLLING_PAPER);
                output.accept(ModItems.JOINT);
                output.accept(ModItems.LIT_JOINT);
                output.accept(ModItems.LIGHTER);
                output.accept(ModBlocks.BONG);
                output.accept(ModItems.VAPORIZER);
                output.accept(chargedVaporizer());
                output.accept(ModBlocks.CHARGER);
                // Last, so 16 colours do not push the rest of the tab apart
                DYED_BONG_ORDER.forEach(color -> output.accept(ModBlocks.DYED_BONGS.pick(color)));
            })
            .build();

    private static void acceptStrains(CreativeModeTab.Output output, Item item) {
        for (HempStrain strain : HempStrain.values()) {
            ItemStack stack = new ItemStack(item);
            stack.set(ModDataComponents.HEMP_STRAIN, strain);
            output.accept(stack);
        }
    }

    // Every mother with every other father: 12 hybrids, for testing and for builders
    private static void acceptHybridSeeds(CreativeModeTab.Output output) {
        for (HempStrain mother : HempStrain.values()) {
            for (HempStrain father : HempStrain.values()) {
                if (father != mother) {
                    ItemStack stack = new ItemStack(ModItems.HEMP_SEEDS);
                    stack.set(ModDataComponents.HEMP_STRAIN, mother);
                    stack.set(ModDataComponents.HEMP_FATHER, father);
                    output.accept(stack);
                }
            }
        }
    }

    private static ItemStack chargedVaporizer() {
        ItemStack stack = new ItemStack(ModItems.VAPORIZER);
        stack.set(EnergyStorage.ENERGY_COMPONENT, VaporizerItem.CAPACITY);
        return stack;
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, STONERCRAFT_TAB_KEY, STONERCRAFT_TAB);
    }
}
