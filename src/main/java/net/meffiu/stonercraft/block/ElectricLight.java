package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.GrowLampBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/** A lamp or panel that is lit by redstone or energy, through a {@link GrowLampBlockEntity}. */
public interface ElectricLight extends EntityBlock {
    BooleanProperty LIT = BlockStateProperties.LIT;
    int LIGHT = 15;

    /** E used per tick when running without a redstone signal. */
    long energyPerTick();

    @Override
    default BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowLampBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    default <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!(level instanceof ServerLevel) || type != ModBlockEntities.GROW_LAMP) {
            return null;
        }
        BlockEntityTicker<GrowLampBlockEntity> ticker = GrowLampBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticker;
    }

    static void updateRedstone(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }
        // Lamps placed before energy existed get their block entity created here by the server
        if (level.getBlockEntity(pos) instanceof GrowLampBlockEntity light) {
            light.setRedstone(level.hasNeighborSignal(pos));
        } else if (state.getValue(LIT) != level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.cycle(LIT), Block.UPDATE_CLIENTS);
        }
    }

    /** Energy cables and machines also hold a light, as they rarely have a full centre face. */
    static boolean isHeldByEnergy(LevelReader level, BlockPos pos, Direction toSupport) {
        BlockPos supportPos = pos.relative(toSupport);
        return level instanceof Level world
                && !(world.getBlockState(supportPos).getBlock() instanceof ElectricLight)
                && EnergyStorage.SIDED.find(world, supportPos, toSupport.getOpposite()) != null;
    }
}
