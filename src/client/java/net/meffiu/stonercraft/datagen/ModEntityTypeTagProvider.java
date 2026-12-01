package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityTypeIds;

public class ModEntityTypeTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {
    public ModEntityTypeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(NirvanaAbilities.CALM_MOBS).add(EntityTypeIds.ENDERMAN, EntityTypeIds.WOLF, EntityTypeIds.BEE,
                EntityTypeIds.PIGLIN, EntityTypeIds.ZOMBIFIED_PIGLIN);
    }
}
