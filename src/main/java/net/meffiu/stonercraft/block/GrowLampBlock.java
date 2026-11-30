package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.GrowLampBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * A lamp that counts as good light for hemp plants below it. It is electric: it works on a redstone
 * signal or on energy from other mods (see {@link GrowLampBlockEntity}). Hangs or stands like a
 * lantern. Better tiers cover more plants and use more energy.
 */
public class GrowLampBlock extends LanternBlock implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int LIGHT = 15;

    // Match models/block/template_grow_lamp*.json
    private static final VoxelShape STANDING = Shapes.or(Block.column(12.0, 5.0, 11.0), Block.column(6.0, 0.0, 5.0));
    private static final VoxelShape HANGING_SHAPE = Shapes.or(Block.column(12.0, 5.0, 11.0), Block.column(2.0, 11.0, 16.0));

    private final Tier tier;

    public GrowLampBlock(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    public Tier tier() {
        return tier;
    }

    /** Whether a working lamp reaches the plant whose lower half is at the given position. */
    public static boolean shinesOn(LevelReader level, BlockPos plantPos) {
        int blockLight = level.getBrightness(LightLayer.BLOCK, plantPos);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= Tier.MAX_HEIGHT; dy++) {
            for (int dx = -Tier.MAX_RADIUS; dx <= Tier.MAX_RADIUS; dx++) {
                for (int dz = -Tier.MAX_RADIUS; dz <= Tier.MAX_RADIUS; dz++) {
                    pos.setWithOffset(plantPos, dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    // Less light than the distance allows means something solid is in the way
                    if (state.getBlock() instanceof GrowLampBlock lamp && state.getValue(LIT)
                            && lamp.tier.reaches(dx, dy, dz)
                            && blockLight >= LIGHT - (Math.abs(dx) + dy + Math.abs(dz))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(LIT, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    // Also hangs from (or stands on) energy cables and machines, which rarely have a full centre face
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (super.canSurvive(state, level, pos)) {
            return true;
        }
        Direction toSupport = getConnectedDirection(state).getOpposite();
        BlockPos supportPos = pos.relative(toSupport);
        return level instanceof Level world
                && !(world.getBlockState(supportPos).getBlock() instanceof GrowLampBlock)
                && EnergyStorage.SIDED.find(world, supportPos, toSupport.getOpposite()) != null;
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        // Lamps placed before energy existed get their block entity created here by the server
        if (level.getBlockEntity(pos) instanceof GrowLampBlockEntity lamp) {
            lamp.setRedstone(level.hasNeighborSignal(pos));
        } else if (state.getValue(LIT) != level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.cycle(LIT), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowLampBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel && type == ModBlockEntities.GROW_LAMP
                ? castTicker(GrowLampBlockEntity::serverTick)
                : null;
    }

    // Same as BaseEntityBlock.createTickerHelper, which this lantern subclass cannot reach
    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> BlockEntityTicker<T> castTicker(BlockEntityTicker<GrowLampBlockEntity> ticker) {
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    /**
     * Reach of a lamp: a square around it, measured down to the lower half of a plant so it stays
     * the same while the plant grows.
     */
    public enum Tier {
        COPPER(1, 3, 1),
        IRON(2, 4, 2),
        GOLDEN(3, 5, 4);

        // The widest and tallest reach of any tier, the area a plant has to search
        private static final int MAX_RADIUS = 3;
        private static final int MAX_HEIGHT = 5;

        private final int radius;
        private final int height;
        private final long energyPerTick;

        Tier(int radius, int height, long energyPerTick) {
            this.radius = radius;
            this.height = height;
            this.energyPerTick = energyPerTick;
        }

        /** Side length of the covered square. */
        public int width() {
            return radius * 2 + 1;
        }

        public int height() {
            return height;
        }

        /** E used per tick when running without a redstone signal. */
        public long energyPerTick() {
            return energyPerTick;
        }

        private boolean reaches(int dx, int dy, int dz) {
            return Math.abs(dx) <= radius && Math.abs(dz) <= radius && dy <= height;
        }
    }
}
