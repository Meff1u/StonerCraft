package net.meffiu.stonercraft.client.compat.jei;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * One way of turning items into others: a block or tool doing it (may be empty), inputs and outputs,
 * each slot a list of alternatives, plus notes under the arrow row. Slots with the same number of
 * alternatives cycle together, so the strain of the input always matches the output. Notes are built each
 * time the recipe is shown, so times and power follow the config the server sent.
 */
public record ProcessRecipe(
        List<ItemStack> stations,
        List<List<ItemStack>> inputs,
        List<List<ItemStack>> outputs,
        List<Supplier<Component>> liveNotes,
        Function<ItemStack, List<Component>> outputTooltip
) {
    public ProcessRecipe(List<ItemStack> stations, List<List<ItemStack>> inputs, List<List<ItemStack>> outputs, List<Supplier<Component>> notes) {
        this(stations, inputs, outputs, notes, stack -> List.of());
    }

    public List<Component> notes() {
        return liveNotes.stream().map(Supplier::get).toList();
    }
}
