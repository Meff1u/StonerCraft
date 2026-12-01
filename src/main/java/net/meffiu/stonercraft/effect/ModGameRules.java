package net.meffiu.stonercraft.effect;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

public class ModGameRules {
    public static final GameRule<Boolean> BAD_TRIPS = GameRuleBuilder.forBoolean(true)
            .category(GameRuleCategory.PLAYER)
            .buildAndRegister(StonerCraft.id("bad_trips"));

    public static final GameRule<Boolean> DRY_MOUTH = GameRuleBuilder.forBoolean(true)
            .category(GameRuleCategory.PLAYER)
            .buildAndRegister(StonerCraft.id("dry_mouth"));

    public static void initialize() {
    }
}
