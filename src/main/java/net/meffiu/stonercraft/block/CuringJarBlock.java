package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.CuringJarBlockEntity;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A glass jar that cures dried flowers. Right-click with dried flowers puts them in, with an empty
 * hand takes them out once cured; before that it takes sneaking. A label shows they are ready.
 */
public class CuringJarBlock extends BaseEntityBlock {
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 3);
    public static final BooleanProperty CURED = BooleanProperty.create("cured");
    public static final String DIFFERENT_FLOWER_KEY = "message.stonercraft.jar_different_flower";
    public static final String PROGRESS_KEY = "message.stonercraft.curing_progress";

    // Matches models/block/template_curing_jar.json
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 11.0, 12.0),
            Block.box(5.0, 11.0, 5.0, 11.0, 13.0, 11.0));

    public CuringJarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILL, 0).setValue(CURED, false));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof CuringJarBlockEntity jar)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(ModItems.HEMP_FLOWER)) {
            showMessage(level, player, Component.translatable(RollingPaperItem.NEEDS_DRYING_KEY));
            return InteractionResult.SUCCESS;
        }
        if (!stack.is(ModItems.DRIED_HEMP_FLOWER)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!jar.accepts(stack)) {
            // A ready jar, or one full of this flower, behaves like an empty hand: collect or check the progress
            if (jar.isCured() || jar.isFullOf(stack)) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            showMessage(level, player, Component.translatable(DIFFERENT_FLOWER_KEY));
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel) {
            jar.add(player, stack);
            update(serverLevel, pos, state, jar);
            if (!jar.isCured()) {
                // A tick still waiting from an earlier batch stays; it reschedules itself
                serverLevel.scheduleTick(pos, this, CuringJarBlockEntity.CURING_TIME);
            }
            level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof CuringJarBlockEntity jar) || jar.getLoad().isEmpty()) {
            return InteractionResult.PASS;
        }
        // Opening an unfinished jar loses the progress, so that needs sneaking
        if (!jar.isCured() && !player.isSecondaryUseActive()) {
            showMessage(level, player, Component.translatable(PROGRESS_KEY, jar.getPercent()));
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel) {
            ItemStack taken = jar.takeAll();
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false, Prediction.SERVER_ONLY);
            }
            update(serverLevel, pos, state, jar);
            level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    // Only puts the label on; the block entity decides from the game time whether the flowers are cured
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof CuringJarBlockEntity jar) || jar.getLoad().isEmpty() || state.getValue(CURED)) {
            return;
        }
        if (!jar.isCured()) {
            level.scheduleTick(pos, this, jar.getTicksLeft());
            return;
        }
        jar.finishCuring();
        update(level, pos, state, jar);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f, 1.2f);
    }

    private static void update(ServerLevel level, BlockPos pos, BlockState state, CuringJarBlockEntity jar) {
        level.setBlock(pos, state.setValue(FILL, jar.getFillLevel()).setValue(CURED, jar.isCured()), Block.UPDATE_ALL);
    }

    private static void showMessage(Level level, Player player, Component message) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(message);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CuringJarBlockEntity(pos, state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL, CURED);
    }
}
