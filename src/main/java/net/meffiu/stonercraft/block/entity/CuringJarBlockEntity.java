package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempCured;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * One stack of identical dried flowers curing in a jar. There is no ticker: the start time is
 * compared with the game time, so a jar also cures in an unloaded chunk. Adding flowers starts over.
 */
public class CuringJarBlockEntity extends BlockEntity implements Clearable {
    public static final int CAPACITY = 16;
    // Two Minecraft days
    public static final int CURING_TIME = 48000;

    private static final Logger LOGGER = LogUtils.getLogger();

    private ItemStack load = ItemStack.EMPTY;
    private long startTime;

    public CuringJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURING_JAR, pos, state);
    }

    public ItemStack getLoad() {
        return load;
    }

    public boolean isCured() {
        return !load.isEmpty() && (load.has(ModDataComponents.HEMP_CURED) || getTicksLeft() == 0);
    }

    /** Ticks a batch needs, with the server's processing time multiplier. */
    public int curingTime() {
        return ServerConfig.get(level).processingTicks(CURING_TIME);
    }

    public int getTicksLeft() {
        int time = curingTime();
        if (level == null) {
            return time;
        }
        return (int) Math.clamp(startTime + time - level.getGameTime(), 0L, (long) time);
    }

    public int getPercent() {
        int time = curingTime();
        return isCured() ? 100 : (time - getTicksLeft()) * 100 / time;
    }

    /** 0 for an empty jar, then thirds of the capacity. */
    public int getFillLevel() {
        return (load.getCount() * 3 + CAPACITY - 1) / CAPACITY;
    }

    /** Whether at least one flower from the stack fits: same components and room left. */
    public boolean accepts(ItemStack stack) {
        if (load.isEmpty()) {
            return true;
        }
        // A finished batch must get its component first, so new flowers cannot restart it
        finishCuring();
        return load.getCount() < CAPACITY && ItemStack.isSameItemSameComponents(load, stack);
    }

    /** No room left, and the load is the same flower as the stack. */
    public boolean isFullOf(ItemStack stack) {
        return load.getCount() >= CAPACITY && ItemStack.isSameItemSameComponents(load, stack);
    }

    /** Moves as many flowers as fit out of the stack; check {@link #accepts} first. */
    public void add(@Nullable LivingEntity source, ItemStack stack) {
        int moved = Math.min(stack.getCount(), CAPACITY - load.getCount());
        if (load.isEmpty()) {
            load = stack.copyWithCount(moved);
        } else {
            load.grow(moved);
        }
        stack.consume(moved, source);
        startTime = level != null ? level.getGameTime() : 0L;
        markUpdated();
    }

    /** Gives the load its cured component once the time is up. */
    public void finishCuring() {
        if (isCured() && !load.has(ModDataComponents.HEMP_CURED)) {
            load.set(ModDataComponents.HEMP_CURED, HempCured.INSTANCE);
            markUpdated();
        }
    }

    public ItemStack takeAll() {
        finishCuring();
        ItemStack taken = load;
        load = ItemStack.EMPTY;
        markUpdated();
        return taken;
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
        load = input.read("load", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        startTime = input.getLongOr("start_time", 0L);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveLoad(output);
    }

    private void saveLoad(ValueOutput output) {
        output.storeNullable("load", ItemStack.CODEC, load.isEmpty() ? null : load);
        output.putLong("start_time", startTime);
    }

    // The client needs the load and the start time, for Jade
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveLoad(output);
            return output.buildResult();
        }
    }

    @Override
    public void clearContent() {
        load = ItemStack.EMPTY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !load.isEmpty()) {
            // Set directly: the block is going away, so there is nothing to sync
            if (isCured()) {
                load.set(ModDataComponents.HEMP_CURED, HempCured.INSTANCE);
            }
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), load);
        }
    }
}
