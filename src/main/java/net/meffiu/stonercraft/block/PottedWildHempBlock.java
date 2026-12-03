package net.meffiu.stonercraft.block;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Wild hemp in a vanilla flower pot, purely decorative. It keeps the strain in the block state,
 * like the plant itself, and gives it back when taken out, broken or picked.
 */
public class PottedWildHempBlock extends FlowerPotBlock {
    public PottedWildHempBlock(Properties properties) {
        super(ModBlocks.WILD_HEMP, properties);
        registerDefaultState(stateDefinition.any().setValue(WildHempBlock.STRAIN, HempStrain.DEFAULT));
    }

    /**
     * The vanilla empty pot always places the default state of the potted block, which would lose
     * the strain, so planting wild hemp is handled here before the pot sees the click.
     */
    public static void registerPlanting() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            BlockPos pos = hitResult.getBlockPos();
            if (player.isSpectator() || player.isSecondaryUseActive()
                    || !stack.is(ModBlocks.WILD_HEMP.asItem()) || !level.getBlockState(pos).is(Blocks.FLOWER_POT)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, ModBlocks.POTTED_WILD_HEMP.defaultBlockState()
                        .setValue(WildHempBlock.STRAIN, WildHempBlock.strainOf(stack)));
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                player.awardStat(Stats.POT_FLOWER);
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        ItemStack plant = withStrain(new ItemStack(ModBlocks.WILD_HEMP), state);
        if (!player.addItem(plant)) {
            player.drop(plant, false, Prediction.PREDICTED);
        }
        level.setBlockAndUpdate(pos, Blocks.FLOWER_POT.defaultBlockState());
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return withStrain(super.getCloneItemStack(level, pos, state, includeData), state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WildHempBlock.STRAIN);
    }

    private static ItemStack withStrain(ItemStack stack, BlockState state) {
        stack.set(ModDataComponents.HEMP_STRAIN, state.getValue(WildHempBlock.STRAIN));
        return stack;
    }
}
