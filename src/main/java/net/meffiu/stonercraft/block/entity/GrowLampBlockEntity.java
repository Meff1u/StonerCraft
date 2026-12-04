package net.meffiu.stonercraft.block.entity;

import net.meffiu.stonercraft.block.ElectricLight;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.power.PowerInput;
import net.meffiu.stonercraft.power.Powered;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/** Keeps a grow lamp or LED panel lit from a redstone signal or from energy piped in by other mods. */
public class GrowLampBlockEntity extends BlockEntity implements Powered {
    private final PowerInput power = new PowerInput(this::setChanged);
    // Not saved: read from the world on the first tick, then kept up to date by neighbour changes
    private @Nullable Boolean redstone;

    public GrowLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROW_LAMP, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrowLampBlockEntity lamp) {
        lamp.update(level, pos, state);
    }

    /** Called when a neighbour changes, so a lever switches the lamp at once, not a tick later. */
    public void setRedstone(boolean redstone) {
        this.redstone = redstone;
        if (level != null) {
            update(level, worldPosition, getBlockState());
        }
    }

    private void update(Level level, BlockPos pos, BlockState state) {
        if (redstone == null) {
            redstone = level.hasNeighborSignal(pos);
        }
        long stored = power.amount();
        boolean lit = power.draw(redstone, ServerConfig.get(level).energyPerTick(((ElectricLight) state.getBlock()).energyPerTick()));
        if (power.amount() != stored) {
            setChanged();
        }
        if (state.getValue(ElectricLight.LIT) != lit) {
            level.setBlock(pos, state.setValue(ElectricLight.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public PowerInput power() {
        return power;
    }

    public EnergyStorage energyStorage() {
        return power.storage();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        power.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power.load(input);
    }
}
