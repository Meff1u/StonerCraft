package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Wild hemp growing in the world. VegetationBlock handles survival: it only stays on
 * blocks tagged supports_vegetation and pops off when the ground below is removed.
 *
 * The strain lives in the block state, and on the item as the hemp_strain component.
 * A brush collects one pollen of that strain; the plant then grows new pollen on random ticks.
 */
public class WildHempBlock extends VegetationBlock implements PollenSource {
    // Shared with HempPlantBlock
    public static final EnumProperty<HempStrain> STRAIN = EnumProperty.create("strain", HempStrain.class);

    // Pollen already brushed off; random ticks only run while it grows back
    public static final BooleanProperty BRUSHED = BooleanProperty.create("brushed");

    private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 14.0);
    // A random tick hits a block about every 1365 game ticks, so pollen grows back in about half a day
    private static final int POLLEN_REGROW_CHANCE = 9;

    public WildHempBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STRAIN, HempStrain.DEFAULT).setValue(BRUSHED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable String pollenRefusalKey(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getValue(BRUSHED) ? HempPollen.WILD_EXHAUSTED_KEY : null;
    }

    @Override
    public HempStrain takePollen(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(BRUSHED, true), Block.UPDATE_CLIENTS);
        return state.getValue(STRAIN);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(BRUSHED);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(POLLEN_REGROW_CHANCE) == 0) {
            level.setBlock(pos, state.setValue(BRUSHED, false), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(STRAIN, strainOf(context.getItemInHand()));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        stack.set(ModDataComponents.HEMP_STRAIN, state.getValue(STRAIN));
        return stack;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRAIN, BRUSHED);
    }

    static HempStrain strainOf(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
    }
}
