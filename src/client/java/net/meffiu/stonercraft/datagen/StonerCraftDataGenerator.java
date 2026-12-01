package net.meffiu.stonercraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.meffiu.stonercraft.trade.ModVillagerTrades;
import net.meffiu.stonercraft.worldgen.ModFeatures;
import net.meffiu.stonercraft.worldgen.ModPlacedFeatures;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class StonerCraftDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();

        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModSoundProvider::new);
        pack.addProvider(ModBlockLootTableProvider::new);
        pack.addProvider(ModBlockTagProvider::new);
        pack.addProvider(ModItemTagProvider::new);
        pack.addProvider(ModEntityTypeTagProvider::new);
        pack.addProvider(ModRecipeProvider::new);
        pack.addProvider(ModEnglishLangProvider::new);
        pack.addProvider(ModPolishLangProvider::new);
        pack.addProvider(ModWorldGenProvider::new);
        pack.addProvider(ModTradeProvider::new);
        pack.addProvider(ModTradeTagProvider::new);
        pack.addProvider(ModAdvancementProvider::new);
        pack.addProvider(ModWikiDataProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        registryBuilder.add(Registries.FEATURE, ModFeatures::bootstrap);
        registryBuilder.add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap);
        registryBuilder.add(Registries.VILLAGER_TRADE, ModVillagerTrades::bootstrapTrades);
        registryBuilder.add(Registries.TRADE_SET, ModVillagerTrades::bootstrapTradeSets);
    }
}
