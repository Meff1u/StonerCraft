package net.meffiu.stonercraft.effect;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
    public static final SoundEvent COUGH = register("cough");
    public static final SoundEvent NIRVANA_AMBIENT = register("nirvana_ambient");
    public static final SoundEvent HEARTBEAT = register("heartbeat");

    private static SoundEvent register(String name) {
        Identifier id = StonerCraft.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
    }
}
