package net.meffiu.stonercraft.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What lights a joint or a bong bowl (tag joint_igniters) and what lighting costs each kind. */
public final class Igniters {
    private Igniters() {
    }

    public static boolean isLighter(ItemStack stack) {
        return stack.is(ModItems.LIGHTER);
    }

    /** An igniter that can light right now: an empty lighter only sparks. */
    public static boolean canIgnite(ItemStack stack) {
        return stack.is(JointItem.IGNITERS) && (!isLighter(stack) || LighterItem.hasFuel(stack));
    }

    /** One lighting: petrol, durability or the item itself. */
    public static void wear(ItemStack igniter, LivingEntity user, InteractionHand hand) {
        if (isLighter(igniter)) {
            LighterItem.burn(igniter, user);
        } else if (igniter.isDamageableItem()) {
            igniter.hurtAndBreak(1, user, hand);
        } else {
            igniter.consume(1, user);
        }
    }

    public static SoundEvent sound(ItemStack igniter) {
        return igniter.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
    }
}
