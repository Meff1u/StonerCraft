package net.meffiu.stonercraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A lamp that counts as good light for hemp plants below it. It is electric: it works on a redstone
 * signal or on energy from other mods (see {@link GrowLampBlockEntity}). Hangs or stands like a
 * lantern. Better tiers cover more plants and use more energy.
 */
public class GrowLampBlock extends LanternBlock implements ElectricLight {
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

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return super.canSurvive(state, level, pos)
                || ElectricLight.isHeldByEnergy(level, pos, getConnectedDirection(state).getOpposite());
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        ElectricLight.updateRedstone(level, pos, state);
    }

    @Override
    public long energyPerTick() {
        return tier.energyPerTick();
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
