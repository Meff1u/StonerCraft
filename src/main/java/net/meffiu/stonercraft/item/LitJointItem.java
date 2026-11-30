package net.meffiu.stonercraft.item;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meffiu.stonercraft.effect.HighEffects;
import net.meffiu.stonercraft.network.CoughPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A burning joint: hold use to take a puff, it goes out on its own if left alone. */
public class LitJointItem extends Item {
    private static final int PUFF_TICKS = 24;
    private static final int PUFF_COOLDOWN = 20;
    private static final int BURN_OUT_TICKS = 30 * 20;
    private static final int IDLE_SMOKE_INTERVAL = 10;
    private static final int INHALE_INTERVAL = 6;
    // Coughing only on the first puff; harsher smoke from worse flowers
    private static final float COUGH_CHANCE_LOW = 0.4f;
    private static final float COUGH_CHANCE_MEDIUM = 0.2f;
    private static final float COUGH_CHANCE_HIGH = 0.05f;

    public LitJointItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // A joint left in a chest never ticked, so check here as well
        if (isBurntOut(stack, level, player)) {
            playExtinguish(level, player, player);
            return InteractionResult.SUCCESS.heldItemTransformedTo(extinguish(stack));
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return PUFF_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (!(level instanceof ServerLevel serverLevel) || ticksRemaining % INHALE_INTERVAL != 0) {
            return;
        }
        Vec3 tip = mouth(user).add(user.getLookAngle().scale(0.2));
        serverLevel.sendParticles(ParticleTypes.SMOKE, tip.x, tip.y, tip.z, 1, 0.02, 0.02, 0.02, 0.005);
        serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.CAMPFIRE_CRACKLE, user.getSoundSource(), 0.4f, 1.4f + serverLevel.getRandom().nextFloat() * 0.3f);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingTime) {
        if (level instanceof ServerLevel serverLevel) {
            Vec3 mouth = mouth(user);
            serverLevel.sendParticles(ParticleTypes.SMOKE, mouth.x, mouth.y, mouth.z, 3, 0.05, 0.05, 0.05, 0.01);
        }
        return false;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        int puffs = JointItem.puffs(stack);
        if (level instanceof ServerLevel serverLevel) {
            HempQuality quality = stack.getOrDefault(ModDataComponents.HEMP_QUALITY, HempQuality.LOW);
            HighEffects.applyPuff(user, stack.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT), quality, puffs);
            boolean cough = puffs == 0 && serverLevel.getRandom().nextFloat() < coughChance(quality);
            exhale(serverLevel, user, cough);
            if (cough) {
                cough(serverLevel, user);
            }
        }
        if (user instanceof Player player) {
            player.getCooldowns().addCooldown(stack, PUFF_COOLDOWN);
        }
        if (puffs + 1 >= JointItem.MAX_PUFFS) {
            return ItemStack.EMPTY;
        }
        stack.set(ModDataComponents.JOINT_PUFFS, puffs + 1);
        stack.set(ModDataComponents.LAST_PUFF, level.getGameTime());
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof LivingEntity living && living.getUseItem() == stack) {
            return;
        }
        if (isBurntOut(stack, level, owner)) {
            replace(owner, stack, slot, extinguish(stack));
            playExtinguish(level, owner, null);
            return;
        }
        // Lit joints from the creative tab or commands start burning when first seen
        if (!stack.has(ModDataComponents.LAST_PUFF)) {
            stack.set(ModDataComponents.LAST_PUFF, level.getGameTime());
        }
        if ((slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND)
                && (level.getGameTime() + owner.getId()) % IDLE_SMOKE_INTERVAL == 0) {
            Vec3 hand = owner.getEyePosition().add(owner.getLookAngle().scale(0.4)).add(0.0, -0.45, 0.0);
            level.sendParticles(ParticleTypes.SMOKE, hand.x, hand.y, hand.z, 0, 0.0, 1.0, 0.0, 0.02);
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(JointItem.puffsLeftLine(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return JointItem.puffs(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return JointItem.barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return JointItem.barColor();
    }

    private static boolean isBurntOut(ItemStack stack, Level level, Entity holder) {
        Long lastPuff = stack.get(ModDataComponents.LAST_PUFF);
        return holder.isUnderWater() || (lastPuff != null && level.getGameTime() - lastPuff > BURN_OUT_TICKS);
    }

    /** Back to an unlit joint that keeps its strain, quality and puffs taken. */
    private static ItemStack extinguish(ItemStack lit) {
        ItemStack joint = lit.transmuteCopy(ModItems.JOINT);
        joint.remove(ModDataComponents.LAST_PUFF);
        return joint;
    }

    private static void replace(Entity owner, ItemStack stack, @Nullable EquipmentSlot slot, ItemStack replacement) {
        if (slot != null && owner instanceof LivingEntity living) {
            living.setItemSlot(slot, replacement);
            return;
        }
        if (owner instanceof Player player) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                if (inventory.getItem(i) == stack) {
                    inventory.setItem(i, replacement);
                    return;
                }
            }
        }
    }

    private static void exhale(ServerLevel level, LivingEntity user, boolean cough) {
        RandomSource random = level.getRandom();
        Vec3 mouth = mouth(user);
        Vec3 look = user.getLookAngle();
        float spread = cough ? 0.5f : 0.2f;
        int count = cough ? 16 : 10;
        // Count 0 makes the offsets a direction, so each particle drifts out of the mouth
        for (int i = 0; i < count; i++) {
            Vec3 dir = look.add((random.nextFloat() - 0.5f) * spread, (random.nextFloat() - 0.3f) * spread, (random.nextFloat() - 0.5f) * spread);
            level.sendParticles(ParticleTypes.WHITE_SMOKE, mouth.x, mouth.y, mouth.z, 0, dir.x, dir.y, dir.z, 0.04 + random.nextFloat() * 0.04);
        }
        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.FIRE_EXTINGUISH, user.getSoundSource(), 0.15f, 0.5f + random.nextFloat() * 0.2f);
    }

    private static void cough(ServerLevel level, LivingEntity user) {
        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.PANDA_SNEEZE, user.getSoundSource(), 0.8f, 0.7f + level.getRandom().nextFloat() * 0.15f);
        if (user instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, CoughPayload.INSTANCE);
        }
    }

    /** @param except a player whose client already played it, as {@link Level#playSound} skips them */
    private static void playExtinguish(Level level, Entity holder, @Nullable Player except) {
        level.playSound(except, holder.getX(), holder.getY(), holder.getZ(),
                SoundEvents.FIRE_EXTINGUISH, holder.getSoundSource(), 0.4f, 1.6f);
    }

    private static float coughChance(HempQuality quality) {
        return switch (quality) {
            case LOW -> COUGH_CHANCE_LOW;
            case MEDIUM -> COUGH_CHANCE_MEDIUM;
            case HIGH -> COUGH_CHANCE_HIGH;
        };
    }

    private static Vec3 mouth(LivingEntity user) {
        return user.getEyePosition().add(user.getLookAngle().scale(0.3)).add(0.0, -0.1, 0.0);
    }
}
