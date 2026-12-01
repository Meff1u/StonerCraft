package net.meffiu.stonercraft.advancement;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModCriteria {
    public static final DeedTrigger DEED =
            Registry.register(BuiltInRegistries.TRIGGER_TYPES, StonerCraft.id("deed"), new DeedTrigger());

    public static void initialize() {
    }
}
