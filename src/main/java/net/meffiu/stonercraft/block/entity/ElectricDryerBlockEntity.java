package net.meffiu.stonercraft.block.entity;

import java.util.stream.IntStream;
import net.meffiu.stonercraft.block.ElectricDryerBlock;
import net.meffiu.stonercraft.power.PowerInput;
import net.meffiu.stonercraft.power.PowerSource;
import net.meffiu.stonercraft.power.Powered;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Eight flowers drying three times as fast as on the rack, while powered. It is a container with one
 * flower per slot, so hoppers and pipes of other mods can feed it and take the dried flowers.
 */
public class ElectricDryerBlockEntity extends AbstractDryingBlockEntity implements Powered, WorldlyContainer {
    public static final int SLOTS = 8;
    public static final int DRYING_TIME = 8000;
    // For the whole chamber, and only while something is drying
    public static final int ENERGY_PER_TICK = 8;

    private static final int[] ALL_SLOTS = IntStream.range(0, SLOTS).toArray();

    private final PowerInput power = new PowerInput(this::setChanged);
    // Not saved: read from the world on the first tick, then kept up to date by neighbour changes
    private @Nullable Boolean redstone;

    public ElectricDryerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_DRYER, pos, state, SLOTS);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ElectricDryerBlockEntity dryer) {
        dryer.tick(level, pos);
    }

    private void tick(Level level, BlockPos pos) {
        if (redstone == null) {
            redstone = level.hasNeighborSignal(pos);
        }
        long stored = power.amount();
        boolean running = false;
        if (hasDryingFlowers()) {
            running = power.draw(redstone, ENERGY_PER_TICK);
        } else {
            power.standby(redstone);
        }
        if (power.amount() != stored) {
            setChanged();
        }
        refreshState(level, pos);
        if (running) {
            dryOneTick(level, pos, getBlockState());
        }
    }

    // The window and the LED follow the contents, however they got in or out
    private void refreshState(Level level, BlockPos pos) {
        int flowers = (int) items.stream().filter(stack -> !stack.isEmpty()).count();
        BlockState state = getBlockState()
                .setValue(ElectricDryerBlock.POWERED, power.source() != PowerSource.NONE)
                .setValue(ElectricDryerBlock.FILL, (flowers + 1) / 2)
                .setValue(ElectricDryerBlock.DONE, flowers > 0 && !hasDryingFlowers());
        if (state != getBlockState()) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    /** Called when a neighbour changes, so a lever takes effect at once. */
    public void setRedstone(boolean redstone) {
        this.redstone = redstone;
    }

    @Override
    public int dryingTime() {
        return DRYING_TIME;
    }

    /** Only a lack of power stops it; read from the block state, which the client knows too. */
    @Override
    public boolean isDryingPaused() {
        return !getBlockState().getValue(ElectricDryerBlock.POWERED);
    }

    @Override
    public PowerInput power() {
        return power;
    }

    public EnergyStorage energyStorage() {
        return power.storage();
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) {
            resetProgress(slot);
            markUpdated();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        resetProgress(slot);
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        resetProgress(slot);
        markUpdated();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return canDry(stack) && items.get(slot).isEmpty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && !canDry(stack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power.load(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        power.save(output);
    }
}
