package net.meffiu.stonercraft.block;

import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Wild hemp growing in the world. VegetationBlock handles survival: it only stays on
 * blocks tagged supports_vegetation and pops off when the ground below is removed.
 *
 * The strain lives in the block state, and on the item as the hemp_strain component.
 */
public class WildHempBlock extends VegetationBlock {
    // Shared with HempPlantBlock
    public static final EnumProperty<HempStrain> STRAIN = EnumProperty.create("strain", HempStrain.class);

    private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 14.0);

    public WildHempBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STRAIN, HempStrain.DEFAULT));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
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
        builder.add(STRAIN);
    }

    static HempStrain strainOf(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
    }
}
