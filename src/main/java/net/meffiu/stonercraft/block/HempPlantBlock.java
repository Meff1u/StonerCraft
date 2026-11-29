package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.block.entity.HempPlantBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Cultivated hemp. Grows through {@link HempGrowthStage}s on random ticks, collecting growth
 * points from light and water. Bad conditions only slow it down or pause it, it never dies.
 */
public class HempPlantBlock extends VegetationBlock implements BonemealableBlock, EntityBlock {
    public static final EnumProperty<HempGrowthStage> STAGE = EnumProperty.create("stage", HempGrowthStage.class);

    // Sky light follows the time of day, so the plant rests at night unless a light source helps
    private static final int MIN_LIGHT = 9;
    private static final int HYDRATED_POINTS = 3;
    private static final int DRY_POINTS = 1;

    private static final VoxelShape[] SHAPES = Block.boxes(
            HempGrowthStage.values().length - 1,
            i -> Block.column(12.0, 0.0, HempGrowthStage.values()[i].height())
    );

    public HempPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, HempGrowthStage.GERMINATION));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(STAGE).ordinal()];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SUPPORTS_CROPS);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(STAGE).isRipe();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        HempPlantBlockEntity plant = getBlockEntity(level, pos);
        if (plant == null) {
            return;
        }

        boolean lit = level.getMaxLocalRawBrightness(pos) >= MIN_LIGHT;
        boolean hydrated = level.getBlockState(pos.below()).getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0;
        int points = lit ? (hydrated ? HYDRATED_POINTS : DRY_POINTS) : 0;

        int progress = plant.recordTick(points, lit, hydrated);
        if (progress >= state.getValue(STAGE).growthPoints()) {
            advanceStage(level, pos, state);
        }
    }

    /** Moves the plant to its next stage and starts the progress of that stage from zero. */
    private void advanceStage(Level level, BlockPos pos, BlockState state) {
        HempGrowthStage stage = state.getValue(STAGE);
        if (stage.isRipe()) {
            return;
        }

        level.setBlock(pos, state.setValue(STAGE, stage.next()), Block.UPDATE_CLIENTS);
        HempPlantBlockEntity plant = getBlockEntity(level, pos);
        if (plant != null) {
            plant.resetProgress();
        }
    }

    private static @Nullable HempPlantBlockEntity getBlockEntity(BlockGetter level, BlockPos pos) {
        return ModBlockEntities.HEMP_PLANT.getBlockEntity(level, pos);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HempPlantBlockEntity(pos, state);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return !state.getValue(STAGE).isRipe();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        advanceStage(level, pos, state);
    }

    @Override
    protected void entityInside(
            BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Ravager && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
            serverLevel.destroyBlock(pos, true, entity);
        }
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(ModItems.HEMP_SEEDS);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}
