package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * One effect per strain, Nirvana (all four at once), the shared munchies, the cough and the two stages
 * of a bad trip. Amounts are per level: vanilla multiplies them by (amplifier + 1), so level III of ours lands around vanilla
 * Speed or Haste I-II.
 */
public class ModEffects {
    // Mellow (plains): exhaustion multiplier is applied in PlayerMixin
    private static final double MELLOW_LUCK = 1.0;
    public static final float MELLOW_EXHAUSTION_REDUCTION = 0.15f;
    // Couch-lock (highland): slower, but harder to push around and hurt
    private static final double COUCH_LOCK_SPEED = -0.1;
    private static final double COUCH_LOCK_KNOCKBACK_RESISTANCE = 0.2;
    private static final double COUCH_LOCK_ARMOR = 2.0;
    // Rush (savanna)
    private static final double RUSH_SPEED = 0.1;
    private static final double RUSH_BREAK_SPEED = 0.1;
    private static final double RUSH_JUMP = 0.05;
    private static final double RUSH_SAFE_FALL = 0.5;
    // Trip (jungle): floaty jumps and falls
    private static final double TRIP_GRAVITY = -0.1;
    private static final double TRIP_SAFE_FALL = 1.0;
    // Munchies: extra share of a food's saturation, applied in FoodPropertiesMixin
    public static final float MUNCHIES_SATURATION_BONUS = 0.5f;
    // Nirvana: the carried-over parts of the four effects at their level III strength
    public static final int NIRVANA_CARRIED_LEVEL = 3;
    // Client visuals fade in over 3 s and out over the last 10 s (vanilla blend, like Darkness)
    public static final int BLEND_IN_TICKS = 3 * 20;
    public static final int BLEND_OUT_TICKS = 10 * 20;

    public static final Holder<MobEffect> MELLOW = register("mellow", new HighEffect(0xF2D04B)
            .addAttributeModifier(Attributes.LUCK, StonerCraft.id("effect.mellow"), MELLOW_LUCK, Operation.ADD_VALUE)
            .setBlendDuration(BLEND_IN_TICKS, BLEND_OUT_TICKS, BLEND_OUT_TICKS));

    public static final Holder<MobEffect> COUCH_LOCK = register("couch_lock", new CouchLockEffect(0x8E5BB5)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, StonerCraft.id("effect.couch_lock"),
                    COUCH_LOCK_SPEED, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, StonerCraft.id("effect.couch_lock"),
                    COUCH_LOCK_KNOCKBACK_RESISTANCE, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ARMOR, StonerCraft.id("effect.couch_lock"), COUCH_LOCK_ARMOR, Operation.ADD_VALUE)
            .setBlendDuration(BLEND_IN_TICKS, BLEND_OUT_TICKS, BLEND_OUT_TICKS));

    public static final Holder<MobEffect> RUSH = register("rush", new HighEffect(0xF07A3A)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, StonerCraft.id("effect.rush"), RUSH_SPEED, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, StonerCraft.id("effect.rush"),
                    RUSH_BREAK_SPEED, Operation.ADD_MULTIPLIED_BASE)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, StonerCraft.id("effect.rush"), RUSH_JUMP, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, StonerCraft.id("effect.rush"), RUSH_SAFE_FALL, Operation.ADD_VALUE)
            .setBlendDuration(BLEND_IN_TICKS, BLEND_OUT_TICKS, BLEND_OUT_TICKS));

    public static final Holder<MobEffect> TRIP = register("trip", new HighEffect(0x3FC9B8)
            .addAttributeModifier(Attributes.GRAVITY, StonerCraft.id("effect.trip"), TRIP_GRAVITY, Operation.ADD_MULTIPLIED_BASE)
            .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, StonerCraft.id("effect.trip"), TRIP_SAFE_FALL, Operation.ADD_VALUE)
            .setBlendDuration(BLEND_IN_TICKS, BLEND_OUT_TICKS, BLEND_OUT_TICKS));

    public static final Holder<MobEffect> NIRVANA = register("nirvana", new NirvanaEffect(0xE8A6F0)
            .addAttributeModifier(Attributes.LUCK, StonerCraft.id("effect.nirvana"),
                    MELLOW_LUCK * NIRVANA_CARRIED_LEVEL, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, StonerCraft.id("effect.nirvana"),
                    COUCH_LOCK_KNOCKBACK_RESISTANCE * NIRVANA_CARRIED_LEVEL, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ARMOR, StonerCraft.id("effect.nirvana"),
                    COUCH_LOCK_ARMOR * NIRVANA_CARRIED_LEVEL, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, StonerCraft.id("effect.nirvana"),
                    RUSH_BREAK_SPEED * NIRVANA_CARRIED_LEVEL, Operation.ADD_MULTIPLIED_BASE)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, StonerCraft.id("effect.nirvana"),
                    RUSH_JUMP * NIRVANA_CARRIED_LEVEL, Operation.ADD_VALUE)
            .setBlendDuration(BLEND_IN_TICKS, BLEND_OUT_TICKS, BLEND_OUT_TICKS));

    public static final Holder<MobEffect> MUNCHIES = register("munchies", new HighEffect(0xB5774A));

    public static final Holder<MobEffect> COUGH = register("cough", new CoughEffect(0xA8AC9C));

    // A short warning first; the trip's picture fades out over its whole come-down
    public static final Holder<MobEffect> UNEASE = register("unease", new BadTripEffect(0x6B7F8E)
            .setBlendDuration(BadTrips.BLEND_IN_TICKS));

    public static final Holder<MobEffect> BAD_TRIP = register("bad_trip", new BadTripEffect(0x4B4363)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, StonerCraft.id("effect.bad_trip"),
                    BadTrips.SPEED, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, StonerCraft.id("effect.bad_trip"),
                    BadTrips.BREAK_SPEED, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, StonerCraft.id("effect.bad_trip"),
                    BadTrips.ATTACK_DAMAGE, Operation.ADD_VALUE)
            .setBlendDuration(BadTrips.BLEND_IN_TICKS, BadTrips.COME_DOWN_TICKS, BadTrips.COME_DOWN_TICKS));

    // Cottonmouth: never runs out; exhaustion is applied in PlayerMixin, sprinting stops from level III
    public static final Holder<MobEffect> DRY_MOUTH = register("dry_mouth", new BadTripEffect(0xC9B48A)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, StonerCraft.id("effect.dry_mouth"),
                    DryMouth.SPEED, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, StonerCraft.id("effect.dry_mouth"),
                    DryMouth.BREAK_SPEED, Operation.ADD_MULTIPLIED_TOTAL));

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, StonerCraft.id(name), effect);
    }

    public static void initialize() {
    }
}
