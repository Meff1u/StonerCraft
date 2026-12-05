package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.item.BongLastHit;
import net.meffiu.stonercraft.item.BongLoad;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * What a placed bong holds: the packed flower and its hits, the dirt in the water and who smoked it
 * last. The water itself and the bowl are in the block state. Picking the bong up, placing it and
 * breaking it carry all of it over as the item's components (BongItem), so nothing is lost.
 */
public class BongBlockEntity extends BlockEntity {
    public static final int HITS_PER_FLOWER = 3;
    // A hit is as strong as this many joint puffs
    public static final int PUFFS_PER_HIT = 2;
    // Raising the bong to the mouth, then the inhale itself
    public static final int LIFT_TICKS = 8;
    public static final int INHALE_TICKS = 40;
    // Dirty water makes grey smoke and more coughing, but never a weaker effect
    public static final int HITS_UNTIL_DIRTY = 6;

    private static final Logger LOGGER = LogUtils.getLogger();

    // The save keeps the format from before the bong could be carried
    private ItemStack load = ItemStack.EMPTY;
    private int hitsLeft;
    private int hitsSinceClean;
    // Lighting or the last hit; a lit bowl burns out when nobody smokes it for a while
    private long lastUse;
    private @Nullable BongLastHit lastHit;

    public BongBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BONG, pos, state);
    }

    /** Packs one flower from the stack into the bowl. */
    public void pack(@Nullable LivingEntity source, ItemStack stack) {
        load = stack.consumeAndReturn(1, source);
        hitsLeft = HITS_PER_FLOWER;
        markUpdated();
    }

    /** Only a flower nobody has smoked yet can be taken back out. */
    public boolean canUnpack() {
        return !load.isEmpty() && hitsLeft == HITS_PER_FLOWER;
    }

    public ItemStack unpack() {
        ItemStack taken = load;
        load = ItemStack.EMPTY;
        hitsLeft = 0;
        markUpdated();
        return taken;
    }

    public void cleanWater() {
        hitsSinceClean = 0;
        setChanged();
    }

    public long getLastUse() {
        return lastUse;
    }

    public ItemStack getLoad() {
        return load;
    }

    public int getHitsLeft() {
        return hitsLeft;
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        BongLoad bongLoad = components.get(ModDataComponents.BONG_LOAD);
        load = bongLoad == null ? ItemStack.EMPTY : bongLoad.createFlower();
        hitsLeft = bongLoad == null ? 0 : bongLoad.hitsLeft();
        hitsSinceClean = components.getOrDefault(ModDataComponents.BONG_RESIDUE, 0);
        Long litUntil = components.get(ModDataComponents.BONG_LIT_UNTIL);
        lastUse = litUntil == null ? 0L : litUntil - BongBlock.BURN_OUT_TICKS;
        lastHit = components.get(ModDataComponents.BONG_LAST_HIT);
        // The water goes into the block state (BongBlock#getStateForPlacement); reading it here only
        // keeps it out of the leftover components
        components.get(ModDataComponents.BONG_WATER);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        BlockState state = getBlockState();
        BongBlock.Water water = state.getValue(BongBlock.WATER);
        if (water != BongBlock.Water.EMPTY) {
            components.set(ModDataComponents.BONG_WATER, water);
        }
        if (!load.isEmpty() && hitsLeft > 0) {
            components.set(ModDataComponents.BONG_LOAD, new BongLoad(ItemStackTemplate.fromNonEmptyStack(load, 1), hitsLeft));
            if (state.getValue(BongBlock.BOWL) == BongBlock.Bowl.LIT) {
                components.set(ModDataComponents.BONG_LIT_UNTIL, lastUse + BongBlock.BURN_OUT_TICKS);
            }
        }
        if (hitsSinceClean > 0) {
            components.set(ModDataComponents.BONG_RESIDUE, hitsSinceClean);
        }
        if (lastHit != null) {
            components.set(ModDataComponents.BONG_LAST_HIT, lastHit);
        }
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
        hitsLeft = input.getIntOr("hits_left", 0);
        hitsSinceClean = input.getIntOr("hits_since_clean", 0);
        lastUse = input.getLongOr("last_use", 0L);
        lastHit = input.read("last_hit", BongLastHit.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveLoad(output);
        output.putInt("hits_since_clean", hitsSinceClean);
        output.putLong("last_use", lastUse);
        output.storeNullable("last_hit", BongLastHit.CODEC, lastHit);
    }

    private void saveLoad(ValueOutput output) {
        output.storeNullable("load", ItemStack.CODEC, load.isEmpty() ? null : load);
        output.putInt("hits_left", hitsLeft);
    }

    // The client only needs the load, for Jade; everything visible is in the block state
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveLoad(output);
            return output.buildResult();
        }
    }
}
