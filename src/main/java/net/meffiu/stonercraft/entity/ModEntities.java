package net.meffiu.stonercraft.entity;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    // Client-only: never saved, never summoned, never sent
    public static final EntityType<BadTripGuy> BAD_TRIP_GUY = register("bad_trip_guy",
            EntityType.Builder.<BadTripGuy>of(BadTripGuy::new, MobCategory.MISC)
                    .sized(0.6f, 2.4f)
                    .noSave()
                    .noSummon()
                    .noLootTable());

    private static <T extends Entity> EntityType<T> register(String name,
            EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, StonerCraft.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void initialize() {
    }
}
