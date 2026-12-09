package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Milk and up to four identical dried flowers cooking into as many hemp butter. Two slots: one for the
 * milk bucket (the empty bucket stays there) and one for the flowers, which turn into the butter.
 */
public class CookingPotBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int CAPACITY = 4;
    public static final int COOKING_TIME = 2400;
    private static final int BUCKET_SLOT = 0;
    private static final int LOAD_SLOT = 1;
    // The client learns the progress in this many steps, for Jade
    private static final int SYNC_STEPS = 20;
    private static final int[] SLOTS = {BUCKET_SLOT, LOAD_SLOT};

    private static final Logger LOGGER = LogUtils.getLogger();

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS.length, ItemStack.EMPTY);
    private boolean milk;
    private int progress;
    // Flowers the progress belongs to; a different count means a new batch
    private int batchSize;

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOKING_POT, pos, state);
    }

    public boolean hasMilk() {
        return milk;
    }

    /** The dried flowers, or the butter once they are cooked. */
    public ItemStack getLoad() {
        return items.get(LOAD_SLOT);
    }

    public boolean isDone() {
        return getLoad().is(ModItems.HEMP_BUTTER);
    }

    /** Ticks a batch needs, with the server's processing time multiplier. */
    public int cookingTime() {
        return ServerConfig.get(level).processingTicks(COOKING_TIME);
    }

    public int getPercent() {
        return isDone() ? 100 : Math.min(100, progress * 100 / cookingTime());
    }

    public CookingPotBlock.Contents contents() {
        if (isDone()) {
            return CookingPotBlock.Contents.DONE;
        }
        if (!milk) {
            return CookingPotBlock.Contents.EMPTY;
        }
        return getLoad().isEmpty() ? CookingPotBlock.Contents.MILK : CookingPotBlock.Contents.COOKING;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity pot) {
        pot.tick(level, pos, state);
    }

    // The milk bucket is poured here rather than in setItem: pipes may insert it and roll that back
    private void tick(Level level, BlockPos pos, BlockState state) {
        boolean changed = false;
        if (!milk && getLoad().isEmpty() && items.get(BUCKET_SLOT).is(Items.MILK_BUCKET)) {
            items.set(BUCKET_SLOT, new ItemStack(Items.BUCKET));
            milk = true;
            changed = true;
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        // Checked here because hoppers add to the stack in place
        if (getLoad().getCount() != batchSize) {
            batchSize = getLoad().getCount();
            progress = 0;
            changed = true;
        }
        if (contents() == CookingPotBlock.Contents.COOKING && CookingPotBlock.isHeated(level, pos)) {
            int time = cookingTime();
            progress++;
            if (progress >= time) {
                finish(level, pos);
                changed = true;
            } else if (progress % Math.max(1, time / SYNC_STEPS) == 0) {
                changed = true;
            } else {
                setChanged();
            }
        }
        if (changed || state.getValue(CookingPotBlock.CONTENTS) != contents()) {
            markUpdated();
        }
    }

    private void finish(Level level, BlockPos pos) {
        // transmuteCopy keeps the count and the data components, so strain, quality and curing carry over
        items.set(LOAD_SLOT, getLoad().transmuteCopy(ModItems.HEMP_BUTTER));
        milk = false;
        progress = 0;
        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    /** Whether a player may pour milk in: nothing in the pot and no bucket waiting to be poured. */
    public boolean canPourMilk() {
        return !milk && getLoad().isEmpty() && !items.get(BUCKET_SLOT).is(Items.MILK_BUCKET);
    }

    public void pourMilk() {
        milk = true;
        markUpdated();
    }

    public boolean canTakeMilk() {
        return milk && getLoad().isEmpty();
    }

    public void takeMilk() {
        milk = false;
        markUpdated();
    }

    /** Whether one more flower from the stack fits: same components and room left. */
    public boolean accepts(ItemStack stack) {
        ItemStack load = getLoad();
        return load.isEmpty() || load.getCount() < CAPACITY && ItemStack.isSameItemSameComponents(load, stack);
    }

    /** Moves one flower from the stack into the pot, starting the batch over; check {@link #accepts} first. */
    public void addFlower(@Nullable LivingEntity source, ItemStack stack) {
        if (getLoad().isEmpty()) {
            items.set(LOAD_SLOT, stack.consumeAndReturn(1, source));
        } else {
            getLoad().grow(1);
            stack.consume(1, source);
        }
        batchSize = getLoad().getCount();
        progress = 0;
        markUpdated();
    }

    /** Empties the flower slot: the butter, or the unfinished flowers, which costs the milk. */
    public ItemStack takeLoad() {
        ItemStack taken = getLoad();
        items.set(LOAD_SLOT, ItemStack.EMPTY);
        milk = false;
        progress = 0;
        batchSize = 0;
        markUpdated();
        return taken;
    }

    public boolean hasEmptyBucket() {
        return items.get(BUCKET_SLOT).is(Items.BUCKET);
    }

    /** The empty bucket a hopper or pipe left behind, if any. */
    public ItemStack takeEmptyBucket() {
        if (!hasEmptyBucket()) {
            return ItemStack.EMPTY;
        }
        ItemStack bucket = items.get(BUCKET_SLOT);
        items.set(BUCKET_SLOT, ItemStack.EMPTY);
        markUpdated();
        return bucket;
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            BlockState updated = state.setValue(CookingPotBlock.CONTENTS, contents());
            if (updated != state) {
                level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
            }
            level.sendBlockUpdated(worldPosition, state, updated, Block.UPDATE_ALL);
        }
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public int getMaxStackSize() {
        return CAPACITY;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    // The ticker picks up the change; no side effects here, so a rolled back insert leaves nothing behind
    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        milk = false;
        progress = 0;
        batchSize = 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == BUCKET_SLOT) {
            return stack.is(Items.MILK_BUCKET) && items.get(BUCKET_SLOT).isEmpty() && canPourMilk();
        }
        return milk && stack.is(ModItems.DRIED_HEMP_FLOWER) && accepts(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    // The heat source is below, so a vanilla hopper cannot take from the pot; pipes can, from the sides
    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side != Direction.UP && stack.is(slot == BUCKET_SLOT ? Items.BUCKET : ModItems.HEMP_BUTTER);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        milk = input.getBooleanOr("milk", false);
        progress = input.getIntOr("progress", 0);
        batchSize = input.getIntOr("batch_size", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveContents(output);
    }

    private void saveContents(ValueOutput output) {
        ContainerHelper.saveAllItems(output, items, true);
        output.putBoolean("milk", milk);
        output.putInt("progress", progress);
        output.putInt("batch_size", batchSize);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveContents(output);
            return output.buildResult();
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, items);
        }
    }
}
