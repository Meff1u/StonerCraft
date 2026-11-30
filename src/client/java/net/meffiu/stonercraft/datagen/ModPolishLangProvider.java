package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.CuringJarBlock;
import net.meffiu.stonercraft.block.DryingRackBlock;
import net.meffiu.stonercraft.block.GrowthLight;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.client.compat.jade.BongComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.CuringJarComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.DryingRackComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.HempPlantComponentProvider;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempCured;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.ModCreativeTabs;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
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
        translations.add(DryingRackBlock.PROGRESS_KEY, "Suszenie: %s%% (kucnij, aby zdjąć przed czasem)");
        translations.add(DryingRackBlock.PAUSED_KEY, "Opady wstrzymują suszenie: %s%% (kucnij, aby zdjąć przed czasem)");
        translations.add(ModBlocks.CURING_JAR, "Słoik do leżakowania");
        translations.add(CuringJarBlock.DIFFERENT_FLOWER_KEY, "W słoiku leży już inny susz");
        translations.add(CuringJarBlock.PROGRESS_KEY, "Leżakowanie: %s%% (kucnij, aby otworzyć przed czasem)");
        translations.add(HempCured.TOOLTIP_KEY, "Leżakowany");
        translations.add(CuringJarComponentProvider.CURING_KEY, "Leżakowanie: %s");
        translations.add(ModBlocks.COPPER_GROW_LAMP, "Miedziana lampa do uprawy");
        translations.add(ModBlocks.IRON_GROW_LAMP, "Żelazna lampa do uprawy");
        translations.add(ModBlocks.GOLDEN_GROW_LAMP, "Złota lampa do uprawy");
        translations.add(ModBlocks.GROW_LAMP_REACH_KEY, "Zasięg %s×%s, do %s bloków nad dołem rośliny");
        translations.add(ModBlocks.GROW_LAMP_REDSTONE_KEY, "Wymaga sygnału redstone");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(ModItems.LIT_JOINT, "Zapalony joint");
        translations.add(JointItem.TOOLTIP_KEY, "Odpal krzesiwem w drugiej ręce albo od ognia");
        translations.add(JointItem.PUFFS_LEFT_KEY, "Zostało buchów: %s/%s");
        translations.add(ModBlocks.BONG, "Bongo");
        translations.add(BongBlock.NEEDS_WATER_KEY, "Najpierw napełnij bongo butelką wody");
        translations.add(BongBlock.Water.EMPTY.translationKey(), "Brak");
        translations.add(BongBlock.Water.CLEAN.translationKey(), "Czysta");
        translations.add(BongBlock.Water.DIRTY.translationKey(), "Brudna");
        translations.add(ModItems.GROW_FERTILIZER, "Nawóz wzrostowy");
        translations.add(ModItems.BLOOM_FERTILIZER, "Nawóz kwitnieniowy");
        translations.add(Fertilizer.GROWTH.translationKey(), "wzrostowy");
        translations.add(Fertilizer.BLOOM.translationKey(), "kwitnieniowy");
        translations.add(Fertilizer.GROWTH.wrongStageKey(), "Nawóz wzrostowy działa od kiełkowania do późnej wegetacji");
        translations.add(Fertilizer.BLOOM.wrongStageKey(), "Nawóz kwitnieniowy działa od przedkwitnienia do późnego kwitnienia");
        translations.add(Fertilizer.ALREADY_FED_KEY, "Ta roślina dostała już ten nawóz");
        translations.add(ModItems.ROLLING_PAPER, "Bibułka");
        translations.add(RollingPaperItem.TOOLTIP_KEY, "Przytrzymaj PPM z suszem konopi w drugiej ręce");
        translations.add(RollingPaperItem.NEEDS_DRYING_KEY, "Ten kwiat jest jeszcze świeży, najpierw go wysusz");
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
        translations.add(HempGrowthStage.GERMINATION.translationKey(), "Kiełkowanie");
        translations.add(HempGrowthStage.SEEDLING.translationKey(), "Siewka");
        translations.add(HempGrowthStage.VEGETATIVE_EARLY.translationKey(), "Wczesna wegetacja");
        translations.add(HempGrowthStage.VEGETATIVE_LATE.translationKey(), "Późna wegetacja");
        translations.add(HempGrowthStage.PRE_FLOWER.translationKey(), "Przedkwitnienie");
        translations.add(HempGrowthStage.FLOWERING_EARLY.translationKey(), "Wczesne kwitnienie");
        translations.add(HempGrowthStage.FLOWERING_LATE.translationKey(), "Późne kwitnienie");
        translations.add(HempGrowthStage.RIPE.translationKey(), "Dojrzała");
        translations.add(HempPlantBlock.GrowthPause.TOO_DARK.translationKey(), "Wzrost wstrzymany: za ciemno");
        translations.add(HempPlantBlock.GrowthPause.NO_ROOM.translationKey(), "Wzrost wstrzymany: brak miejsca nad rośliną");
        translations.add(HempPlantComponentProvider.GROWTH_KEY, "Wzrost: %s (%s)");
        translations.add(HempPlantComponentProvider.EXPECTED_QUALITY_KEY, "Przewidywana jakość: %s");
        translations.add(GrowthLight.SUN.translationKey(), "Słońce (wzrost + jakość)");
        translations.add(GrowthLight.LAMP.translationKey(), "Lampa (wzrost + jakość)");
        translations.add(GrowthLight.WEAK.translationKey(), "Słabe (tylko wzrost)");
        translations.add(HempPlantComponentProvider.LIGHT_KEY, "Światło: %s");
        translations.add(HempPlantComponentProvider.GOOD_LIGHT_SHARE_KEY, "Dobre światło: %s (%s od %s)");
        translations.add(HempPlantComponentProvider.HYDRATED_SHARE_KEY, "Nawodnienie: %s (%s od %s)");
        translations.add(HempPlantComponentProvider.CHECKS_KEY, "Obserwacje: %s (Premium od %s)");
        translations.add(HempPlantComponentProvider.FERTILIZER_KEY, "Nawóz: %s, %s");
        translations.add(DryingRackComponentProvider.DRYING_KEY, "Suszenie: %s");
        translations.add(DryingRackComponentProvider.DRIED_KEY, "Wysuszony");
        translations.add(DryingRackComponentProvider.PAUSED_KEY, "Suszenie wstrzymane: opady");
        translations.add(BongComponentProvider.WATER_KEY, "Woda: %s");
        translations.add(BongComponentProvider.HITS_LEFT_KEY, "Zostało buchów: %s/%s");
        translations.add(ModEffects.MELLOW.value(), "Wyluzowanie");
        translations.add(ModEffects.COUCH_LOCK.value(), "Zamuła");
        translations.add(ModEffects.RUSH.value(), "Pobudzenie");
        translations.add(ModEffects.TRIP.value(), "Odlot");
        translations.add(ModEffects.MUNCHIES.value(), "Gastrofaza");
        // Names of the plugin options in the Jade settings
        translations.add("config.jade.plugin_stonercraft", "StonerCraft");
        translations.add("config.jade.plugin_stonercraft.hemp_plant", "Konopia");
        translations.add("config.jade.plugin_stonercraft.wild_hemp", "Dzika konopia");
        translations.add("config.jade.plugin_stonercraft.drying_rack", "Stojak do suszenia");
        translations.add("config.jade.plugin_stonercraft.bong", "Bongo");
        translations.add("config.jade.plugin_stonercraft.curing_jar", "Słoik do leżakowania");
    }
}
