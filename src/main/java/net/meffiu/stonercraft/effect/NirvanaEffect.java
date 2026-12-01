package net.meffiu.stonercraft.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/** The four strain effects merged: keeps Couch-lock's level III healing without its slowness. */
public class NirvanaEffect extends HighEffect {
    private static final int HEAL_INTERVAL = CouchLockEffect.HEAL_INTERVALS[CouchLockEffect.HEAL_INTERVALS.length - 1];

    public NirvanaEffect(int color) {
        super(color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return tickCount % HEAL_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
        if (mob.getHealth() < mob.getMaxHealth()) {
            mob.heal(CouchLockEffect.HEAL_AMOUNT);
        }
        return true;
    }
}
