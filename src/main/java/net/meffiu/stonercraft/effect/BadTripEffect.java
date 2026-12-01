package net.meffiu.stonercraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** The warning and the bad trip itself; {@link BadTrips} runs what they do. The vanilla constructor is protected. */
public class BadTripEffect extends MobEffect {
    public BadTripEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }
}
