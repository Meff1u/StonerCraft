package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.effect.Smoking;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.base.SimpleEnergyItem;

/**
 * A battery vaporizer: one dried flower gives more puffs than a joint and a clean one never makes
 * the user cough, but every puff takes energy and leaves residue to brush out. The flower is loaded
 * like a bundle (dropped onto the item in the inventory), or from the other hand by holding use. The battery lives in Team Reborn Energy's item component, so chargers from other
 * mods fill it too.
 */
public class VaporizerItem extends Item implements SimpleEnergyItem {
    public static final long CAPACITY = 8000;
    // 40 puffs on a full battery
    public static final long ENERGY_PER_PUFF = 200;
    // The battery sets the pace on any charger, ours or another mod's: a full charge takes 100 s
    public static final long MAX_INPUT = 4;
    public static final int PUFFS_PER_FLOWER = 6;
    // Three flowers
    public static final int PUFFS_UNTIL_DIRTY = 18;

    public static final String TOOLTIP_KEY = "tooltip.stonercraft.vaporizer";
    public static final String BATTERY_KEY = "tooltip.stonercraft.vaporizer.battery";
    public static final String CHAMBER_KEY = "tooltip.stonercraft.vaporizer.chamber";
    public static final String CHAMBER_EMPTY_KEY = "tooltip.stonercraft.vaporizer.chamber_empty";
    public static final String PUFFS_LEFT_KEY = "tooltip.stonercraft.vaporizer.puffs_left";
    public static final String DIRTY_KEY = "tooltip.stonercraft.vaporizer.dirty";
    public static final String EMPTY_CHAMBER_MESSAGE_KEY = "message.stonercraft.vaporizer_empty_chamber";
    public static final String BATTERY_EMPTY_MESSAGE_KEY = "message.stonercraft.vaporizer_battery_empty";

    public static final int PUFF_TICKS = 24;
    // Loading from the other hand: mouthpiece off, flower in, mouthpiece back on. The item model and the
    // vaporizer_load animation follow these ticks
    public static final int LOAD_TICKS = 30;
    public static final int LOAD_OPEN_TICK = 3;
    public static final int LOAD_DROP_TICK = 13;
    public static final int LOAD_CLOSE_TICK = 20;
    // Long enough to tell loading and the first puff apart; a held use key then goes on to the puff
    private static final int LOAD_COOLDOWN = 10;
    private static final int PUFF_COOLDOWN = 20;
    private static final int HEAT_INTERVAL = 6;
    private static final int VAPOR_PARTICLES = 6;
    private static final int COUGH_PARTICLES = 12;
    private static final int BAR_COLOR = 0x5CD6E0;

    public VaporizerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack vaporizer = player.getItemInHand(hand);
        InteractionHand otherHand = JointItem.opposite(hand);
        ItemStack other = player.getItemInHand(otherHand);
        if (isDirty(vaporizer) && other.is(Items.BRUSH)) {
            clean(vaporizer, player);
            other.hurtAndBreak(1, player, otherHand);
            return InteractionResult.SUCCESS;
        }
        VaporizerChamber chamber = vaporizer.get(ModDataComponents.VAPORIZER_CHAMBER);
        if (chamber == null) {
            // Dried flower in the other hand loads the empty chamber while use is held, like rolling paper
            if (canLoad(other)) {
                player.startUsingItem(hand);
                return InteractionResult.CONSUME;
            }
            return fail(level, player, EMPTY_CHAMBER_MESSAGE_KEY);
        }
        if (getStoredEnergy(vaporizer) < ENERGY_PER_PUFF && !player.hasInfiniteMaterials()) {
            return fail(level, player, BATTERY_EMPTY_MESSAGE_KEY);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult fail(Level level, Player player, String messageKey) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(messageKey));
        }
        return InteractionResult.FAIL;
    }

    /** An empty chamber can only be in use while it is being loaded. */
    public static boolean isLoading(ItemStack vaporizer) {
        return !vaporizer.has(ModDataComponents.VAPORIZER_CHAMBER);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return isLoading(stack) ? LOAD_TICKS : PUFF_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // The body animation comes from the client (client.animation)
        return ItemUseAnimation.NONE;
    }

    // Only a quiet hiss while the chamber heats: nothing burns, and the vapour shows when it is breathed out
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (isLoading(stack)) {
            playLoadingSound(serverLevel, user, LOAD_TICKS - ticksRemaining);
            return;
        }
        if (ticksRemaining % HEAT_INTERVAL != 0) {
            return;
        }
        serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.FIRE_EXTINGUISH, user.getSoundSource(), 0.08f, 1.8f + serverLevel.getRandom().nextFloat() * 0.2f);
    }

    private static void playLoadingSound(ServerLevel level, LivingEntity user, int tick) {
        if (tick == LOAD_OPEN_TICK) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.SPYGLASS_USE, user.getSoundSource(), 0.6f, 1.4f);
        } else if (tick == LOAD_DROP_TICK) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BUNDLE_INSERT, user.getSoundSource(), 0.8f,
                    0.8f + level.getRandom().nextFloat() * 0.4f);
        } else if (tick == LOAD_CLOSE_TICK) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.SPYGLASS_STOP_USING, user.getSoundSource(), 0.6f, 1.4f);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        VaporizerChamber chamber = stack.get(ModDataComponents.VAPORIZER_CHAMBER);
        if (chamber == null) {
            finishLoading(stack, level, user);
            return stack;
        }
        boolean infinite = user instanceof Player player && player.hasInfiniteMaterials();
        if (level instanceof ServerLevel serverLevel) {
            if (!infinite && !tryUseEnergy(stack, ENERGY_PER_PUFF)) {
                return stack;
            }
            HighEffects.applyPuff(user, chamber.createFlower());
            // Vapour instead of smoke; only a dirty chamber makes it harsh
            Smoking.puff(serverLevel, user, chamber.createFlower(),
                    isDirty(stack) ? Smoking.Tool.DIRTY_VAPORIZER : Smoking.Tool.VAPORIZER,
                    VAPOR_PARTICLES, COUGH_PARTICLES, ModParticles.VAPOUR);
            stack.set(ModDataComponents.VAPORIZER_RESIDUE, Math.min(PUFFS_UNTIL_DIRTY, residue(stack) + 1));
            stack.set(ModDataComponents.VAPORIZER_CHAMBER, chamber.puffsLeft() > 1
                    ? new VaporizerChamber(chamber.flower(), chamber.puffsLeft() - 1)
                    : null);
        }
        if (user instanceof Player player) {
            player.getCooldowns().addCooldown(stack, PUFF_COOLDOWN);
        }
        return stack;
    }

    private static void finishLoading(ItemStack vaporizer, Level level, LivingEntity user) {
        if (!(user instanceof Player player)) {
            return;
        }
        // Checked again: the other hand may have changed while use was held
        ItemStack other = player.getItemInHand(JointItem.opposite(player.getUsedItemHand()));
        if (!level.isClientSide() && canLoad(other)) {
            vaporizer.set(ModDataComponents.VAPORIZER_CHAMBER, VaporizerChamber.fresh(other));
            other.consume(1, player);
        }
        player.getCooldowns().addCooldown(vaporizer, LOAD_COOLDOWN);
    }

    /** A dried flower carried by the cursor dropped onto the vaporizer loads it; right-click with an empty cursor unloads. */
    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem) {
        if (clickAction == ClickAction.PRIMARY && other.is(Items.BRUSH) && isDirty(self) && slot.allowModification(player)) {
            clean(self, player);
            wearBrush(other, player);
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.PRIMARY && canLoad(other)) {
            if (slot.allowModification(player) && !self.has(ModDataComponents.VAPORIZER_CHAMBER)) {
                self.set(ModDataComponents.VAPORIZER_CHAMBER, VaporizerChamber.fresh(other));
                other.shrink(1);
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            ItemStack taken = unload(self);
            if (taken.isEmpty() || !slot.allowModification(player)) {
                return false;
            }
            carriedItem.set(taken);
            playRemoveSound(player);
            broadcastChanges(player);
            return true;
        }
        return false;
    }

    /** The vaporizer carried by the cursor clicked onto a dried flower loads it; right-click on an empty slot unloads. */
    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
        ItemStack other = slot.getItem();
        if (clickAction == ClickAction.PRIMARY && other.is(Items.BRUSH) && isDirty(self) && slot.allowModification(player)) {
            clean(self, player);
            wearBrush(other, player);
            slot.setChanged();
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.PRIMARY && canLoad(other)) {
            if (!self.has(ModDataComponents.VAPORIZER_CHAMBER)) {
                ItemStack taken = slot.safeTake(1, 1, player);
                if (!taken.isEmpty()) {
                    self.set(ModDataComponents.VAPORIZER_CHAMBER, VaporizerChamber.fresh(taken));
                    playInsertSound(player);
                }
            } else {
                playInsertFailSound(player);
            }
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            ItemStack taken = unload(self);
            if (taken.isEmpty()) {
                return false;
            }
            ItemStack remainder = slot.safeInsert(taken);
            if (!remainder.isEmpty()) {
                // The slot refused it, so the flower goes back in
                self.set(ModDataComponents.VAPORIZER_CHAMBER, VaporizerChamber.fresh(remainder));
            } else {
                playRemoveSound(player);
            }
            broadcastChanges(player);
            return true;
        }
        return false;
    }

    private static boolean canLoad(ItemStack stack) {
        return stack.is(ModItems.DRIED_HEMP_FLOWER);
    }

    /** Takes the flower back out, but only before the first puff, like the bong. */
    private static ItemStack unload(ItemStack vaporizer) {
        VaporizerChamber chamber = vaporizer.get(ModDataComponents.VAPORIZER_CHAMBER);
        if (chamber == null || !chamber.isUntouched()) {
            return ItemStack.EMPTY;
        }
        vaporizer.remove(ModDataComponents.VAPORIZER_CHAMBER);
        return chamber.createFlower();
    }

    private static int residue(ItemStack vaporizer) {
        return vaporizer.getOrDefault(ModDataComponents.VAPORIZER_RESIDUE, 0);
    }

    private static boolean isDirty(ItemStack vaporizer) {
        return residue(vaporizer) >= PUFFS_UNTIL_DIRTY;
    }

    private static void clean(ItemStack vaporizer, Player player) {
        vaporizer.remove(ModDataComponents.VAPORIZER_RESIDUE);
        player.playSound(SoundEvents.BRUSH_GENERIC, 1.0f, 1.0f);
    }

    private static void wearBrush(ItemStack brush, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            brush.hurtAndBreak(1, serverPlayer.level(), serverPlayer, item -> {
            });
        }
    }

    private static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + entity.level().getRandom().nextFloat() * 0.4f);
    }

    private static void playInsertFailSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0f, 1.0f);
    }

    private static void playRemoveSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + entity.level().getRandom().nextFloat() * 0.4f);
    }

    private static void broadcastChanges(Player player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu != null) {
            menu.slotsChanged(player.getInventory());
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(BATTERY_KEY, getStoredEnergy(stack), CAPACITY).withStyle(ChatFormatting.GRAY));
        builder.accept(chamberLine(stack.get(ModDataComponents.VAPORIZER_CHAMBER)));
        if (isDirty(stack)) {
            builder.accept(Component.translatable(DIRTY_KEY).withStyle(ChatFormatting.GOLD));
        }
        builder.accept(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    private static Component chamberLine(@Nullable VaporizerChamber chamber) {
        if (chamber == null) {
            return Component.translatable(CHAMBER_KEY, Component.translatable(CHAMBER_EMPTY_KEY)).withStyle(ChatFormatting.GRAY);
        }
        ItemStack flower = chamber.createFlower();
        Component genetics = HempStrain.geneticsName(
                flower.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT), flower.get(ModDataComponents.HEMP_FATHER));
        Component quality = flower.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW).displayName();
        Component puffs = Component.translatable(PUFFS_LEFT_KEY, chamber.puffsLeft(), PUFFS_PER_FLOWER);
        return Component.translatable(CHAMBER_KEY, Component.empty().append(genetics).append(", ").append(quality).append(", ").append(puffs))
                .withStyle(ChatFormatting.GRAY);
    }

    // The bar always shows the battery, so an empty one is easy to spot
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getStoredEnergy(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public long getEnergyCapacity(ItemStack stack) {
        return CAPACITY;
    }

    @Override
    public long getEnergyMaxInput(ItemStack stack) {
        return MAX_INPUT;
    }

    // A vaporizer is not a battery for other devices
    @Override
    public long getEnergyMaxOutput(ItemStack stack) {
        return 0;
    }
}
