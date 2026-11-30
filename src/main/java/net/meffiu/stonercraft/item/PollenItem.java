package net.meffiu.stonercraft.item;

import java.util.function.Consumer;

import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.entity.HempPlantBlockEntity;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * Pollinates a flowering hemp plant (either half) with the pollen's strain. The ripe plant then
 * gives more seeds, fathered by that strain; pollinating again replaces the earlier pollen.
 */
public class PollenItem extends Item {
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.hemp_pollen";

    public PollenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockState clicked = level.getBlockState(context.getClickedPos());
        if (!(clicked.getBlock() instanceof HempPlantBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (!HempPlantBlock.stageOf(clicked).isBlooming()) {
            if (!level.isClientSide() && player != null) {
                player.sendOverlayMessage(Component.translatable(HempPollen.NOT_FLOWERING_KEY));
            }
            return InteractionResult.CONSUME;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        HempPlantBlockEntity plant = ModBlockEntities.HEMP_PLANT.getBlockEntity(level, HempPlantBlock.lowerPos(context.getClickedPos(), clicked));
        if (plant == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        plant.pollinate(stack.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT));
        stack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        stack.shrink(1);

        BlockPos pos = context.getClickedPos();
        Vec3 hit = context.getClickLocation();
        serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, hit.x, hit.y, hit.z, 12, 0.3, 0.3, 0.3, 0.0);
        level.playSound(null, pos, SoundEvents.SPORE_BLOSSOM_HIT, SoundSource.BLOCKS, 1.0f, 1.0f);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }
}
