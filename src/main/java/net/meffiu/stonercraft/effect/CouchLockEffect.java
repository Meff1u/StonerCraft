package net.meffiu.stonercraft.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/** Slows the smoker down but lets the body recover: half a heart every few seconds. */
public class CouchLockEffect extends HighEffect {
    // Ticks between heals for levels I, II and III
    private static final int[] HEAL_INTERVALS = {120, 80, 40};
    private static final float HEAL_AMOUNT = 1.0f;

    public CouchLockEffect(int color) {
        super(color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        int interval = HEAL_INTERVALS[Math.min(amplification, HEAL_INTERVALS.length - 1)];
        return tickCount % interval == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
        if (mob.getHealth() < mob.getMaxHealth()) {
            mob.heal(HEAL_AMOUNT);
        }
        return true;
    }
}
