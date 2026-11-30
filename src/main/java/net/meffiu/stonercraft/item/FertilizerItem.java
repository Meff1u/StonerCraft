package net.meffiu.stonercraft.item;

import net.meffiu.stonercraft.block.entity.HempPlantData;
import net.meffiu.stonercraft.block.entity.HempPlantHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;

/** Feeds a hemp plant (either half, or in a growbox) once, in the stages its {@link Fertilizer} works in. */
public class FertilizerItem extends Item {
    private final Fertilizer fertilizer;

    public FertilizerItem(Fertilizer fertilizer, Properties properties) {
        super(properties);
        this.fertilizer = fertilizer;
    }

    public Fertilizer fertilizer() {
        return fertilizer;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        HempPlantHolder holder = HempPlantHolder.find(level, context.getClickedPos());
        if (holder == null) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();

        if (!fertilizer.appliesTo(holder.stage())) {
            if (!level.isClientSide() && player != null) {
                player.sendOverlayMessage(Component.translatable(fertilizer.wrongStageKey()));
            }
            return InteractionResult.CONSUME;
        }
        // The client does not know whether the plant was fed already, so the server decides
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        HempPlantData plant = holder.plantData();
        if (plant.isFed(fertilizer)) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable(Fertilizer.ALREADY_FED_KEY));
            }
            return InteractionResult.CONSUME;
        }

        plant.feed(fertilizer);
        ItemStack stack = context.getItemInHand();
        stack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        stack.shrink(1);
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, context.getClickedPos(), 15);
        return InteractionResult.SUCCESS_SERVER;
    }
}
