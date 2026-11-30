package net.meffiu.stonercraft.block.entity;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Lets pipes of other mods fill a grow pot. The water level is the block state; pipes move any
 * amount, so this only keeps what has not added up to a whole level yet.
 */
public class GrowPotBlockEntity extends BlockEntity {
    // A bucket fills the whole pot
    private static final long PER_LEVEL = FluidConstants.BUCKET / GrowPotBlock.MAX_WATER;
    private static final long CAPACITY = PER_LEVEL * GrowPotBlock.MAX_WATER;

    private final WaterInput waterInput = new WaterInput();
    private long partial;

    public GrowPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROW_POT, pos, state);
    }

    /** Water can be piped in, never out. */
    public Storage<FluidVariant> waterInput() {
        return waterInput;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("partial_water", partial);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        partial = input.getLongOr("partial_water", 0L);
    }

    private class WaterInput extends SnapshotParticipant<Long> implements InsertionOnlyStorage<FluidVariant> {
        // Inserted by the open transaction, applied to the block only when it commits
        private long pending;

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            long stored = getBlockState().getValue(GrowPotBlock.WATER) * PER_LEVEL + partial + pending;
            long inserted = Math.min(maxAmount, CAPACITY - stored);
            if (!resource.isOf(Fluids.WATER) || inserted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            pending += inserted;
            return inserted;
        }

        @Override
        protected Long createSnapshot() {
            return pending;
        }

        @Override
        protected void readSnapshot(Long snapshot) {
            pending = snapshot;
        }

        @Override
        protected void onFinalCommit() {
            int water = getBlockState().getValue(GrowPotBlock.WATER);
            long total = partial + pending;
            pending = 0;
            partial = total % PER_LEVEL;
            setChanged();
            int newWater = (int) Math.min(GrowPotBlock.MAX_WATER, water + total / PER_LEVEL);
            if (newWater != water && level != null) {
                level.setBlockAndUpdate(worldPosition, getBlockState().setValue(GrowPotBlock.WATER, newWater));
            }
        }
    }
}
