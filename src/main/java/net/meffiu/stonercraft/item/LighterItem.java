package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.effect.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * A petrol lighter: lights what flint and steel lights, but burns petrol instead of wearing out.
 * Empty, it only sparks; blaze powder in the crafting grid fills it up again.
 */
public class LighterItem extends Item {
    public static final int MAX_FUEL = 128;
    public static final String TOOLTIP_KEY = "tooltip.stonercraft.lighter";
    public static final String FUEL_KEY = "tooltip.stonercraft.lighter.fuel";
    public static final String EMPTY_MESSAGE_KEY = "message.stonercraft.lighter_empty";

    private static final int BAR_COLOR = 0xE8C048;

    public LighterItem(Properties properties) {
        super(properties);
    }

    public static int fuel(ItemStack lighter) {
        return lighter.getOrDefault(ModDataComponents.LIGHTER_FUEL, MAX_FUEL);
    }

    public static boolean hasFuel(ItemStack lighter) {
        return fuel(lighter) > 0;
    }

    /** One lighting's worth of petrol; nothing in creative. */
    public static void burn(ItemStack lighter, LivingEntity user) {
        if (user instanceof Player player && player.hasInfiniteMaterials()) {
            return;
        }
        lighter.set(ModDataComponents.LIGHTER_FUEL, Math.max(0, fuel(lighter) - 1));
    }

    /** The empty lighter's dry spark, and a reminder of what it needs. */
    public static InteractionResult sparkEmpty(Level level, Player player) {
        // Runs on both sides: the server skips the player, whose client plays it at once
        playSound(level, player, player, ModSounds.LIGHTER_STRIKE, 0.4f, 0.6f);
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(EMPTY_MESSAGE_KEY));
        }
        return InteractionResult.FAIL;
    }

    /** Lighter sounds are pitched up from their vanilla stand-ins; {@code except} is the player whose client already plays it. */
    private static void playSound(Level level, LivingEntity user, @Nullable Player except, SoundEvent sound, float volume, float pitch) {
        level.playSound(except, user.getX(), user.getY(), user.getZ(), sound,
                user.getSoundSource(), volume, pitch + level.getRandom().nextFloat() * 0.1f);
    }

    // The lid, wheel and lid again during a held use: played by the server only, so everyone hears them, the user too
    public static void playOpen(Level level, LivingEntity user) {
        playSound(level, user, null, ModSounds.LIGHTER_OPEN, 0.5f, 1.9f);
    }

    public static void playStrike(Level level, LivingEntity user) {
        playSound(level, user, null, ModSounds.LIGHTER_STRIKE, 0.7f, 1.3f);
    }

    public static void playClose(Level level, LivingEntity user) {
        playSound(level, user, null, ModSounds.LIGHTER_CLOSE, 0.5f, 1.8f);
    }

    // Same as flint and steel, petrol instead of durability
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack lighter = context.getItemInHand();
        boolean lightable = CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state);
        BlockPos firePos = pos.relative(context.getClickedFace());
        if (!lightable && !BaseFireBlock.canBePlacedAt(level, firePos, context.getHorizontalDirection())) {
            return InteractionResult.FAIL;
        }
        if (player != null && !hasFuel(lighter)) {
            return sparkEmpty(level, player);
        }
        if (lightable) {
            level.playSound(player, pos, ModSounds.LIGHTER_STRIKE, SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.4f + 1.1f);
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        } else {
            level.playSound(player, firePos, ModSounds.LIGHTER_STRIKE, SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.4f + 1.1f);
            level.setBlock(firePos, BaseFireBlock.getState(level, firePos), 11);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, firePos, lighter);
            }
        }
        if (player != null && !level.isClientSide()) {
            burn(lighter, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(FUEL_KEY, fuel(stack), MAX_FUEL).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return fuel(stack) < MAX_FUEL;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.clamp(Math.round(13.0f * fuel(stack) / MAX_FUEL), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
