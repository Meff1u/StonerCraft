package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import java.util.Arrays;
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
import net.minecraft.world.level.biome.Biome;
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
 * Up to four flowers hanging on a drying rack. Fresh flowers dry after {@link #DRYING_TIME} ticks
 * and then stay on the rack until a player takes them. Rain or snow on an open-sky rack pauses
 * drying without losing progress.
 */
public class DryingRackBlockEntity extends BlockEntity implements Clearable {
    public static final int SLOTS = 4;
    // One Minecraft day
    private static final int DRYING_TIME = 24000;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final int[] dryingProgress = new int[SLOTS];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRYING_RACK, pos, state);
    }

    public static boolean canDry(ItemStack stack) {
        return stack.is(ModItems.HEMP_FLOWER);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (!rack.hasDryingFlowers() || level.precipitationAt(pos.above()) != Biome.Precipitation.NONE) {
            return;
        }

        boolean finished = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = rack.items.get(slot);
            if (canDry(stack) && ++rack.dryingProgress[slot] >= DRYING_TIME) {
                // transmuteCopy keeps data components, so strain and quality carry over to the dried flower
                rack.items.set(slot, stack.transmuteCopy(ModItems.DRIED_HEMP_FLOWER));
                rack.dryingProgress[slot] = 0;
                finished = true;
            }
        }

        if (finished) {
            rack.markUpdated();
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        } else {
            setChanged(level, pos, state);
        }
    }

    /** Hangs one flower from the stack in the first free slot. Returns false when the rack is full. */
    public boolean hangFlower(@Nullable LivingEntity source, ItemStack stack) {
        for (int slot = 0; slot < SLOTS; slot++) {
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

    /** Takes one flower off the rack: a dried one if there is any, otherwise the last hung fresh one. */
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
        dryingProgress[slot] = 0;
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

    private boolean hasDryingFlowers() {
        return items.stream().anyMatch(DryingRackBlockEntity::canDry);
    }

    private int findDriedSlot() {
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty() && !canDry(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private int findLastFilledSlot() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!items.get(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    private void markUpdated() {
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
                System.arraycopy(progress, 0, dryingProgress, 0, Math.min(SLOTS, progress.length)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items, true);
        output.putIntArray("drying_progress", dryingProgress);
    }

    // The client only needs the items to render them, not the drying progress
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            ContainerHelper.saveAllItems(output, items, true);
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
