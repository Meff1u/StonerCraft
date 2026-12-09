package net.meffiu.stonercraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.FertilizerItem;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.StrainTraits;
import net.meffiu.stonercraft.power.PowerInput;
import net.meffiu.stonercraft.power.PowerSource;
import net.meffiu.stonercraft.power.Powered;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import team.reborn.energy.api.EnergyStorage;

/**
 * Grows one hemp plant inside the growbox. Instead of random ticks it counts powered, watered game
 * ticks and grows on a fixed interval, faster than any field. Its own lamp and tank make every growth
 * tick a good one, so the plant always reaches Premium. Without power or water it only waits.
 * A water source next to or under the lower half slowly refills the tank.
 *
 * A ripe plant is harvested through the hemp plant loot table into the output slots, plus one flower.
 * The seed slot plants the next seed as soon as the box is empty, and stocked fertilizers feed each plant. Pipes and hoppers reach it from
 * any side of either half (see {@link ModBlockEntities#initialize()}).
 */
public class GrowboxBlockEntity extends BlockEntity implements HempPlantHolder, Powered, WorldlyContainer {
    // A random tick hits a field plant about every 1365 game ticks; this is about 1.6 times as fast
    public static final int GROWTH_INTERVAL = 850;
    public static final int GROWTH_POINTS = 3;
    public static final int MAX_WATER = 8;
    public static final int BUCKET_LEVELS = 4;
    // Game ticks per level from an adjacent source: slow, but far faster than the plant drinks
    public static final int SOURCE_REFILL_INTERVAL = 200;
    // Drinks like a grow pot: one level every three growth ticks, so a full tank lasts a whole cycle
    public static final int TICKS_PER_LEVEL = 3;
    public static final int ENERGY_PER_TICK = 8;
    public static final int BONUS_FLOWERS = 1;

    public static final int SEED_SLOT = 0;
    // One slot per fertilizer (holding a single one), in the order of Fertilizer.values()
    public static final int FIRST_FERTILIZER_SLOT = 1;
    private static final int FIRST_OUTPUT_SLOT = FIRST_FERTILIZER_SLOT + Fertilizer.values().length;
    public static final int OUTPUT_SLOTS = 6;
    private static final int INPUT_SLOT_SIZE = 1;
    private static final int[] ALL_SLOTS = IntStream.range(0, FIRST_OUTPUT_SLOT + OUTPUT_SLOTS).toArray();
    private static final int[] OUTPUT_SLOT_IDS = IntStream.range(FIRST_OUTPUT_SLOT, FIRST_OUTPUT_SLOT + OUTPUT_SLOTS).toArray();
    // Pipes move any amount of water; a bucket is four tank levels, as in the grow pot
    private static final long PER_LEVEL = FluidConstants.BUCKET / BUCKET_LEVELS;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final NonNullList<ItemStack> items = NonNullList.withSize(ALL_SLOTS.length, ItemStack.EMPTY);
    private final PowerInput power = new PowerInput(this::setChanged);
    private final WaterInput waterInput = new WaterInput();
    private @Nullable HempPlantData plant;
    private HempStrain mother = HempStrain.DEFAULT;
    private HempGrowthStage stage = HempGrowthStage.GERMINATION;
    private int water;
    private long partialWater;
    private int drinkTicks;
    private int growthTimer;
    // Not saved: read from the world on the first tick, then kept up to date by neighbour changes
    private @Nullable Boolean redstone;

    public GrowboxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROWBOX, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrowboxBlockEntity growbox) {
        growbox.tick((ServerLevel) level, pos);
    }

    private void tick(ServerLevel level, BlockPos pos) {
        if (redstone == null) {
            redstone = GrowboxBlock.hasSignal(level, pos);
        }
        if (plant == null && !items.get(SEED_SLOT).isEmpty()) {
            plant(items.get(SEED_SLOT).split(1));
        }
        if (plant != null) {
            feedFromSlots(level, pos);
        }
        if (water < MAX_WATER && level.getGameTime() % SOURCE_REFILL_INTERVAL == 0 && touchesWaterSource(level, pos)) {
            addWater(1);
        }

        ServerConfig config = ServerConfig.get(level);
        boolean growing = plant != null && !stage.isRipe() && water > 0;
        long stored = power.amount();
        boolean powered = false;
        if (growing) {
            powered = power.draw(redstone, config.energyPerTick(ENERGY_PER_TICK));
        } else {
            power.standby(redstone);
        }
        if (power.amount() != stored) {
            setChanged();
        }
        refreshLamp(level, pos);

        if (powered && ++growthTimer >= config.growthInterval(GROWTH_INTERVAL)) {
            growthTimer = 0;
            grow();
        }
        if (plant != null && stage.isRipe()) {
            harvest(level, pos);
        }
    }

    // Like farmland by a channel: the source stays
    private static boolean touchesWaterSource(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (side == Direction.UP) {
                continue;
            }
            FluidState fluid = level.getFluidState(pos.relative(side));
            if (fluid.isSource() && fluid.is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    private void grow() {
        HempPlantData plant = plantData();
        int progress = plant.recordTick(GROWTH_POINTS, true, true);
        if (++drinkTicks >= TICKS_PER_LEVEL) {
            drinkTicks = 0;
            water--;
        }
        int surplus = progress - requiredPoints();
        if (surplus >= 0) {
            stage = stage.next();
            // Carried over as in the field, still capped below one tick
            plant.resetProgress(Math.min(surplus, GROWTH_POINTS - 1));
        }
        markUpdated();
    }

    // Stocked fertilizer goes in as soon as the plant is in a stage it works in, once per plant, like
    // feeding by hand: the growth one right at planting, the bloom one at pre-flowering
    private void feedFromSlots(ServerLevel level, BlockPos pos) {
        HempPlantData plant = plantData();
        for (Fertilizer fertilizer : Fertilizer.values()) {
            ItemStack stock = items.get(fertilizerSlot(fertilizer));
            if (!stock.isEmpty() && fertilizer.appliesTo(stage) && !plant.isFed(fertilizer)) {
                stock.shrink(1);
                plant.feed(fertilizer);
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 15);
            }
        }
    }

    public static int fertilizerSlot(Fertilizer fertilizer) {
        return FIRST_FERTILIZER_SLOT + fertilizer.ordinal();
    }

    /** Whether a player's fertilizer can be stocked: only when the plant cannot take it right now and its slot is empty. */
    public boolean canStockFertilizer(Fertilizer fertilizer) {
        boolean usableNow = plant != null && fertilizer.appliesTo(stage) && !plant.isFed(fertilizer);
        return !usableNow && items.get(fertilizerSlot(fertilizer)).isEmpty();
    }

    /** Puts one fertilizer into its slot. */
    public void stockFertilizer(Player player, Fertilizer fertilizer, ItemStack stack) {
        items.set(fertilizerSlot(fertilizer), stack.copyWithCount(1));
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
        setChanged();
    }

    public int fertilizerCount(Fertilizer fertilizer) {
        return items.get(fertilizerSlot(fertilizer)).getCount();
    }

    // The lamp in the upper half lights up while the box has power
    private void refreshLamp(Level level, BlockPos pos) {
        boolean lit = power.source() != PowerSource.NONE;
        BlockState state = getBlockState();
        if (state.getValue(GrowboxBlock.LIT) == lit) {
            return;
        }
        level.setBlock(pos, state.setValue(GrowboxBlock.LIT, lit), Block.UPDATE_CLIENTS);
        BlockState upper = level.getBlockState(pos.above());
        if (upper.is(state.getBlock())) {
            level.setBlock(pos.above(), upper.setValue(GrowboxBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    // A full output keeps the ripe plant waiting, so nothing is ever lost
    private void harvest(ServerLevel level, BlockPos pos) {
        List<ItemStack> drops = plantDrops(level, pos);
        if (!insertOutput(drops, true)) {
            return;
        }
        insertOutput(drops, false);
        plant = null;
        stage = HempGrowthStage.GERMINATION;
        growthTimer = 0;
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
        markUpdated();
    }

    /** What the plant would drop now: the loot table of a field plant in the same stage, read from this holder. */
    private List<ItemStack> plantDrops(ServerLevel level, BlockPos pos) {
        return Block.getDrops(plantState(DoubleBlockHalf.LOWER), level, pos, this, null, ItemStack.EMPTY);
    }

    /** The hemp plant block state this box's plant looks like, for the loot table and the renderer. */
    public BlockState plantState(DoubleBlockHalf half) {
        return ModBlocks.HEMP_PLANT.defaultBlockState()
                .setValue(HempPlantBlock.AGE, stage.age())
                .setValue(HempPlantBlock.STRAIN, mother)
                .setValue(HempPlantBlock.HALF, half);
    }

    private boolean insertOutput(List<ItemStack> drops, boolean simulate) {
        List<ItemStack> slots = new ArrayList<>();
        for (int slot : OUTPUT_SLOT_IDS) {
            slots.add(simulate ? items.get(slot).copy() : items.get(slot));
        }
        for (ItemStack drop : drops) {
            ItemStack left = drop.copy();
            for (int i = 0; i < slots.size() && !left.isEmpty(); i++) {
                ItemStack slot = slots.get(i);
                if (slot.isEmpty()) {
                    slots.set(i, left.copy());
                    left.setCount(0);
                } else if (ItemStack.isSameItemSameComponents(slot, left)) {
                    int moved = Math.min(left.getCount(), slot.getMaxStackSize() - slot.getCount());
                    slot.grow(moved);
                    left.shrink(moved);
                }
            }
            if (!left.isEmpty()) {
                return false;
            }
        }
        if (!simulate) {
            for (int i = 0; i < OUTPUT_SLOTS; i++) {
                items.set(OUTPUT_SLOT_IDS[i], slots.get(i));
            }
        }
        return true;
    }

    private void plant(ItemStack seed) {
        mother = seed.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        stage = HempGrowthStage.GERMINATION;
        growthTimer = 0;
        plant = new HempPlantData(this::setChanged);
        plant.setFather(HempStrain.fatherOf(mother, seed.get(ModDataComponents.HEMP_FATHER)));
        markUpdated();
    }

    /** Whether seeds from a player's hand can go in: planted at once, or into the seed slot. */
    public boolean canTakeSeeds(ItemStack seeds) {
        return plant == null || items.get(SEED_SLOT).isEmpty();
    }

    /** Plants one seed when the box is empty, otherwise queues one in the seed slot. */
    public void addSeeds(Player player, ItemStack seeds) {
        if (plant == null) {
            plant(seeds.copyWithCount(1));
        } else {
            items.set(SEED_SLOT, seeds.copyWithCount(1));
            setChanged();
        }
        if (!player.hasInfiniteMaterials()) {
            seeds.shrink(1);
        }
    }

    /** Takes the first output stack, or returns empty when there is none. */
    public ItemStack takeOutput() {
        for (int slot : OUTPUT_SLOT_IDS) {
            if (!items.get(slot).isEmpty()) {
                ItemStack taken = items.get(slot);
                items.set(slot, ItemStack.EMPTY);
                setChanged();
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Adds water levels up to the top; false when the tank was already full. */
    public boolean addWater(int levels) {
        if (water >= MAX_WATER) {
            return false;
        }
        water = Math.min(MAX_WATER, water + levels);
        setChanged();
        return true;
    }

    public int getWater() {
        return water;
    }

    public boolean hasPlant() {
        return plant != null;
    }

    public int outputCount() {
        int count = 0;
        for (int slot : OUTPUT_SLOT_IDS) {
            count += items.get(slot).getCount();
        }
        return count;
    }

    public int seedCount() {
        return items.get(SEED_SLOT).getCount();
    }

    /** Share of the plant's whole life cycle already grown, in percent, rounded down. */
    public int growthPercent() {
        HempPlantData plant = plantData();
        StrainTraits traits = StrainTraits.of(mother, plant.getFather());
        return (int) (stage.overallProgress(traits, plant.fedFertilizers(), plant.getProgress()) * 100);
    }

    /** What the box is doing right now, for Jade. */
    public Status status() {
        if (plant == null) {
            return Status.EMPTY;
        }
        if (stage.isRipe()) {
            return Status.OUTPUT_FULL;
        }
        if (water == 0) {
            return Status.NO_WATER;
        }
        return power.source() == PowerSource.NONE ? Status.NO_POWER : Status.GROWING;
    }

    /** Called when a neighbour changes, so a lever takes effect at once. */
    public void setRedstone(boolean redstone) {
        this.redstone = redstone;
    }

    @Override
    public HempPlantData plantData() {
        return Objects.requireNonNull(plant, "The growbox has no plant");
    }

    @Override
    public HempStrain mother() {
        return mother;
    }

    @Override
    public HempGrowthStage stage() {
        return stage;
    }

    // The lamp and the tank count every growth tick as good light and water, and the box allows Premium
    @Override
    public HempQuality expectedQuality() {
        return plantData().quality(true);
    }

    @Override
    public int bonusFlowers() {
        return BONUS_FLOWERS;
    }

    @Override
    public PowerInput power() {
        return power;
    }

    public EnergyStorage energyStorage() {
        return power.storage();
    }

    /** Water can be piped in, never out. */
    public Storage<FluidVariant> waterInput() {
        return waterInput;
    }

    private void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    // Container: every side (of both halves) takes seeds and fertilizers into their slots and gives the harvest,
    // so pipes work wherever they connect; a hopper above feeds seeds, one below takes the harvest

    @Override
    public int getContainerSize() {
        return items.size();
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

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        // Only the input slots are limited: pipes taking part of a harvest stack also go through here
        if (slot < FIRST_OUTPUT_SLOT) {
            stack.limitSize(INPUT_SLOT_SIZE);
        }
        setChanged();
    }

    // Pipes read this as the slot size. Seeds and fertilizers only ever go into the input slots, which
    // hold one each: one seed waits for the next planting, so a pipe spreads seeds over all its boxes
    // instead of filling the first one. Output slots never take insertions, so it does not limit them.
    @Override
    public int getMaxStackSize(ItemStack stack) {
        return isInputItem(stack) ? INPUT_SLOT_SIZE : WorldlyContainer.super.getMaxStackSize(stack);
    }

    private static boolean isInputItem(ItemStack stack) {
        return stack.is(ModItems.HEMP_SEEDS) || stack.getItem() instanceof FertilizerItem;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SEED_SLOT) {
            return stack.is(ModItems.HEMP_SEEDS) && items.get(slot).isEmpty();
        }
        return slot < FIRST_OUTPUT_SLOT && stack.getItem() instanceof FertilizerItem item
                && fertilizerSlot(item.fertilizer()) == slot && items.get(slot).isEmpty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= FIRST_OUTPUT_SLOT;
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    // Breaking the box drops its contents and the plant as if it were broken in a field
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            Containers.dropContents(level, pos, items);
            if (plant != null) {
                plantDrops(serverLevel, pos).forEach(drop -> Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop));
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items, true);
        savePlant(output, true);
        output.putInt("water", water);
        output.putLong("partial_water", partialWater);
        output.putInt("drink_ticks", drinkTicks);
        output.putInt("growth_timer", growthTimer);
        power.save(output);
    }

    private void savePlant(ValueOutput output, boolean full) {
        if (plant == null) {
            return;
        }
        ValueOutput child = output.child("plant");
        child.store("mother", HempStrain.CODEC, mother);
        child.putInt("age", stage.age());
        if (full) {
            plant.save(child);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        plant = input.child("plant").map(child -> {
            mother = child.read("mother", HempStrain.CODEC).orElse(HempStrain.DEFAULT);
            stage = HempGrowthStage.byAge(Math.clamp(child.getIntOr("age", 0), 0, HempGrowthStage.RIPE.age()));
            HempPlantData data = new HempPlantData(this::setChanged);
            data.load(child);
            return data;
        }).orElse(null);
        water = Math.clamp(input.getIntOr("water", 0), 0, MAX_WATER);
        partialWater = input.getLongOr("partial_water", 0L);
        drinkTicks = input.getIntOr("drink_ticks", 0);
        growthTimer = input.getIntOr("growth_timer", 0);
        power.load(input);
    }

    // The client needs the strain and stage for the renderer, and whether there is a plant at all
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            savePlant(output, false);
            return output.buildResult();
        }
    }

    public enum Status {
        EMPTY("empty"),
        GROWING("growing"),
        NO_POWER("no_power"),
        NO_WATER("no_water"),
        OUTPUT_FULL("output_full");

        private final String name;

        Status(String name) {
            this.name = name;
        }

        public String translationKey() {
            return "growbox_status.stonercraft." + name;
        }
    }

    private class WaterInput extends SnapshotParticipant<Long> implements InsertionOnlyStorage<FluidVariant> {
        // Inserted by the open transaction, applied only when it commits
        private long pending;

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            long stored = water * PER_LEVEL + partialWater + pending;
            long inserted = Math.min(maxAmount, MAX_WATER * PER_LEVEL - stored);
            if (!resource.isOf(Fluids.WATER) || inserted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            pending += inserted;
            return inserted;
        }

        @Override
        protected Long createSnapshot() {
            return pending;
        }

        @Override
        protected void readSnapshot(Long snapshot) {
            pending = snapshot;
        }

        @Override
        protected void onFinalCommit() {
            long total = partialWater + pending;
            pending = 0;
            partialWater = total % PER_LEVEL;
            water = (int) Math.min(MAX_WATER, water + total / PER_LEVEL);
            setChanged();
        }
    }
}
