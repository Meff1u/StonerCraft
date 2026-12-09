package net.meffiu.stonercraft.block;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import net.meffiu.stonercraft.block.entity.BongBlockEntity;
import net.meffiu.stonercraft.item.BongItem;
import net.meffiu.stonercraft.item.BongLoad;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A glass bong standing somewhere: fill it with a water bottle and pack a dried flower, then pick it
 * up with an empty hand and smoke it from the hand (BongItem). Picking up, placing and breaking keep
 * what is in it. Everything visible lives in the block state, so it needs no renderer.
 */
public class BongBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Water> WATER = EnumProperty.create("water", Water.class);
    public static final EnumProperty<Bowl> BOWL = EnumProperty.create("bowl", Bowl.class);
    public static final String NEEDS_WATER_KEY = "message.stonercraft.bong_needs_water";
    public static final int LIT_LIGHT = 3;

    // A lit bowl nobody smokes goes out, like a joint, and keeps what is left in it
    public static final int BURN_OUT_TICKS = 30 * 20;

    // Matches models/block/template_bong.json in its north orientation (bowl toward -Z)
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
            Block.box(5.0, 0.0, 5.0, 11.0, 5.0, 11.0),
            Block.box(6.0, 5.0, 6.0, 10.0, 16.0, 10.0),
            Block.box(6.0, 3.0, 1.0, 10.0, 7.0, 5.0)
    ));
    // Top of the bowl, from the block centre in the north orientation
    private static final double BOWL_OFFSET = 5.0 / 16.0;
    private static final double BOWL_TOP = 7.25 / 16.0;

    public BongBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATER, Water.EMPTY)
                .setValue(BOWL, Bowl.EMPTY));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof BongBlockEntity bong)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (isWaterBottle(stack)) {
            return state.getValue(WATER) == Water.CLEAN ? InteractionResult.TRY_WITH_EMPTY_HAND : fill(stack, state, level, pos, player, hand, bong);
        }
        if (stack.is(ModItems.HEMP_FLOWER)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable(RollingPaperItem.NEEDS_DRYING_KEY));
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.DRIED_HEMP_FLOWER) && state.getValue(BOWL) == Bowl.EMPTY) {
            if (level instanceof ServerLevel) {
                bong.pack(player, stack);
                level.setBlock(pos, state.setValue(BOWL, Bowl.PACKED), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0f, 1.2f);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof BongBlockEntity bong)) {
            return InteractionResult.PASS;
        }
        if (player.isSecondaryUseActive()) {
            if (state.getValue(BOWL) == Bowl.EMPTY || !bong.canUnpack()) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel) {
                ItemStack taken = bong.unpack();
                if (!player.getInventory().add(taken)) {
                    player.drop(taken, false, Prediction.SERVER_ONLY);
                }
                level.setBlock(pos, state.setValue(BOWL, Bowl.EMPTY), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 1.0f, 1.2f);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        // Also reached with an item in hand that the bong does not take; only an empty hand picks it up
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel) {
            ItemStack item = new ItemStack(this);
            item.applyComponents(bong.collectComponents());
            level.removeBlock(pos, false);
            player.setItemInHand(InteractionHand.MAIN_HAND, item);
            level.playSound(null, pos, SoundEvents.GLASS.hitSound().orElseThrow(), SoundSource.BLOCKS, 0.8f, 1.3f);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fill(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BongBlockEntity bong) {
        if (level instanceof ServerLevel) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            bong.cleanWater();
            level.setBlock(pos, state.setValue(WATER, Water.CLEAN), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    // Scheduled when a lit bong is put down; check the real time and wait the rest
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BOWL) != Bowl.LIT || !(level.getBlockEntity(pos) instanceof BongBlockEntity bong)) {
            return;
        }
        long idle = level.getGameTime() - bong.getLastUse();
        if (idle < BURN_OUT_TICKS) {
            level.scheduleTick(pos, this, (int) (BURN_OUT_TICKS - idle));
            return;
        }
        level.setBlock(pos, state.setValue(BOWL, Bowl.PACKED), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.6f);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BOWL) == Bowl.LIT && random.nextInt(3) == 0) {
            Vec3 bowl = bowlTop(state, pos);
            level.addParticle(ModParticles.SMOKE, bowl.x, bowl.y, bowl.z, 0.0, 0.01, 0.0);
        }
    }

    /** World position of the middle of the bowl's top. */
    public static Vec3 bowlTop(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return new Vec3(
                pos.getX() + 0.5 + facing.getStepX() * BOWL_OFFSET,
                pos.getY() + BOWL_TOP,
                pos.getZ() + 0.5 + facing.getStepZ() * BOWL_OFFSET);
    }

    public static boolean isWaterBottle(ItemStack stack) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        return stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        // The bowl points at the player who placed it; water and bowl come from the item
        ItemStack item = context.getItemInHand();
        BongLoad load = item.get(ModDataComponents.BONG_LOAD);
        Bowl bowl = load == null ? Bowl.EMPTY
                : BongItem.isLit(item, context.getLevel().getGameTime()) ? Bowl.LIT : Bowl.PACKED;
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATER, item.getOrDefault(ModDataComponents.BONG_WATER, Water.EMPTY))
                .setValue(BOWL, bowl);
    }

    // After the item's components reached the block entity
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (state.getValue(BOWL) == Bowl.LIT && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof BongBlockEntity bong) {
            level.scheduleTick(pos, this, (int) Math.max(1, BURN_OUT_TICKS - (serverLevel.getGameTime() - bong.getLastUse())));
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BongBlockEntity(pos, state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATER, BOWL);
    }

    public enum Water implements StringRepresentable {
        EMPTY("empty"),
        CLEAN("clean"),
        DIRTY("dirty");

        public static final Codec<Water> CODEC = StringRepresentable.fromEnum(Water::values);
        public static final StreamCodec<ByteBuf, Water> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Water::ordinal);

        private final String serializedName;

        Water(String serializedName) {
            this.serializedName = serializedName;
        }

        public String translationKey() {
            return "block.stonercraft.bong.water." + serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }

    public enum Bowl implements StringRepresentable {
        EMPTY("empty"),
        PACKED("packed"),
        LIT("lit");

        private final String serializedName;

        Bowl(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
