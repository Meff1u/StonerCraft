package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.entity.CookingPotBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A pot that cooks hemp butter from milk and dried flowers while something hot is below it. Milk goes in
 * first, then up to four flowers; an empty hand takes the butter, or sneaking takes unfinished flowers back.
 */
public class CookingPotBlock extends BaseEntityBlock {
    public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);
    // Legs reaching down to the logs, only drawn over a campfire
    public static final BooleanProperty TRIPOD = BooleanProperty.create("tripod");

    /** Blocks that heat the pot from below; one with a lit property must be lit. */
    public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK, StonerCraft.id("pot_heat_sources"));

    public static final String NEEDS_MILK_KEY = "message.stonercraft.pot_needs_milk";
    public static final String DIFFERENT_FLOWER_KEY = "message.stonercraft.pot_different_flower";
    public static final String PROGRESS_KEY = "message.stonercraft.cooking_progress";
    public static final String NO_HEAT_KEY = "message.stonercraft.cooking_no_heat";

    // The body of models/block/template_cooking_pot.json; the legs below are decoration only
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0);

    public CookingPotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CONTENTS, Contents.EMPTY).setValue(TRIPOD, false));
    }

    public static boolean isHeated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(HEAT_SOURCES)
                && (!below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        return defaultBlockState().setValue(TRIPOD, below.is(BlockTags.CAMPFIRES));
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (directionToNeighbour == Direction.DOWN) {
            return state.setValue(TRIPOD, neighbourState.is(BlockTags.CAMPFIRES));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(Items.MILK_BUCKET)) {
            if (!pot.canPourMilk()) {
                return pot.isDone() ? InteractionResult.TRY_WITH_EMPTY_HAND : InteractionResult.PASS;
            }
            if (level instanceof ServerLevel) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                pot.pourMilk();
                playSound(level, pos, player, SoundEvents.BUCKET_EMPTY);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.BUCKET) && pot.canTakeMilk()) {
            if (level instanceof ServerLevel) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.MILK_BUCKET)));
                pot.takeMilk();
                playSound(level, pos, player, SoundEvents.BUCKET_FILL);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.HEMP_FLOWER)) {
            showMessage(level, player, Component.translatable(RollingPaperItem.NEEDS_DRYING_KEY));
            return InteractionResult.SUCCESS;
        }
        if (!stack.is(ModItems.DRIED_HEMP_FLOWER) || pot.isDone()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!pot.hasMilk()) {
            showMessage(level, player, Component.translatable(NEEDS_MILK_KEY));
            return InteractionResult.SUCCESS;
        }
        if (!pot.accepts(stack)) {
            // A pot full of this flower behaves like an empty hand: check the progress or take them back
            if (ItemStack.isSameItemSameComponents(pot.getLoad(), stack)) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            showMessage(level, player, Component.translatable(DIFFERENT_FLOWER_KEY));
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel) {
            pot.addFlower(player, stack);
            playSound(level, pos, player, SoundEvents.BUNDLE_INSERT);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return InteractionResult.PASS;
        }
        if (pot.getLoad().isEmpty()) {
            // A pipe may take the butter and leave the bucket, which would keep hoppers from adding milk
            if (!pot.hasEmptyBucket()) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel) {
                give(player, pot.takeEmptyBucket());
            }
            return InteractionResult.SUCCESS;
        }
        // Taking the flowers back loses the milk and the progress, so that needs sneaking
        if (!pot.isDone() && !player.isSecondaryUseActive()) {
            String key = isHeated(level, pos) ? PROGRESS_KEY : NO_HEAT_KEY;
            showMessage(level, player, Component.translatable(key, pot.getPercent()));
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel) {
            give(player, pot.takeLoad());
            give(player, pot.takeEmptyBucket());
            playSound(level, pos, player, SoundEvents.BUNDLE_REMOVE_ONE);
        }
        return InteractionResult.SUCCESS;
    }

    private static void give(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) {
            player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }

    private static void playSound(Level level, BlockPos pos, Player player, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void showMessage(Level level, Player player, Component message) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(message);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONTENTS) != Contents.COOKING || !isHeated(level, pos)) {
            return;
        }
        // The contents surface is 7 px up and 10 px wide
        double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(ParticleTypes.BUBBLE_POP, x, pos.getY() + 0.47, z, 0.0, 0.0, 0.0);
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.WHITE_SMOKE, x, pos.getY() + 0.6, z, 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CookingPotBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.COOKING_POT, CookingPotBlockEntity::serverTick)
                : null;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTENTS, TRIPOD);
    }

    public enum Contents implements StringRepresentable {
        EMPTY("empty"),
        MILK("milk"),
        COOKING("cooking"),
        DONE("done");

        private final String name;

        Contents(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
