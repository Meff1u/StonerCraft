package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meffiu.stonercraft.trade.ModVillagerTrades;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.VillagerTradeTags;
import net.minecraft.world.item.trading.VillagerTrade;

/** Adds our offers to the vanilla profession pools. */
public class ModTradeTagProvider extends FabricTagsProvider<VillagerTrade> {
    public ModTradeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.VILLAGER_TRADE, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(VillagerTradeTags.FARMER_LEVEL_2).add(ModVillagerTrades.FARMER_GROW_FERTILIZER);
        builder(VillagerTradeTags.FARMER_LEVEL_3).add(ModVillagerTrades.FARMER_BLOOM_FERTILIZER);
    }
}
