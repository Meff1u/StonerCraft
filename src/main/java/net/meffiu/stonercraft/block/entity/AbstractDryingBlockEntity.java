package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import java.util.Arrays;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A block that processes flowers in slots, one flower each. By default fresh flowers dry after
 * {@link #dryingTime()} ticks; a finished one stays until it is taken. A pause never loses progress.
 */
public abstract class AbstractDryingBlockEntity extends BlockEntity implements Clearable {
    // The client learns the progress in this many steps per flower, enough for a gradual colour change
    private static final int SYNC_STEPS = 16;

    private static final Logger LOGGER = LogUtils.getLogger();

    protected final NonNullList<ItemStack> items;
    private final int[] dryingProgress;

    protected AbstractDryingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slots, ItemStack.EMPTY);
        this.dryingProgress = new int[slots];
    }

    /** Ticks a fresh flower needs to dry, before the server's processing time multiplier. */
    public abstract int dryingTime();

    /** Whether something outside currently stops the drying. */
    public abstract boolean isDryingPaused();

    /** Whether the stack is a fresh flower. */
    public static boolean canDry(ItemStack stack) {
        return stack.is(ModItems.HEMP_FLOWER);
    }

    /** Whether this block still has work to do on the stack. */
    public boolean canProcess(ItemStack stack) {
        return canDry(stack);
    }

    /** Ticks needed to finish a stack that {@link #canProcess} accepts, before the server's processing time multiplier. */
    protected int baseProcessingTime(ItemStack stack) {
        return dryingTime();
    }

    /** Ticks needed to finish a stack that {@link #canProcess} accepts. */
    public final int processingTime(ItemStack stack) {
        return ServerConfig.get(level).processingTicks(baseProcessingTime(stack));
    }

    protected ItemStack finish(ItemStack stack) {
        // transmuteCopy keeps data components, so strain and quality carry over to the dried flower
        return stack.transmuteCopy(ModItems.DRIED_HEMP_FLOWER);
    }

    /** Advances every unfinished flower by one tick. */
    protected void dryOneTick(Level level, BlockPos pos, BlockState state) {
        boolean finished = false;
        boolean stepReached = false;
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (!canProcess(stack)) {
                continue;
            }
            int time = processingTime(stack);
            int progress = ++dryingProgress[slot];
            if (progress >= time) {
                items.set(slot, finish(stack));
                dryingProgress[slot] = 0;
                finished = true;
            } else if (progress % Math.max(1, time / SYNC_STEPS) == 0) {
                stepReached = true;
            }
        }

        if (finished || stepReached) {
            markUpdated();
        } else {
            setChanged(level, pos, state);
        }
        if (finished) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        }
    }

    /** Progress of the flower in the slot, from 0 to its {@link #processingTime}. On the client it lags behind by up to one sync step. */
    public int getDryingProgress(int slot) {
        return dryingProgress[slot];
    }

    /** Percent of the unfinished flower closest to being done. */
    public int getBestDryingPercent() {
        int best = 0;
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (canProcess(stack)) {
                best = Math.max(best, Math.min(100, dryingProgress[slot] * 100 / processingTime(stack)));
            }
        }
        return best;
    }

    /** Puts one flower from the stack in the first free slot. Returns false when every slot is taken. */
    public boolean addFlower(@Nullable LivingEntity source, ItemStack stack) {
        for (int slot = 0; slot < items.size(); slot++) {
            if (items.get(slot).isEmpty()) {
                items.set(slot, stack.consumeAndReturn(1, source));
                dryingProgress[slot] = 0;
                markUpdated();
                if (level != null) {
                    level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(source, getBlockState()));
                }
                return true;
            }
        }
        return false;
    }

    /** Takes one flower out: a finished one if there is any, otherwise the one in the last filled slot. */
    public ItemStack takeFlower(@Nullable LivingEntity source) {
        int slot = findDriedSlot();
        if (slot < 0) {
            slot = findLastFilledSlot();
        }
        if (slot < 0) {
            return ItemStack.EMPTY;
        }

        ItemStack taken = items.get(slot);
        items.set(slot, ItemStack.EMPTY);
        resetProgress(slot);
        markUpdated();
        if (level != null) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(source, getBlockState()));
        }
        return taken;
    }

    public boolean hasFreeSlot() {
        return items.stream().anyMatch(ItemStack::isEmpty);
    }

    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    public boolean hasDriedFlowers() {
        return findDriedSlot() >= 0;
    }

    protected void resetProgress(int slot) {
        dryingProgress[slot] = 0;
    }

    public boolean hasDryingFlowers() {
        return items.stream().anyMatch(this::canProcess);
    }

    private int findDriedSlot() {
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty() && !canProcess(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private int findLastFilledSlot() {
        for (int slot = items.size() - 1; slot >= 0; slot--) {
            if (!items.get(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    protected void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        Arrays.fill(dryingProgress, 0);
        input.getIntArray("drying_progress").ifPresent(progress ->
                System.arraycopy(progress, 0, dryingProgress, 0, Math.min(dryingProgress.length, progress.length)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items, true);
        output.putIntArray("drying_progress", dryingProgress);
    }

    // The client gets the items and the drying progress; the progress is resent every sync step
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            ContainerHelper.saveAllItems(output, items, true);
            output.putIntArray("drying_progress", dryingProgress);
            return output.buildResult();
        }
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, items);
        }
    }
}
