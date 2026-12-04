package net.meffiu.stonercraft.block.entity;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.Smoking;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The flower packed in a bong's bowl and how much of it is left. A hit is taken by holding use on
 * the lit bong: the client repeats the use every few ticks, so a hit is a run of uses without gaps.
 */
public class BongBlockEntity extends BlockEntity {
    public static final int HITS_PER_FLOWER = 3;
    // A hit is as strong as this many joint puffs
    public static final int PUFFS_PER_HIT = 2;
    public static final int INHALE_TICKS = 40;
    // The client repeats use every 4 ticks; a longer gap means the player let go. Room for a jittery ping
    private static final int MAX_INHALE_GAP = 10;
    private static final int HIT_COOLDOWN = 20;
    // Dirty water makes grey smoke and more coughing, but never a weaker effect
    public static final int HITS_UNTIL_DIRTY = 6;
    private static final int EXHALE_PARTICLES = 24;
    private static final int COUGH_PARTICLES = 32;
    // A hit this soon after another player's counts as passing the bong
    private static final int SHARE_WINDOW_TICKS = 30 * 20;

    private static final Logger LOGGER = LogUtils.getLogger();

    private ItemStack load = ItemStack.EMPTY;
    private int hitsLeft;
    private int hitsSinceClean;
    // Lighting or the last hit; the bowl burns out when nobody smokes it for a while
    private long lastUse;

    // Not saved: an inhale lasts two seconds
    private @Nullable UUID inhaler;
    private long inhaleStart;
    private long lastInhale;
    // Not saved either: passing the bong only counts within seconds
    private @Nullable UUID lastHitter;
    private long lastHit;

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

    public void markLit(long gameTime) {
        lastUse = gameTime;
        inhaler = null;
        setChanged();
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

    /** One use of a held inhale; finishes a hit once the player has held long enough. */
    public void inhale(ServerLevel level, Player player) {
        long now = level.getGameTime();
        boolean held = inhaler != null && now - lastInhale <= MAX_INHALE_GAP;
        boolean own = player.getUUID().equals(inhaler);
        // One mouth at a time, or two players would keep restarting each other's inhale
        if (held && !own) {
            return;
        }
        // A coughing fit loses the inhale
        if (Smoking.isInCoughingFit(player)) {
            if (own) {
                inhaler = null;
            }
            return;
        }
        if (!held) {
            inhaler = player.getUUID();
            inhaleStart = now;
        }
        lastInhale = now;
        // Still exhaling the previous hit
        if (now < inhaleStart) {
            return;
        }

        float progress = Math.min(1.0f, (now - inhaleStart) / (float) INHALE_TICKS);
        bubble(level, progress);
        if (now - inhaleStart >= INHALE_TICKS) {
            finishHit(level, player, now);
            inhaleStart = now + HIT_COOLDOWN;
        }
    }

    private void finishHit(ServerLevel level, Player player, long now) {
        for (int i = 0; i < PUFFS_PER_HIT; i++) {
            HighEffects.applyPuff(player, load);
        }

        boolean dirty = isWaterDirty();
        Smoking.puff(level, player, load, dirty ? Smoking.Tool.DIRTY_BONG : Smoking.Tool.BONG,
                EXHALE_PARTICLES, COUGH_PARTICLES, dirty ? ModParticles.HUGE_DIRTY_SMOKE : ModParticles.HUGE_SMOKE);
        Vec3 mouth = Smoking.mouth(player);
        level.sendParticles(dirty ? ModParticles.HUGE_DIRTY_SMOKE : ModParticles.HUGE_SMOKE,
                mouth.x, mouth.y, mouth.z, 4, 0.1, 0.05, 0.1, 0.005);
        shareHit(level, player, now);

        hitsLeft--;
        hitsSinceClean++;
        lastUse = now;
        BlockState state = getBlockState();
        if (hitsLeft <= 0) {
            load = ItemStack.EMPTY;
            hitsLeft = 0;
            state = state.setValue(BongBlock.BOWL, BongBlock.Bowl.EMPTY);
        }
        if (hitsSinceClean >= HITS_UNTIL_DIRTY && state.getValue(BongBlock.WATER) == BongBlock.Water.CLEAN) {
            state = state.setValue(BongBlock.WATER, BongBlock.Water.DIRTY);
        }
        level.setBlock(worldPosition, state, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(player, state));
        markUpdated();
    }

    /** Rewards both players when one takes a hit shortly after the other. */
    private void shareHit(ServerLevel level, Player player, long now) {
        if (lastHitter != null && !lastHitter.equals(player.getUUID()) && now - lastHit <= SHARE_WINDOW_TICKS
                && player instanceof ServerPlayer second) {
            ModCriteria.DEED.trigger(second, DeedTrigger.Deed.SHARED_BONG);
            ServerPlayer first = level.getServer().getPlayerList().getPlayer(lastHitter);
            if (first != null) {
                ModCriteria.DEED.trigger(first, DeedTrigger.Deed.SHARED_BONG);
            }
        }
        lastHitter = player.getUUID();
        lastHit = now;
    }

    /** Bubbles in the water and smoke filling the neck, getting busier as the inhale goes on. */
    private void bubble(ServerLevel level, float progress) {
        RandomSource random = level.getRandom();
        boolean dirty = isWaterDirty();
        // Dirty water bubbles lower and heavier
        float basePitch = dirty ? 0.6f : 0.8f;
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY();
        double z = worldPosition.getZ() + 0.5;
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS,
                0.5f + progress * 0.4f, basePitch + progress * 0.6f + random.nextFloat() * 0.1f);
        level.sendParticles(ModParticles.BUBBLE, x, y + 2.0 / 16.0, z, 3, 0.08, 0.04, 0.08, 0.0);
        level.sendParticles(smokeParticle(dirty), x, y + (5.0 + progress * 9.0) / 16.0, z, 1, 0.03, 0.05, 0.03, 0.002);
        Vec3 bowl = BongBlock.bowlTop(getBlockState(), worldPosition);
        level.sendParticles(ModParticles.SMOKE, bowl.x, bowl.y, bowl.z, 1, 0.02, 0.0, 0.02, 0.005);
    }

    private boolean isWaterDirty() {
        return getBlockState().getValue(BongBlock.WATER) == BongBlock.Water.DIRTY;
    }

    private static SimpleParticleType smokeParticle(boolean dirty) {
        return dirty ? ModParticles.DIRTY_SMOKE : ModParticles.SMOKE;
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
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveLoad(output);
        output.putInt("hits_since_clean", hitsSinceClean);
        output.putLong("last_use", lastUse);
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

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !load.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), load);
        }
    }
}
