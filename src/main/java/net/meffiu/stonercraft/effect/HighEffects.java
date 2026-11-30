package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** What a puff does to the smoker; shared by joints and, later, the bong. */
public final class HighEffects {
    // Placeholder until the strain effects arrive in step 3d
    private static final int PLACEHOLDER_TICKS = 100;

    private HighEffects() {
    }

    /** @param puffIndex 0 for the first puff of a joint, counting up */
    public static void applyPuff(LivingEntity user, HempStrain strain, HempQuality quality, int puffIndex) {
        user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, PLACEHOLDER_TICKS));
    }
}
