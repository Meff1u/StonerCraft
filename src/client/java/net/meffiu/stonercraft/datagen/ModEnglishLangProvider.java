package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModCreativeTabs;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.core.HolderLookup;

public class ModEnglishLangProvider extends FabricLanguageProvider {
    public ModEnglishLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        translations.add(ModCreativeTabs.STONERCRAFT_TAB_TITLE, "StonerCraft");
        translations.add(ModBlocks.WILD_HEMP, "Wild Hemp");
        translations.add(ModBlocks.HEMP_PLANT, "Hemp Plant");
        translations.add(ModItems.HEMP_SEEDS, "Hemp Seeds");
        translations.add(ModItems.HEMP_FLOWER, "Hemp Flower");
        translations.add(ModItems.DRIED_HEMP_FLOWER, "Dried Hemp Flower");
        translations.add(ModBlocks.DRYING_RACK, "Drying Rack");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(HempStrain.TOOLTIP_KEY, "Strain: %s");
        translations.add(HempStrain.PLAINS.translationKey(), "Plains Gold");
        translations.add(HempStrain.HIGHLAND.translationKey(), "Highland Kush");
        translations.add(HempStrain.SAVANNA.translationKey(), "Savanna Sun");
        translations.add(HempStrain.JUNGLE.translationKey(), "Jungle Haze");
        translations.add(HempQuality.TOOLTIP_KEY, "Quality: %s");
        translations.add(HempQuality.LOW.translationKey(), "Common");
        translations.add(HempQuality.MEDIUM.translationKey(), "Fine");
        translations.add(HempQuality.HIGH.translationKey(), "Premium");
    }
}
