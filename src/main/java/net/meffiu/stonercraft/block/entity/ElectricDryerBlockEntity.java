package net.meffiu.stonercraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Eight flowers drying three times as fast as on the rack, while powered. */
public class ElectricDryerBlockEntity extends AbstractElectricDryingBlockEntity {
    public static final int SLOTS = 8;
    public static final int DRYING_TIME = 8000;
    public static final int ENERGY_PER_TICK = 4;

    public ElectricDryerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_DRYER, pos, state, SLOTS, ENERGY_PER_TICK);
    }

    @Override
    public int dryingTime() {
        return DRYING_TIME;
    }
}
