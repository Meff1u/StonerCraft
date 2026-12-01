package net.meffiu.stonercraft.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Coughing fits every few seconds, closer together at level II. No damage; milk cures it. */
public class CoughEffect extends MobEffect {
    public CoughEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    // The gaps between fits are random, so every tick has to check
    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
        Smoking.tickCough(level, mob, amplification);
        return true;
    }
}
