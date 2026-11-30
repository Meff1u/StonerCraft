package net.meffiu.stonercraft.client.compat.jei;

import java.util.List;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * One way of turning items into others: a block or tool doing it (may be empty), inputs and outputs,
 * each slot a list of alternatives, plus notes under the arrow row. Slots with the same number of
 * alternatives cycle together, so the strain of the input always matches the output.
 */
public record ProcessRecipe(
        List<ItemStack> stations,
        List<List<ItemStack>> inputs,
        List<List<ItemStack>> outputs,
        List<Component> notes,
        Function<ItemStack, List<Component>> outputTooltip
) {
    public ProcessRecipe(List<ItemStack> stations, List<List<ItemStack>> inputs, List<List<ItemStack>> outputs, List<Component> notes) {
        this(stations, inputs, outputs, notes, stack -> List.of());
    }
}
