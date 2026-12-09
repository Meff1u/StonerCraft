package net.meffiu.stonercraft.item;

import net.meffiu.stonercraft.block.PollenSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Collecting hemp pollen with a vanilla brush (hooked in by BrushItemMixin). */
public final class HempPollen {
    public static final String NOT_FLOWERING_KEY = "message.stonercraft.pollen.not_flowering";
    public static final String PLANT_EXHAUSTED_KEY = "message.stonercraft.pollen.plant_exhausted";
    public static final String WILD_EXHAUSTED_KEY = "message.stonercraft.pollen.wild_exhausted";

    // Brush strokes land every 10 ticks starting at tick 5, so this is the end of the second stroke
    public static final int BRUSH_TICKS = 15;
    // A cultivated plant gives this much pollen over its life; wild hemp gives one and grows it back
    public static final int POLLEN_PER_PLANT = 3;

    private HempPollen() {
    }

    /**
     * Called on the server when the brush has been working on a block for {@link #BRUSH_TICKS}.
     * Returns whether the block was a pollen source, so the brushing should stop.
     */
    public static boolean brush(ServerLevel level, Player player, ItemStack brush, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PollenSource source)) {
            return false;
        }

        String refusal = source.pollenRefusalKey(level, pos, state);
        if (refusal != null) {
            player.sendOverlayMessage(Component.translatable(refusal));
            return true;
        }

        ItemStack pollen = new ItemStack(ModItems.HEMP_POLLEN);
        pollen.set(ModDataComponents.HEMP_STRAIN, source.takePollen(level, pos, state));
        Block.popResourceFromFace(level, pos, hit.getDirection(), pollen);
        level.playSound(null, pos, SoundEvents.SPORE_BLOSSOM.hitSound().orElseThrow(), SoundSource.BLOCKS, 1.0f, 1.2f);
        brush.hurtAndBreak(1, player, player.getUsedItemHand());
        return true;
    }
}
