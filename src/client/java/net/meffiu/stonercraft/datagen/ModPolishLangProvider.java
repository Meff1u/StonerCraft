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

public class ModPolishLangProvider extends FabricLanguageProvider {
    public ModPolishLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "pl_pl", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        translations.add(ModCreativeTabs.STONERCRAFT_TAB_TITLE, "StonerCraft");
        translations.add(ModBlocks.WILD_HEMP, "Dzika konopia");
        translations.add(ModBlocks.HEMP_PLANT, "Konopia");
        translations.add(ModItems.HEMP_SEEDS, "Nasiona konopi");
        translations.add(ModItems.HEMP_FLOWER, "Kwiat konopi");
        translations.add(ModItems.DRIED_HEMP_FLOWER, "Suszony kwiat konopi");
        translations.add(ModBlocks.DRYING_RACK, "Stojak do suszenia");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(HempStrain.TOOLTIP_KEY, "Odmiana: %s");
        // Strain names stay in English, like real strain names in Polish
        translations.add(HempStrain.PLAINS.translationKey(), "Plains Gold");
        translations.add(HempStrain.HIGHLAND.translationKey(), "Highland Kush");
        translations.add(HempStrain.SAVANNA.translationKey(), "Savanna Sun");
        translations.add(HempStrain.JUNGLE.translationKey(), "Jungle Haze");
        translations.add(HempQuality.TOOLTIP_KEY, "Jakość: %s");
        translations.add(HempQuality.LOW.translationKey(), "Zwykła");
        translations.add(HempQuality.MEDIUM.translationKey(), "Dobra");
        translations.add(HempQuality.HIGH.translationKey(), "Premium");
    }
}
