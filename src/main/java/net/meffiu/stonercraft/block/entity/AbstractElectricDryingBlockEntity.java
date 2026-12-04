package net.meffiu.stonercraft.block.entity;

import java.util.stream.IntStream;
import net.meffiu.stonercraft.block.AbstractElectricDryingBlock;
import net.meffiu.stonercraft.config.ServerConfig;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * A powered drying cabinet. It is a container with one flower per slot, so hoppers and pipes of other
 * mods can feed it and take the finished flowers.
 */
public abstract class AbstractElectricDryingBlockEntity extends AbstractDryingBlockEntity implements Powered, WorldlyContainer {
    private final int[] allSlots;
    // For the whole chamber, and only while something is being processed
    private final int energyPerTick;
    private final PowerInput power = new PowerInput(this::setChanged);
    // Not saved: read from the world on the first tick, then kept up to date by neighbour changes
    private @Nullable Boolean redstone;

    protected AbstractElectricDryingBlockEntity(
            BlockEntityType<?> type, BlockPos pos, BlockState state, int slots, int energyPerTick) {
        super(type, pos, state, slots);
        this.allSlots = IntStream.range(0, slots).toArray();
        this.energyPerTick = energyPerTick;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractElectricDryingBlockEntity dryer) {
        dryer.tick(level, pos);
    }

    private void tick(Level level, BlockPos pos) {
        if (redstone == null) {
            redstone = level.hasNeighborSignal(pos);
        }
        long stored = power.amount();
        boolean running = false;
        if (hasDryingFlowers()) {
            running = power.draw(redstone, ServerConfig.get(level).energyPerTick(energyPerTick));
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
        int perFillLevel = items.size() / AbstractElectricDryingBlock.MAX_FILL;
        BlockState state = getBlockState()
                .setValue(AbstractElectricDryingBlock.POWERED, power.source() != PowerSource.NONE)
                .setValue(AbstractElectricDryingBlock.FILL, (flowers + perFillLevel - 1) / perFillLevel)
                .setValue(AbstractElectricDryingBlock.DONE, flowers > 0 && !hasDryingFlowers());
        if (state != getBlockState()) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    /** Called when a neighbour changes, so a lever takes effect at once. */
    public void setRedstone(boolean redstone) {
        this.redstone = redstone;
    }

    /** Only a lack of power stops it; read from the block state, which the client knows too. */
    @Override
    public boolean isDryingPaused() {
        return !getBlockState().getValue(AbstractElectricDryingBlock.POWERED);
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
        return items.size();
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
        return canProcess(stack) && items.get(slot).isEmpty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && !canProcess(stack);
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
