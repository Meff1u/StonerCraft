package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A block a brush can collect hemp pollen from. */
public interface PollenSource {
    /** Translation key of why the block gives no pollen right now, or null when it does. */
    @Nullable String pollenRefusalKey(BlockGetter level, BlockPos pos, BlockState state);

    /** Takes one pollen (only called when {@link #pollenRefusalKey} is null) and returns its strain. */
    HempStrain takePollen(ServerLevel level, BlockPos pos, BlockState state);
}
