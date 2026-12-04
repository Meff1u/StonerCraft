package net.meffiu.stonercraft.block;

import java.util.function.Function;

import net.meffiu.stonercraft.block.entity.HempPlantBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Cultivated hemp. Grows through {@link HempGrowthStage}s on random ticks, collecting growth
 * points from light and water. Bad conditions only slow it down or pause it, it never dies.
 *
 * From late vegetation the plant is two blocks tall. The lower half ticks, holds the block
 * entity and drops the loot; the upper half mirrors its stage. Breaking either half removes both.
 *
 * The strain is a block state (taken from the seeds), so the loot table can scale the harvest by it.
 * It is the mother strain; the father of a hybrid is kept in the block entity.
 *
 * A grow pot is lower than a block, so a plant in one is drawn that much lower ({@link #POTTED}).
 */
public class HempPlantBlock extends VegetationBlock implements BonemealableBlock, EntityBlock, PollenSource {
    // A vanilla age property (one value per growth stage), so tools like Jade can read the progress
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<HempStrain> STRAIN = WildHempBlock.STRAIN;
    public static final BooleanProperty POTTED = BooleanProperty.create("potted");

    private static final int HYDRATED_POINTS = 3;
    public static final int LED_BONUS_POINTS = 1;
    public static final int LED_SPEED_PERCENT = 100 * LED_BONUS_POINTS / HYDRATED_POINTS;
    private static final int DRY_POINTS = 1;
    private static final double SHAPE_WIDTH = 12.0;
    private static final int POT_SINK = 16 - GrowPotBlock.HEIGHT;
    // A small plant in a pot stands wholly below its block; its outline reaches in so it can still be aimed at
    private static final int MIN_POTTED_TOP = 2;

    private final Function<BlockState, VoxelShape> shapes = makeShapes();

    public HempPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(AGE, HempGrowthStage.GERMINATION.age())
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(STRAIN, HempStrain.DEFAULT)
                .setValue(POTTED, false));
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        return getShapeForEachState(state -> {
            int height = stageOf(state).height();
            int sink = state.getValue(POTTED) ? POT_SINK : 0;
            return switch (state.getValue(HALF)) {
                case LOWER -> Block.column(SHAPE_WIDTH, -sink,
                        Math.max(Math.min(16, height) - sink, sink > 0 ? MIN_POTTED_TOP : 0));
                case UPPER -> Block.column(SHAPE_WIDTH, -sink, Math.max(0, height - 16) - sink);
            };
        });
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.apply(state);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        // The grow pot is not in the vanilla tag, so only hemp can be planted in it
        return state.is(BlockTags.SUPPORTS_CROPS) || state.getBlock() instanceof GrowPotBlock;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (isLower(state)) {
            return super.canSurvive(state, level, pos);
        }
        return isLower(level.getBlockState(pos.below()));
    }

    // Same rule as DoublePlantBlock: a half without its partner turns into air. That destroys the
    // block with drops, and since only the lower half has loot, the harvest drops exactly once.
    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (stageOf(state).isDouble()) {
            boolean lower = isLower(state);
            Direction towardsPartner = lower ? Direction.UP : Direction.DOWN;
            if (directionToNeighbour == towardsPartner
                    && !(neighbourState.is(this) && neighbourState.getValue(HALF) != state.getValue(HALF))) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        if (!updated.is(this)) {
            return updated;
        }
        // Checked on any neighbour change, which also lowers plants potted before this property existed
        BlockState below = level.getBlockState(pos.below());
        boolean potted = isLower(updated) ? below.getBlock() instanceof GrowPotBlock : below.is(this) && below.getValue(POTTED);
        return updated.setValue(POTTED, potted);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        // Ripe plants no longer grow, but one in a pot from before POTTED existed still has to move down
        return isLower(state) && (!stageOf(state).isRipe() || !state.getValue(POTTED));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POTTED) && level.getBlockState(pos.below()).getBlock() instanceof GrowPotBlock) {
            state = state.setValue(POTTED, true);
            // The upper half copies it through its shape update
            level.setBlockAndUpdate(pos, state);
        }
        // The growth speed multiplier changes how many steps a random tick runs, never what one step does
        int steps = ServerConfig.get(level).growthSteps(random);
        for (int step = 0; step < steps; step++) {
            BlockState current = level.getBlockState(pos);
            HempPlantBlockEntity plant = getBlockEntity(level, pos);
            if (!current.is(this) || plant == null || stageOf(current).isRipe()) {
                return;
            }
            growStep(level, pos, current, plant);
        }
    }

    private void growStep(ServerLevel level, BlockPos pos, BlockState state, HempPlantBlockEntity plant) {
        GrowthLight light = GrowthLight.of(level, pos);
        BlockPos soilPos = pos.below();
        BlockState soil = collectRain(level, soilPos, level.getBlockState(soilPos));
        int potWater = soil.getValueOrElse(GrowPotBlock.WATER, 0);
        boolean hydrated = potWater > 0 || soil.getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0;
        int points = light.canGrow() ? (hydrated ? HYDRATED_POINTS : DRY_POINTS) : 0;

        if (light == GrowthLight.LED) {
            points += LED_BONUS_POINTS;
        }

        // A plant without room to grow up keeps collecting progress and moves on once there is space
        int progress = plant.recordTick(points, light.isGood(), hydrated, soil.getBlock() instanceof GrowPotBlock);
        // The plant only drinks while it grows
        if (potWater > 0 && light.canGrow() && plant.drinkFromPot(GrowPotBlock.TICKS_PER_LEVEL)) {
            level.setBlockAndUpdate(soilPos, soil.setValue(GrowPotBlock.WATER, potWater - 1));
        }
        int surplus = progress - requiredPoints(state, plant);
        if (surplus >= 0 && canAdvance(level, pos, state)) {
            // Carried over, or whole growth ticks would swallow what fertilizers and the LED panel save.
            // Capped below one tick (none in the dark), so a plant that waited for room does not bank progress.
            advanceStage(level, pos, state, points > 0 ? Math.min(surplus, points - 1) : 0);
        }
    }

    // A pot under the open sky gains a water level on each tick of its plant while it rains
    private static BlockState collectRain(ServerLevel level, BlockPos soilPos, BlockState soil) {
        if (!(soil.getBlock() instanceof GrowPotBlock) || soil.getValue(GrowPotBlock.WATER) == GrowPotBlock.MAX_WATER
                || level.precipitationAt(soilPos.above()) != Biome.Precipitation.RAIN) {
            return soil;
        }
        BlockState wetter = soil.setValue(GrowPotBlock.WATER, soil.getValue(GrowPotBlock.WATER) + 1);
        level.setBlockAndUpdate(soilPos, wetter);
        return wetter;
    }

    // The plant covers its pot, so a water bucket used on either half goes into the pot
    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockPos soilPos = lowerPos(pos, state).below();
        if (stack.is(Items.WATER_BUCKET) && level.getBlockState(soilPos).getBlock() instanceof GrowPotBlock) {
            return GrowPotBlock.pourBucket(stack, level, soilPos, player, hand);
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Why the plant (given by its lower half) is not growing right now, or null when it grows. */
    public @Nullable GrowthPause growthPause(LevelReader level, BlockPos lowerPos, BlockState lowerState, HempPlantBlockEntity plant) {
        if (stageOf(lowerState).isRipe()) {
            return null;
        }
        if (plant.plantData().getProgress() >= requiredPoints(lowerState, plant) && !canAdvance(level, lowerPos, lowerState)) {
            return GrowthPause.NO_ROOM;
        }
        return GrowthLight.of(level, lowerPos).canGrow() ? null : GrowthPause.TOO_DARK;
    }

    /** Whether the plant (given by its lower half) can move to the next stage right now. */
    private boolean canAdvance(LevelReader level, BlockPos lowerPos, BlockState lowerState) {
        HempGrowthStage stage = stageOf(lowerState);
        if (stage.isRipe()) {
            return false;
        }
        if (!stage.next().isDouble()) {
            return true;
        }

        BlockPos upperPos = lowerPos.above();
        if (!level.isInsideBuildHeight(upperPos)) {
            return false;
        }
        BlockState above = level.getBlockState(upperPos);
        return above.isAir() || above.is(this);
    }

    /** Moves the plant to its next stage, grows the upper half if needed, and restarts the stage progress. */
    private void advanceStage(Level level, BlockPos lowerPos, BlockState lowerState, int carriedProgress) {
        HempGrowthStage next = stageOf(lowerState).next();
        BlockState newLower = lowerState.setValue(AGE, next.age())
                .setValue(POTTED, level.getBlockState(lowerPos.below()).getBlock() instanceof GrowPotBlock);

        level.setBlock(lowerPos, newLower, Block.UPDATE_CLIENTS);
        if (next.isDouble()) {
            level.setBlockAndUpdate(lowerPos.above(), newLower.setValue(HALF, DoubleBlockHalf.UPPER));
        }

        HempPlantBlockEntity plant = getBlockEntity(level, lowerPos);
        if (plant != null) {
            plant.plantData().resetProgress(carriedProgress);
        }
    }

    private static int requiredPoints(BlockState state, HempPlantBlockEntity plant) {
        StrainTraits traits = StrainTraits.of(state.getValue(STRAIN), plant.plantData().getFather());
        return stageOf(state).requiredPoints(traits, plant.plantData().fedFertilizers());
    }

    public static HempGrowthStage stageOf(BlockState state) {
        return HempGrowthStage.byAge(state.getValue(AGE));
    }

    private static boolean isLower(BlockState state) {
        return state.getBlock() instanceof HempPlantBlock && state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    /** Position of the lower half of the plant this half belongs to. */
    public static BlockPos lowerPos(BlockPos pos, BlockState state) {
        return isLower(state) ? pos : pos.below();
    }

    private static @Nullable HempPlantBlockEntity getBlockEntity(BlockGetter level, BlockPos pos) {
        return ModBlockEntities.HEMP_PLANT.getBlockEntity(level, pos);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isLower(state) ? new HempPlantBlockEntity(pos, state) : null;
    }

    @Override
    public @Nullable String pollenRefusalKey(BlockGetter level, BlockPos pos, BlockState state) {
        if (!stageOf(state).isBlooming()) {
            return HempPollen.NOT_FLOWERING_KEY;
        }
        HempPlantBlockEntity plant = getBlockEntity(level, lowerPos(pos, state));
        return plant == null || plant.plantData().getPollenTaken() >= HempPollen.POLLEN_PER_PLANT ? HempPollen.PLANT_EXHAUSTED_KEY : null;
    }

    // Pollen carries only the mother, so a hybrid's pollen is its mother strain
    @Override
    public HempStrain takePollen(ServerLevel level, BlockPos pos, BlockState state) {
        HempPlantBlockEntity plant = getBlockEntity(level, lowerPos(pos, state));
        if (plant != null) {
            plant.plantData().takePollen();
        }
        return state.getValue(STRAIN);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        boolean potted = context.getLevel().getBlockState(context.getClickedPos().below()).getBlock() instanceof GrowPotBlock;
        return state.setValue(STRAIN, WildHempBlock.strainOf(context.getItemInHand())).setValue(POTTED, potted);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos lower = lowerPos(pos, state);
        BlockState lowerState = level.getBlockState(lower);
        return isLower(lowerState) && canAdvance(level, lower, lowerState);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos lower = lowerPos(pos, state);
        BlockState lowerState = level.getBlockState(lower);
        if (isLower(lowerState) && canAdvance(level, lower, lowerState)) {
            advanceStage(level, lower, lowerState, 0);
        }
    }

    // In creative the lower half must vanish without dropping the harvest (as in DoublePlantBlock)
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.preventsBlockDrops() && !isLower(state)) {
            BlockPos lower = pos.below();
            BlockState lowerState = level.getBlockState(lower);
            if (isLower(lowerState)) {
                level.setBlock(lower, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, lower, Block.getId(lowerState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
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
        ItemStack seeds = new ItemStack(ModItems.HEMP_SEEDS);
        seeds.set(ModDataComponents.HEMP_STRAIN, state.getValue(STRAIN));
        HempPlantBlockEntity plant = getBlockEntity(level, lowerPos(pos, state));
        if (plant != null && plant.plantData().getFather() != null) {
            seeds.set(ModDataComponents.HEMP_FATHER, plant.plantData().getFather());
        }
        return seeds;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, HALF, STRAIN, POTTED);
    }

    public enum GrowthPause {
        TOO_DARK("too_dark"),
        NO_ROOM("no_room");

        private final String name;

        GrowthPause(String name) {
            this.name = name;
        }

        public String translationKey() {
            return "growth_pause.stonercraft." + name;
        }
    }
}
