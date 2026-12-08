package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.ClimateCabinetBlock;
import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.effect.DryMouth;
import net.meffiu.stonercraft.effect.Edibles;
import net.meffiu.stonercraft.item.BongItem;
import net.meffiu.stonercraft.item.HempEdibleItem;
import net.meffiu.stonercraft.block.CuringJarBlock;
import net.meffiu.stonercraft.block.DryingRackBlock;
import net.meffiu.stonercraft.block.ElectricDryerBlock;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.GrowthLight;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.client.compat.jade.BongComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.ChargerComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.CookingPotComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.CuringJarComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.DryingComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.GrowPotComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.GrowboxComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.HempPlantComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.PowerComponentProvider;
import net.meffiu.stonercraft.client.compat.jade.WildHempComponentProvider;
import net.meffiu.stonercraft.client.compat.jei.JeiTexts;
import net.meffiu.stonercraft.client.screen.StonerCraftConfigScreen;
import net.meffiu.stonercraft.command.ModCommands;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.entity.ModEntities;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempCured;
import net.meffiu.stonercraft.item.HempHybrid;
import net.meffiu.stonercraft.item.HempPollen;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.StrainTraits;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.ModCreativeTabs;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.PollenItem;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.meffiu.stonercraft.item.LighterItem;
import net.meffiu.stonercraft.item.VaporizerItem;
import net.meffiu.stonercraft.item.WateringCanItem;
import net.meffiu.stonercraft.power.PowerUse;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.ColorCollection;

public class ModPolishLangProvider extends FabricLanguageProvider {
    public ModPolishLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "pl_pl", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        translations.add(ModCreativeTabs.STONERCRAFT_TAB_TITLE, "StonerCraft");
        translations.add(ModBlocks.WILD_HEMP, "Dzika konopia");
        translations.add(ModBlocks.POTTED_WILD_HEMP, "Dzika konopia w doniczce");
        translations.add(ModBlocks.HEMP_PLANT, "Konopia");
        translations.add(ModItems.HEMP_SEEDS, "Nasiona konopi");
        translations.add(ModItems.HEMP_POLLEN, "Pyłek konopi");
        translations.add(PollenItem.TOOLTIP_KEY, "Użyj na kwitnącej roślinie, żeby ją zapylić");
        translations.add(HempPollen.NOT_FLOWERING_KEY, "Ta roślina jeszcze nie kwitnie");
        translations.add(HempPollen.PLANT_EXHAUSTED_KEY, "Z tej rośliny zebrano już cały pyłek");
        translations.add(HempPollen.WILD_EXHAUSTED_KEY, "Ta dzika konopia nie ma teraz pyłku, wróć później");
        translations.add(HempPlantComponentProvider.POLLINATED_KEY, "Zapylona: %s");
        translations.add(HempPlantComponentProvider.SEEDS_KEY, "Nasiona: %s");
        translations.add(HempPlantComponentProvider.POLLEN_LEFT_KEY, "Pyłek do zebrania: %s");
        translations.add(WildHempComponentProvider.POLLEN_REGROWING_KEY, "Pyłek odrasta");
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
        translations.add(ModBlocks.COOKING_POT, "Garnek");
        translations.add(ModItems.HEMP_BUTTER, "Masło konopne");
        translations.add(ModItems.HEMP_COOKIE, "Konopne ciastko");
        translations.add(ModItems.HEMP_BROWNIE, "Konopne brownie");
        translations.add(HempEdibleItem.TOOLTIP_KEY, "Zadziała po chwili");
        translations.add(Edibles.ONSET_KEY, "%s zaczyna działać…");
        translations.add(ModBlocks.COOKING_POT_TOOLTIP_KEY, "Gotuje nad zapalonym ogniskiem lub blokiem magmy");
        translations.add(CookingPotBlock.NEEDS_MILK_KEY, "Najpierw wlej mleko");
        translations.add(CookingPotBlock.DIFFERENT_FLOWER_KEY, "W garnku jest już inny susz");
        translations.add(CookingPotBlock.PROGRESS_KEY, "Gotowanie: %s%% (kucnij, aby wyjąć susz; mleko przepadnie)");
        translations.add(CookingPotBlock.NO_HEAT_KEY, "Brak ognia: %s%% (kucnij, aby wyjąć susz; mleko przepadnie)");
        translations.add(CookingPotComponentProvider.COOKING_KEY, "Gotowanie: %s");
        translations.add(CookingPotComponentProvider.NO_HEAT_KEY, "Brak ognia pod spodem");
        translations.add(CookingPotComponentProvider.NEEDS_FLOWERS_KEY, "Potrzebny susz");
        translations.add(CookingPotComponentProvider.DONE_KEY, "Masło gotowe");
        translations.add(ModBlocks.COPPER_GROW_LAMP, "Miedziana lampa do uprawy");
        translations.add(ModBlocks.IRON_GROW_LAMP, "Żelazna lampa do uprawy");
        translations.add(ModBlocks.GOLDEN_GROW_LAMP, "Złota lampa do uprawy");
        translations.add(ModBlocks.LED_GROW_PANEL, "Panel LED do uprawy");
        translations.add(ModBlocks.LED_GROWTH_KEY, "Rośliny pod nim rosną o %s%% szybciej");
        translations.add(ModBlocks.GROW_LAMP_REACH_KEY, "Zasięg %s×%s, do %s bloków nad dołem rośliny");
        translations.add(PowerUse.TOOLTIP_KEY, "Zasilanie: redstone albo %s E/t");
        translations.add(ModBlocks.ELECTRIC_DRYER, "Suszarka elektryczna");
        translations.add(ModBlocks.CLIMATE_CABINET, "Szafa klimatyczna");
        translations.add(ModBlocks.GROWBOX, "Growbox");
        translations.add(ModBlocks.GROWBOX_TOOLTIP_KEY, "Zawsze Premium, +%s kwiat przy zbiorze");
        translations.add(GrowboxBlock.PROGRESS_KEY, "Wzrost: %s%%");
        translations.add(GrowboxBlock.EMPTY_KEY, "Pusto: posadź nasiona albo podaj je lejem od góry");
        translations.add(GrowboxBlockEntity.Status.EMPTY.translationKey(), "Pusty, czeka na nasiona");
        translations.add(GrowboxBlockEntity.Status.GROWING.translationKey(), "Rośnie");
        translations.add(GrowboxBlockEntity.Status.NO_POWER.translationKey(), "Wzrost wstrzymany: brak zasilania");
        translations.add(GrowboxBlockEntity.Status.NO_WATER.translationKey(), "Wzrost wstrzymany: pusty zbiornik");
        translations.add(GrowboxBlockEntity.Status.OUTPUT_FULL.translationKey(), "Dojrzała, czeka: miejsca na zbiór są pełne");
        translations.add(GrowboxComponentProvider.SEEDS_KEY, "Nasiona: %s");
        translations.add(GrowboxComponentProvider.FERTILIZER_STOCK_KEY, "Nawozy w zapasie: %s, %s");
        translations.add(GrowboxComponentProvider.OUTPUT_KEY, "Zbiór w środku: %s");
        translations.add(ClimateCabinetBlock.PROGRESS_KEY, "Leżakowanie: %s%% (kucnij, aby wyjąć przed czasem)");
        translations.add(ClimateCabinetBlock.PAUSED_KEY, "Brak zasilania wstrzymuje leżakowanie: %s%% (kucnij, aby wyjąć przed czasem)");
        translations.add(ElectricDryerBlock.PROGRESS_KEY, "Suszenie: %s%% (kucnij, aby wyjąć przed czasem)");
        translations.add(ElectricDryerBlock.PAUSED_KEY, "Brak zasilania wstrzymuje suszenie: %s%% (kucnij, aby wyjąć przed czasem)");
        translations.add(ModBlocks.GROW_POT, "Donica do uprawy");
        translations.add(ModItems.WATERING_CAN, "Konewka");
        translations.add(WateringCanItem.WATER_KEY, "Woda: %s/%s");
        translations.add(WateringCanItem.TOOLTIP_KEY, "Napełnij ze źródła wody, potem przytrzymaj PPM, żeby podlewać donice i grządki");
        translations.add(WateringCanItem.EMPTY_KEY, "Konewka jest pusta");
        translations.add(GrowPotComponentProvider.WATER_KEY, "Woda: %s");
        translations.add(PowerComponentProvider.POWER_KEY, "Zasilanie: %s");
        translations.add(PowerComponentProvider.REDSTONE_KEY, "redstone");
        translations.add(PowerComponentProvider.ENERGY_KEY, "E");
        translations.add(PowerComponentProvider.NONE_KEY, "brak");
        translations.add(ModItems.VAPORIZER, "Waporyzator");
        translations.add(VaporizerItem.TOOLTIP_KEY, "Ładowanie: upuść na niego susz albo trzymaj susz w drugiej ręce i przytrzymaj PPM. Potem przytrzymaj PPM, żeby zaciągnąć");
        translations.add(VaporizerItem.BATTERY_KEY, "Bateria: %s/%s E");
        translations.add(VaporizerItem.CHAMBER_KEY, "Komora: %s");
        translations.add(VaporizerItem.CHAMBER_EMPTY_KEY, "pusta");
        translations.add(VaporizerItem.PUFFS_LEFT_KEY, "buchy %s/%s");
        translations.add(VaporizerItem.EMPTY_CHAMBER_MESSAGE_KEY, "Komora jest pusta: upuść susz na waporyzator albo weź go do drugiej ręki");
        translations.add(ModItems.LIGHTER, "Zapalniczka benzynowa");
        translations.add(LighterItem.TOOLTIP_KEY, "Zapala ogień, jointy i bonga jak krzesiwo. Żeby zapalić jointa, trzymaj zapalniczkę w drugiej ręce i przytrzymaj PPM");
        translations.add(LighterItem.FUEL_KEY, "Benzyna: %s/%s");
        translations.add(LighterItem.EMPTY_MESSAGE_KEY, "W zapalniczce skończyła się benzyna: dolej ją płomiennym proszkiem w siatce craftingu");
        translations.add("subtitles.stonercraft.lighter_open", "Klapka zapalniczki odskakuje");
        translations.add("subtitles.stonercraft.lighter_strike", "Zgrzyt zapalniczki");
        translations.add("subtitles.stonercraft.lighter_close", "Klapka zapalniczki zatrzaskuje się");
        translations.add("advancements.stonercraft.classy.title", "Z klasą");
        translations.add("advancements.stonercraft.classy.description", "Zapal jointa zapalniczką benzynową");
        translations.add(VaporizerItem.BATTERY_EMPTY_MESSAGE_KEY, "Bateria rozładowana, naładuj ją na ładowarce");
        translations.add(VaporizerItem.DIRTY_KEY, "Brudny: wyczyść go pędzlem");
        translations.add(ModBlocks.CHARGER, "Ładowarka");
        translations.add(ChargerComponentProvider.CHARGING_KEY, "%s: %s");
        translations.add(ChargerComponentProvider.EMPTY_KEY, "Pusta");
        translations.add(ChargerComponentProvider.NEEDS_ENERGY_KEY, "Redstone nie naładuje tego przedmiotu, potrzebny prąd E");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(ModItems.LIT_JOINT, "Zapalony joint");
        translations.add(JointItem.TOOLTIP_KEY, "Odpal krzesiwem lub zapalniczką w drugiej ręce albo od ognia");
        translations.add(JointItem.PUFFS_LEFT_KEY, "Zostało buchów: %s/%s");
        translations.add(ModBlocks.BONG, "Bongo");
        ColorCollection.zipApply(ModBlocks.DYED_BONGS, new ColorCollection<>(
                "Białe bongo", "Pomarańczowe bongo", "Purpurowe bongo", "Jasnoniebieskie bongo",
                "Żółte bongo", "Jasnozielone bongo", "Różowe bongo", "Szare bongo",
                "Jasnoszare bongo", "Błękitne bongo", "Fioletowe bongo", "Niebieskie bongo",
                "Brązowe bongo", "Zielone bongo", "Czerwone bongo", "Czarne bongo"), translations::add);
        translations.add(BongBlock.NEEDS_WATER_KEY, "Najpierw napełnij bongo butelką wody");
        translations.add(BongItem.TOOLTIP_KEY, "Trzymaj zapalniczkę w drugiej ręce i przytrzymaj PPM, żeby wziąć bucha. Susz albo butelka wody w drugiej ręce nabija je albo napełnia");
        translations.add(BongItem.WATER_KEY, "Woda: %s");
        translations.add(BongItem.BOWL_KEY, "Palenisko: %s");
        translations.add(BongItem.BOWL_EMPTY_KEY, "puste");
        translations.add(BongItem.HITS_LEFT_KEY, "buchy %s/%s");
        translations.add(BongItem.EMPTY_BOWL_MESSAGE_KEY, "Palenisko jest puste: weź susz do drugiej ręki, żeby je nabić");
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
        translations.add(HempStrain.HYBRID_TOOLTIP_KEY, "%s (%s × %s)");
        translations.add(StrainTraits.GROWTH_KEY, "Wzrost ×%s, kwitnienie ×%s");
        translations.add(StrainTraits.YIELD_KEY, "Kwiaty %s, czas efektu ×%s");
        translations.add(StrainTraits.HARSHNESS_KEY, "Ostrość dymu ×%s");
        translations.add(StrainTraits.PARANOIA_KEY, "Paranoja ×%s");
        translations.add(HempHybrid.MEADOW_KUSH.translationKey(), "Meadow Kush");
        translations.add(HempHybrid.GOLDEN_HAZE.translationKey(), "Golden Haze");
        translations.add(HempHybrid.LAGOON_DREAM.translationKey(), "Lagoon Dream");
        translations.add(HempHybrid.EMBER_KUSH.translationKey(), "Ember Kush");
        translations.add(HempHybrid.VIOLET_MIST.translationKey(), "Violet Mist");
        translations.add(HempHybrid.MONSOON_HAZE.translationKey(), "Monsoon Haze");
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
        translations.add(GrowthLight.LED.translationKey(), "Panel LED (+33%% wzrostu + jakość)");
        translations.add(GrowthLight.SUN.translationKey(), "Słońce (wzrost + jakość)");
        translations.add(GrowthLight.LAMP.translationKey(), "Lampa (wzrost + jakość)");
        translations.add(GrowthLight.WEAK.translationKey(), "Słabe (tylko wzrost)");
        translations.add(HempPlantComponentProvider.LIGHT_KEY, "Światło: %s");
        translations.add(HempPlantComponentProvider.GOOD_LIGHT_SHARE_KEY, "Dobre światło: %s (%s od %s)");
        translations.add(HempPlantComponentProvider.HYDRATED_SHARE_KEY, "Nawodnienie: %s (%s od %s)");
        translations.add(HempPlantComponentProvider.CHECKS_KEY, "Obserwacje: %s (Premium od %s)");
        translations.add(HempPlantComponentProvider.NEEDS_POT_KEY, "Premium tylko w donicy");
        translations.add(HempPlantComponentProvider.POT_CHECK_KEY, "Donica: %s (wymagana na Premium)");
        translations.add(HempPlantComponentProvider.FERTILIZER_KEY, "Nawóz: %s, %s");
        translations.add(DryingComponentProvider.CURING_KEY, "Leżakowanie: %s");
        translations.add(DryingComponentProvider.CURED_KEY, "Leżakowany");
        translations.add(DryingComponentProvider.CURING_NO_POWER_KEY, "Leżakowanie wstrzymane: brak zasilania");
        translations.add(DryingComponentProvider.DRYING_COUNT_KEY, "Suszy się: %s (%s)");
        translations.add(DryingComponentProvider.DRIED_COUNT_KEY, "Wysuszone: %s");
        translations.add(DryingComponentProvider.CURING_COUNT_KEY, "Leżakuje: %s (%s)");
        translations.add(DryingComponentProvider.CURED_COUNT_KEY, "Wyleżakowane: %s");
        translations.add(DryingComponentProvider.DRYING_KEY, "Suszenie: %s");
        translations.add(DryingComponentProvider.DRIED_KEY, "Wysuszony");
        translations.add(DryingComponentProvider.RAIN_KEY, "Suszenie wstrzymane: opady");
        translations.add(DryingComponentProvider.NO_POWER_KEY, "Suszenie wstrzymane: brak zasilania");
        translations.add(BongComponentProvider.WATER_KEY, "Woda: %s");
        translations.add(BongComponentProvider.HITS_LEFT_KEY, "Zostało buchów: %s/%s");
        translations.add(ModEffects.MELLOW.value(), "Wyluzowanie");
        translations.add(ModEffects.COUCH_LOCK.value(), "Zamuła");
        translations.add(ModEffects.RUSH.value(), "Pobudzenie");
        translations.add(ModEffects.TRIP.value(), "Odlot");
        translations.add(ModEffects.NIRVANA.value(), "Nirwana");
        translations.add(ModEffects.MUNCHIES.value(), "Gastrofaza");
        translations.add(ModEffects.COUGH.value(), "Kaszel");
        translations.add(ModEffects.UNEASE.value(), "Niepokój");
        translations.add(ModEffects.BAD_TRIP.value(), "Bad trip");
        translations.add(ModEntities.BAD_TRIP_GUY, "Bad Trip Guy");
        translations.add(ModEffects.DRY_MOUTH.value(), "Susza");
        translations.add(DryMouth.DRY_KEY, "Zaschło ci w gardle. Napij się wody");
        translations.add("subtitles.stonercraft.cough", "Ktoś kaszle");
        translations.add("subtitles.stonercraft.nirvana_ambient", "Szumi Nirwana");
        translations.add("subtitles.stonercraft.heartbeat", "Serce ci wali");
        translations.add("advancements.stonercraft.root.title", "StonerCraft");
        translations.add("advancements.stonercraft.root.description", "Zdobądź pierwsze nasiona konopi");
        translations.add("advancements.stonercraft.nirvana.title", "Nirwana");
        translations.add("advancements.stonercraft.nirvana.description", "Miej naraz wszystkie cztery efekty odmian na III poziomie");
        translations.add("advancements.stonercraft.first_harvest.title", "Pierwsze żniwa");
        translations.add("advancements.stonercraft.first_harvest.description", "Zdobądź kwiat konopi");
        translations.add("advancements.stonercraft.patience.title", "Cierpliwości");
        translations.add("advancements.stonercraft.patience.description", "Wysusz pierwszy kwiat");
        translations.add("advancements.stonercraft.aged.title", "Jak dobre wino");
        translations.add("advancements.stonercraft.aged.description", "Zdobądź leżakowany susz");
        translations.add("advancements.stonercraft.top_shelf.title", "Z górnej półki");
        translations.add("advancements.stonercraft.top_shelf.description", "Zdobądź kwiat jakości Premium");
        translations.add("advancements.stonercraft.hands_off.title", "Pełna automatyka");
        translations.add("advancements.stonercraft.hands_off.description", "Postaw growbox");
        translations.add("advancements.stonercraft.world_tour.title", "Cztery strony świata");
        translations.add("advancements.stonercraft.world_tour.description", "Zdobądź nasiona wszystkich czterech odmian");
        translations.add("advancements.stonercraft.matchmaker.title", "Swatka");
        translations.add("advancements.stonercraft.matchmaker.description", "Zdobądź pierwsze nasiona hybrydy");
        translations.add("advancements.stonercraft.master_breeder.title", "Hodowca");
        translations.add("advancements.stonercraft.master_breeder.description", "Zdobądź nasiona wszystkich sześciu hybryd");
        translations.add("advancements.stonercraft.hand_rolled.title", "Rękodzieło");
        translations.add("advancements.stonercraft.hand_rolled.description", "Skręć jointa");
        translations.add("advancements.stonercraft.bubbles.title", "Bul bul");
        translations.add("advancements.stonercraft.bubbles.description", "Weź bucha z bonga");
        translations.add("advancements.stonercraft.vape_nation.title", "Para, nie dym");
        translations.add("advancements.stonercraft.vape_nation.description", "Weź bucha z waporyzatora");
        translations.add("advancements.stonercraft.lungs_on_leave.title", "Płuca na urlopie");
        translations.add("advancements.stonercraft.lungs_on_leave.description", "Wykaszl sobie płuca");
        translations.add("advancements.stonercraft.seconds.title", "Dokładka");
        translations.add("advancements.stonercraft.seconds.description", "Zjedz coś z pełnym brzuchem dzięki Gastrofazie");
        translations.add("advancements.stonercraft.chill_dude.title", "Spokojnie, ziomek");
        translations.add("advancements.stonercraft.chill_dude.description", "Spójrz endermanowi w oczy i zostańcie kumplami");
        translations.add("advancements.stonercraft.featherweight.title", "Piórko");
        translations.add("advancements.stonercraft.featherweight.description", "Poszybuj długo w dół");
        translations.add("advancements.stonercraft.interdimensional.title", "Międzywymiarowy odlot");
        translations.add("advancements.stonercraft.interdimensional.description", "Weź bucha w Nadziemiu, Netherze i Endzie");
        translations.add("advancements.stonercraft.connoisseur.title", "Piwniczka konesera");
        translations.add("advancements.stonercraft.connoisseur.description", "Zdobądź leżakowany susz Premium każdej z czterech odmian");
        translations.add("advancements.stonercraft.pass_it_on.title", "Puść w koło");
        translations.add("advancements.stonercraft.pass_it_on.description", "Podzielcie się bongiem z innym graczem");
        translations.add("advancements.stonercraft.head_in_the_clouds.title", "Z głową w chmurach");
        translations.add("advancements.stonercraft.head_in_the_clouds.description", "Weź bucha ponad chmurami");
        translations.add("advancements.stonercraft.wake_and_bake.title", "Poranny rytuał");
        translations.add("advancements.stonercraft.wake_and_bake.description", "Weź bucha o wschodzie słońca");
        translations.add("advancements.stonercraft.peace_pipe.title", "Fajka pokoju");
        translations.add("advancements.stonercraft.peace_pipe.description", "Weź bucha w pobliżu Smoka Endu");
        translations.add("advancements.stonercraft.ride_it_out.title", "Przeczekać to");
        translations.add("advancements.stonercraft.ride_it_out.description", "Przeczekaj bad trip bez mleka i spania");
        translations.add("advancements.stonercraft.couch_potato.title", "Kanapowiec");
        translations.add("advancements.stonercraft.couch_potato.description", "Prześpij dzień na Zamule II i obudź się o zmroku");
        translations.add("advancements.stonercraft.staring_contest.title", "Pojedynek na spojrzenia");
        translations.add("advancements.stonercraft.staring_contest.description", "Przepatrz swojego bad tripa");
        translations.add("advancements.stonercraft.wet_whistle.title", "Zwilżyć gardło");
        translations.add("advancements.stonercraft.wet_whistle.description", "Wylecz suchość w gardle butelką wody");
        translations.add("advancements.stonercraft.butter_up.title", "Jak po maśle");
        translations.add("advancements.stonercraft.butter_up.description", "Zdobądź masło konopne");
        translations.add("advancements.stonercraft.bake_sale.title", "Domowe wypieki");
        translations.add("advancements.stonercraft.bake_sale.description", "Zjedz konopne brownie");
        translations.add("advancements.stonercraft.still_nothing.title", "Chyba nie działa");
        translations.add("advancements.stonercraft.still_nothing.description", "Zjedz kolejną porcję, zanim pierwsza zadziała");
        translations.add("advancements.stonercraft.chefs_special.title", "Specjalność szefa kuchni");
        translations.add("advancements.stonercraft.chefs_special.description", "Zdobądź leżakowane konopne brownie Premium");
        // JEI plugin (client/compat/jei)
        translations.add(JeiTexts.DRYING, "Suszenie");
        translations.add(JeiTexts.CURING, "Leżakowanie");
        translations.add(JeiTexts.GROWING, "Uprawa");
        translations.add(JeiTexts.ROLLING, "Skręcanie");
        translations.add(JeiTexts.POLLEN, "Pyłek i krzyżowanie");
        translations.add(JeiTexts.TIME, "Czas: %s");
        translations.add(JeiTexts.MINUTES, "%s min");
        translations.add(JeiTexts.MINUTES_SECONDS, "%s min %s s");
        translations.add(JeiTexts.SECONDS, "%s s");
        translations.add(JeiTexts.POWER, "Zasilanie: redstone albo %s E/t");
        translations.add(JeiTexts.NO_POWER, "Bez zasilania");
        translations.add(JeiTexts.PAUSES_IN_RAIN, "Pod gołym niebem deszcz wstrzymuje suszenie");
        translations.add(JeiTexts.CURED_EFFECT, "Leżakowany: o połowę mniej kaszlu, dłuższe efekty");
        translations.add(JeiTexts.DRIES_AND_CURES, "Suszy i leżakuje za jednym razem");
        translations.add(JeiTexts.BEST_QUALITY, "Najlepsza jakość: %s");
        translations.add(JeiTexts.FARMLAND, "Potrzebuje światła i nawodnionej ziemi uprawnej");
        translations.add(JeiTexts.GROW_POT, "Premium wymaga słońca albo lampy do uprawy i stałego podlewania");
        translations.add(JeiTexts.GROWBOX, "+%s kwiat, szybszy wzrost");
        translations.add(JeiTexts.GROWBOX_SELF_CARE, "Sadzi i nawozi ze swoich slotów, wodę bierze ze zbiornika");
        translations.add(JeiTexts.FLOWERS, "Kwiaty: %s-%s");
        translations.add(JeiTexts.SEEDS, "Nasiona: %s-%s");
        translations.add(JeiTexts.HOLD_USE, "Przytrzymaj PPM przez %s, z suszem w drugiej ręce");
        translations.add(JeiTexts.CARRIES_OVER, "Odmiana, jakość i leżakowanie przechodzą na jointa");
        translations.add(JeiTexts.BRUSH, "Użyj pędzla na kwitnącej roślinie, dzikiej albo z uprawy");
        translations.add(JeiTexts.BRUSH_YIELD, "Pyłek: %s z rośliny z uprawy, 1 z dzikiej (odrasta)");
        translations.add(JeiTexts.CROSS, "Użyj pyłku na kwitnącej roślinie wyhodowanej z tych nasion");
        translations.add(JeiTexts.CROSS_YIELD, "Po dojrzeniu: %s-%s nasion hybrydy, o jeden kwiat mniej");
        translations.add(JeiTexts.COOKING, "Gotowanie");
        translations.add(JeiTexts.COOKING_BATCH, "Do %s kwiatów na wiadro mleka");
        translations.add(JeiTexts.NEEDS_HEAT, "Potrzebuje zapalonego ogniska albo bloku magmy pod spodem");
        translations.add(JeiTexts.CARRIES_TO_BUTTER, "Odmiana, jakość i leżakowanie przechodzą na masło");
        translations.add(JeiTexts.INFO_EDIBLES, "Działa po %s od zjedzenia. Porcje się sumują: brownie liczy się jak %s ciastka, a jakość ogranicza poziom. Mleko wypite przed zadziałaniem kasuje porcję.");
        translations.add(JeiTexts.INFO_WILD_HEMP, "Rośnie dziko w trawiastych biomach, a każda grupa biomów ma swoją odmianę: Plains na równinach (rzadziej w lasach i nad rzekami), Highland na górskich łąkach, w wiśniowych gajach i na wyżynach, Savanna na sawannach, Jungle w dżunglach. Zniszcz ją, żeby dostać nasiona i czasem kwiat, albo zetnij nożycami, żeby zachować roślinę.");
        translations.add(JeiTexts.INFO_GROW_FERTILIZER, "Użyj na konopi od kiełkowania do późnej wegetacji: te fazy potrzebują mniej punktów wzrostu, a zbiór daje %s kwiat więcej. Działa raz na roślinę.");
        translations.add(JeiTexts.INFO_BLOOM_FERTILIZER, "Użyj na konopi od przedkwitnienia do późnego kwitnienia: te fazy potrzebują mniej punktów wzrostu, a zbiór daje %s kwiat więcej. Działa raz na roślinę.");
        translations.add(JeiTexts.INFO_WATERING_CAN, "Napełnij przy dowolnym źródle wody (%s porcji). Przytrzymaj PPM na donicy, growboxie albo ziemi uprawnej, żeby lać: co pół sekundy dodaje poziom wody w donicy albo growboxie albo nawadnia ziemię uprawną 3×3. Możesz przesuwać wzrok po kilku naraz; wodę zużywają tylko suche.");
        translations.add(JeiTexts.INFO_LIGHTER, "Zapala jointy, bonga i ogień jak krzesiwo, ale się nie psuje: benzyny starcza na %s zapaleń. Z jointem w drugiej ręce przytrzymaj PPM, żeby go zapalić. Gdy benzyna się skończy, dolej ją płomiennym proszkiem w siatce craftingu.");
        translations.add(JeiTexts.INFO_GROW_LAMP, "Oświetla rośliny pod sobą, gdy dostaje sygnał redstone albo prąd E. Do jakości liczy się tylko słońce i lampy do uprawy: inne światło pozwala rosnąć, ale nie da Premium. Lampa nie przyspiesza wzrostu.");
        translations.add(JeiTexts.INFO_LED_GROW_PANEL, "Wisi pod sufitem i oświetla obszar %s×%s do %s bloków w dół. Liczy się do jakości jak lampa i przyspiesza wzrost. Zasilanie: redstone albo %s E/t.");

        // Names of the plugin options in the Jade settings
        translations.add("config.jade.plugin_stonercraft", "StonerCraft");
        translations.add("config.jade.plugin_stonercraft.hemp_plant", "Konopia");
        translations.add("config.jade.plugin_stonercraft.wild_hemp", "Dzika konopia");
        translations.add("config.jade.plugin_stonercraft.drying", "Suszenie");
        translations.add("config.jade.plugin_stonercraft.bong", "Bongo");
        translations.add("config.jade.plugin_stonercraft.curing_jar", "Słoik do leżakowania");
        translations.add("config.jade.plugin_stonercraft.grow_pot", "Donica do uprawy");
        translations.add("config.jade.plugin_stonercraft.cooking_pot", "Garnek");
        translations.add("config.jade.plugin_stonercraft.power", "Zasilanie");
        translations.add("config.jade.plugin_stonercraft.charger", "Ładowarka");

        translations.add(StonerCraftConfigScreen.TITLE_KEY, "Ustawienia StonerCraft");
        translations.add(StonerCraftConfigScreen.CLIENT_TAB_KEY, "Klient");
        clientOption(translations, "badTripGuy", "Bad Trip Guy",
                "Postać, która obserwuje cię podczas bad tripa. Wyłączone: nigdy się nie pojawia.");
        clientOption(translations, "badTripSounds", "Dźwięki bad tripa",
                "Bicie serca, kroki, syk creepera i inne odgłosy podczas Niepokoju i bad tripa.");
        clientOption(translations, "coughCameraShake", "Szarpnięcie przy kaszlu",
                "Kamera podskakuje, gdy kaszlesz.");
        clientOption(translations, "nirvanaSound", "Dźwięk Nirwany",
                "Szum w tle, który słychać w Nirwanie.");
        clientOption(translations, "reduceFlashing", "Mniej migania",
                "Łagodniejsze pulsowanie: słabsze bicie serca na brzegach ekranu, krótsze smugi Nirwany i słabszy kalejdoskop.");

        translations.add(StonerCraftConfigScreen.SERVER_TAB_KEY, "Serwer");
        translations.add(StonerCraftConfigScreen.SET_BY_SERVER_KEY, "Ustawione przez serwer");
        translations.add(ModCommands.RELOAD_SUCCESS_KEY, "Wczytano ponownie konfigurację serwera StonerCraft");
        serverOption(translations, "badTrips", "Bad tripy",
                "Przesada z paleniem może wywołać Niepokój i bad trip.");
        serverOption(translations, "dryMouth", "Susza",
                "Przesada z paleniem może zostawić suchość w gardle, dopóki nie napijesz się wody.");
        serverOption(translations, "nirvana", "Nirwana",
                "Cztery efekty odmian na poziomie III łączą się w Nirwanę.");
        serverOption(translations, "coughing", "Kaszel",
                "Buchy mogą wywołać kaszel. Wyłączone: bez nowych napadów kaszlu.");
        serverOption(translations, "wanderingTraderSeeds", "Nasiona u wędrownego handlarza",
                "Wędrowny handlarz sprzedaje nasiona odmiany z dalekich stron. Dotyczy nowych handlarzy.");
        serverOption(translations, "chestLoot", "Nawozy w skrzyniach",
                "W domach w wiosce, wrakach statków i świątyniach w dżungli mogą leżeć nawozy. Dotyczy skrzyń otwieranych od teraz.");
        serverOption(translations, "farmerTrades", "Handel u rolnika",
                "Rolnik może sprzedawać nawozy. Dotyczy ofert losowanych od teraz.");
        serverOption(translations, "wildHempWorldgen", "Dzika konopia",
                "Dzika konopia rośnie w świecie. Działa od następnego wczytania świata, tylko w nowych chunkach.");
        serverOption(translations, "growthSpeed", "Szybkość wzrostu",
                "Jak szybko rosną konopie: w polu, w donicy i w growboxie. Jakość zdobywa się tak samo przy każdej szybkości.");
        serverOption(translations, "processingTime", "Czas przetwarzania",
                "Jak długo trwa suszenie, leżakowanie i gotowanie. Poniżej 1 jest szybciej.");
        serverOption(translations, "energyUse", "Zużycie prądu",
                "Ile E na tick pobierają lampy, panel LED, suszarka, szafa klimatyczna i growbox. Każde urządzenie pobiera co najmniej 1 E/t.");
        serverOption(translations, "effectDuration", "Czas efektów",
                "Jak długo działa haj z bucha i z jedzenia, razem z limitami. Nirwana i skutki uboczne mają stały czas.");
    }

    private static void clientOption(TranslationBuilder translations, String option, String name, String tooltip) {
        translations.add(StonerCraftConfigScreen.clientOptionKey(option), name);
        translations.add(StonerCraftConfigScreen.clientOptionKey(option) + ".tooltip", tooltip);
    }

    private static void serverOption(TranslationBuilder translations, String option, String name, String tooltip) {
        translations.add(StonerCraftConfigScreen.serverOptionKey(option), name);
        translations.add(StonerCraftConfigScreen.serverOptionKey(option) + ".tooltip", tooltip);
    }
}
