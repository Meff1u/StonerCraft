package net.meffiu.stonercraft.particle;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles {
    // Smoke comes in cloud sizes per tool: normal (a joint's tip, a bowl, a cough), large (joint exhale),
    // huge (bong exhale); vapour is a medium cloud
    public static final SimpleParticleType SMOKE = register("smoke");
    /** Normal smoke, grey: drawn through dirty bong water. */
    public static final SimpleParticleType DIRTY_SMOKE = register("dirty_smoke");
    public static final SimpleParticleType LARGE_SMOKE = register("large_smoke");
    public static final SimpleParticleType HUGE_SMOKE = register("huge_smoke");
    public static final SimpleParticleType HUGE_DIRTY_SMOKE = register("huge_dirty_smoke");
    /** Vaporizer vapour: whiter and thinner than smoke, gone sooner. */
    public static final SimpleParticleType VAPOUR = register("vapour");
    /** A bubble rising in bong water that pops at the end of its life. */
    public static final SimpleParticleType BUBBLE = register("bubble");
    /** A drop poured from the watering can; the speed passed in is its direction. */
    public static final SimpleParticleType WATER_DROP = register("water_drop");

    private static SimpleParticleType register(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, StonerCraft.id(name), FabricParticleTypes.simple());
    }

    public static void initialize() {
    }
}
