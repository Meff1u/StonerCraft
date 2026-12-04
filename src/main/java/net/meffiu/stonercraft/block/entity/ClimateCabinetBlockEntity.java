package net.meffiu.stonercraft.block.entity;

import net.meffiu.stonercraft.item.HempCured;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Sixteen flowers turned into cured ones: fresh in 1.5 days, already dried in one. */
public class ClimateCabinetBlockEntity extends AbstractElectricDryingBlockEntity {
    public static final int SLOTS = 16;
    // The rack and the jar together take three days
    public static final int DRYING_TIME = 36000;
    public static final int CURING_TIME = 24000;
    public static final int ENERGY_PER_TICK = 8;

    public ClimateCabinetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLIMATE_CABINET, pos, state, SLOTS, ENERGY_PER_TICK);
    }

    /** Time for a fresh flower; dried ones take {@link #CURING_TIME}. */
    @Override
    public int dryingTime() {
        return DRYING_TIME;
    }

    @Override
    public boolean canProcess(ItemStack stack) {
        return canDry(stack) || stack.is(ModItems.DRIED_HEMP_FLOWER) && stack.get(ModDataComponents.HEMP_CURED) == null;
    }

    @Override
    protected int baseProcessingTime(ItemStack stack) {
        return canDry(stack) ? DRYING_TIME : CURING_TIME;
    }

    @Override
    protected ItemStack finish(ItemStack stack) {
        ItemStack cured = canDry(stack) ? super.finish(stack) : stack.copy();
        cured.set(ModDataComponents.HEMP_CURED, HempCured.INSTANCE);
        return cured;
    }
}
