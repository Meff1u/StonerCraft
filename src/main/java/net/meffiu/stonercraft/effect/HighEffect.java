package net.meffiu.stonercraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** A plain effect built from attribute modifiers; the vanilla constructor is protected. */
public class HighEffect extends MobEffect {
    public HighEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
