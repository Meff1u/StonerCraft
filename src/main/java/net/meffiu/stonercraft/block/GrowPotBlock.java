package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.GrowPotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A pot that hemp grows in without farmland or a water source. The hemp plant above drinks from it;
 * a water bucket, a watering can, rain or fluid pipes of other mods fill it up again.
 */
public class GrowPotBlock extends Block implements EntityBlock {
    public static final int MAX_WATER = 4;
    public static final IntegerProperty WATER = IntegerProperty.create("water", 0, MAX_WATER);
    // A full pot lasts about 12 of the 20 or so growth ticks of a plant, so one refill per cycle
    public static final int TICKS_PER_LEVEL = 3;

    // In pixels; a hemp plant sinks by the rest of the block to stand on the soil
    public static final int HEIGHT = 8;
    // Matches models/block/template_grow_pot.json
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3.0, 0.0, 3.0, 13.0, 6.0, 13.0),
            Block.box(2.0, 6.0, 2.0, 14.0, HEIGHT, 14.0));

    public GrowPotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WATER, 0));
    }

    /**
     * Fills the pot to the top from a water bucket. A full pot still takes the click, so the bucket
     * does not spill its water next to it.
     */
    public static InteractionResult pourBucket(
            ItemStack bucket, Level level, BlockPos potPos, Player player, InteractionHand hand) {
        BlockState pot = level.getBlockState(potPos);
        if (pot.getValue(WATER) == MAX_WATER) {
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel serverLevel) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(bucket, player, new ItemStack(Items.BUCKET)));
            serverLevel.setBlockAndUpdate(potPos, pot.setValue(WATER, MAX_WATER));
            splash(serverLevel, potPos);
            serverLevel.playSound(null, potPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
            serverLevel.gameEvent(player, GameEvent.FLUID_PLACE, potPos);
        }
        return InteractionResult.SUCCESS;
    }

    /** Drops of water over the soil of a pot or farmland block. */
    public static void splash(ServerLevel level, BlockPos pos) {
        double top = level.getBlockState(pos).getBlock() instanceof GrowPotBlock ? HEIGHT / 16.0 : 1.0;
        level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + top + 0.05, pos.getZ() + 0.5, 12, 0.25, 0.0, 0.25, 0.0);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.WATER_BUCKET)) {
            return pourBucket(stack, level, pos, player, hand);
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowPotBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATER);
    }
}
