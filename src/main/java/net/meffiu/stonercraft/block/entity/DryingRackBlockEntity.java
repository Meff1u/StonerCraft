package net.meffiu.stonercraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Up to four flowers hanging on a drying rack. Rain or snow on an open-sky rack pauses drying.
 */
public class DryingRackBlockEntity extends AbstractDryingBlockEntity {
    public static final int SLOTS = 4;
    // One Minecraft day
    public static final int DRYING_TIME = 24000;

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRYING_RACK, pos, state, SLOTS);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (rack.hasDryingFlowers() && !rack.isDryingPaused()) {
            rack.dryOneTick(level, pos, state);
        }
    }

    @Override
    public int dryingTime() {
        return DRYING_TIME;
    }

    /** Rain or snow falling on the rack stops the drying. */
    @Override
    public boolean isDryingPaused() {
        return level != null && level.precipitationAt(worldPosition.above()) != Biome.Precipitation.NONE;
    }
}
