package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ChargerBlock;
import net.meffiu.stonercraft.power.PowerInput;
import net.meffiu.stonercraft.power.Powered;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import team.reborn.energy.api.EnergyStorage;

/**
 * Charges one item that holds energy (our vaporizer, or batteries and tools from other mods). A redstone
 * signal only charges items in {@link #REDSTONE_CHARGEABLE}: anything else could carry free energy into
 * other mods' machines, so it needs energy piped in. Redstone charges no faster than energy does.
 */
public class ChargerBlockEntity extends BlockEntity implements Powered, Clearable {
    // A low voltage cable of Tech Reborn moves 32 E/t, so energy and redstone charge equally fast
    public static final long CHARGE_RATE = 32;
    public static final TagKey<Item> REDSTONE_CHARGEABLE = TagKey.create(Registries.ITEM, StonerCraft.id("redstone_chargeable"));
    // The client learns the charge in this many steps, enough for Jade
    private static final int SYNC_STEPS = 20;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final PowerInput power = new PowerInput(this::setChanged);
    private ItemStack item = ItemStack.EMPTY;
    // Lets the item's energy storage write the new charge back into this block entity
    private final SingleStackStorage slot = new SingleStackStorage() {
        @Override
        protected ItemStack getStack() {
            return item;
        }

        @Override
        protected void setStack(ItemStack stack) {
            item = stack;
        }

        @Override
        protected int getCapacity(ItemVariant variant) {
            return 1;
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };
    // Not saved: read from the world on the first tick, then kept up to date by neighbour changes
    private @Nullable Boolean redstone;
    private int syncedStep = -1;

    public ChargerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHARGER, pos, state);
    }

    /** Whether the stack can take energy through Team Reborn Energy. */
    public static boolean canCharge(ItemStack stack) {
        EnergyStorage storage = ContainerItemContext.withConstant(stack).find(EnergyStorage.ITEM);
        return storage != null && storage.supportsInsertion();
    }

    /** Charge of a (synced) item as 0..1, or -1 when it holds no energy. */
    public static float chargeOf(ItemStack stack) {
        EnergyStorage storage = stack.isEmpty() ? null : ContainerItemContext.withConstant(stack).find(EnergyStorage.ITEM);
        return storage == null || storage.getCapacity() <= 0 ? -1 : (float) storage.getAmount() / storage.getCapacity();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChargerBlockEntity charger) {
        charger.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        if (redstone == null) {
            redstone = level.hasNeighborSignal(pos);
        }
        long stored = power.amount();
        boolean charging = false;
        EnergyStorage target = item.isEmpty() ? null : ContainerItemContext.ofSingleSlot(slot).find(EnergyStorage.ITEM);
        boolean free = redstone && item.is(REDSTONE_CHARGEABLE);
        long offer = target == null ? 0 : free ? CHARGE_RATE : Math.min(CHARGE_RATE, power.amount());
        if (offer > 0) {
            try (Transaction transaction = Transaction.openOuter()) {
                long accepted = target.insert(offer, transaction);
                // Drawing right before the commit, so a refused charge costs nothing
                if (accepted > 0 && power.draw(free, accepted)) {
                    transaction.commit();
                    charging = true;
                }
            }
        }
        if (!charging) {
            power.standby(redstone);
        }

        if (power.amount() != stored) {
            setChanged();
        }
        if (state.getValue(ChargerBlock.CHARGING) != charging) {
            level.setBlock(pos, state.setValue(ChargerBlock.CHARGING, charging), Block.UPDATE_CLIENTS);
        }
        if (charging) {
            int step = Math.round(Math.max(0, chargeOf(item)) * SYNC_STEPS);
            if (step != syncedStep) {
                syncedStep = step;
                markUpdated();
            }
        }
    }

    /** Called when a neighbour changes, so a lever takes effect at once. */
    public void setRedstone(boolean redstone) {
        this.redstone = redstone;
    }

    public ItemStack getItem() {
        return item;
    }

    public boolean isEmpty() {
        return item.isEmpty();
    }

    public void place(@Nullable LivingEntity source, ItemStack stack) {
        item = stack.consumeAndReturn(1, source);
        changed(source);
    }

    public ItemStack take(@Nullable LivingEntity source) {
        ItemStack taken = item;
        item = ItemStack.EMPTY;
        changed(source);
        return taken;
    }

    private void changed(@Nullable LivingEntity source) {
        syncedStep = -1;
        markUpdated();
        if (level != null) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(source, getBlockState()));
        }
    }

    @Override
    public PowerInput power() {
        return power;
    }

    public EnergyStorage energyStorage() {
        return power.storage();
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
        item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        power.load(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveItem(output);
        power.save(output);
    }

    private void saveItem(ValueOutput output) {
        output.storeNullable("item", ItemStack.CODEC, item.isEmpty() ? null : item);
    }

    // The client only needs the item, for the renderer and Jade
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveItem(output);
            return output.buildResult();
        }
    }

    @Override
    public void clearContent() {
        item = ItemStack.EMPTY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !item.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), item);
        }
    }
}
