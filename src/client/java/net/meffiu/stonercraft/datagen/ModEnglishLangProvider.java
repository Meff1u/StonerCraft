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

public class ModEnglishLangProvider extends FabricLanguageProvider {
    public ModEnglishLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        translations.add(ModCreativeTabs.STONERCRAFT_TAB_TITLE, "StonerCraft");
        translations.add(ModBlocks.WILD_HEMP, "Wild Hemp");
        translations.add(ModBlocks.POTTED_WILD_HEMP, "Potted Wild Hemp");
        translations.add(ModBlocks.HEMP_PLANT, "Hemp Plant");
        translations.add(ModItems.HEMP_SEEDS, "Hemp Seeds");
        translations.add(ModItems.HEMP_POLLEN, "Hemp Pollen");
        translations.add(PollenItem.TOOLTIP_KEY, "Use on a flowering plant to pollinate it");
        translations.add(HempPollen.NOT_FLOWERING_KEY, "This plant is not flowering yet");
        translations.add(HempPollen.PLANT_EXHAUSTED_KEY, "All the pollen of this plant has been collected");
        translations.add(HempPollen.WILD_EXHAUSTED_KEY, "This wild hemp has no pollen right now, come back later");
        translations.add(HempPlantComponentProvider.POLLINATED_KEY, "Pollinated: %s");
        translations.add(HempPlantComponentProvider.SEEDS_KEY, "Seeds: %s");
        translations.add(HempPlantComponentProvider.POLLEN_LEFT_KEY, "Pollen left: %s");
        translations.add(WildHempComponentProvider.POLLEN_REGROWING_KEY, "Pollen growing back");
        translations.add(ModItems.HEMP_FLOWER, "Hemp Flower");
        translations.add(ModItems.DRIED_HEMP_FLOWER, "Dried Hemp Flower");
        translations.add(ModBlocks.DRYING_RACK, "Drying Rack");
        translations.add(DryingRackBlock.PROGRESS_KEY, "Drying: %s%% (sneak to take it off early)");
        translations.add(DryingRackBlock.PAUSED_KEY, "Drying paused by rain or snow: %s%% (sneak to take it off early)");
        translations.add(ModBlocks.CURING_JAR, "Curing Jar");
        translations.add(CuringJarBlock.DIFFERENT_FLOWER_KEY, "The jar holds a different flower");
        translations.add(CuringJarBlock.PROGRESS_KEY, "Curing: %s%% (sneak to open it early)");
        translations.add(HempCured.TOOLTIP_KEY, "Cured");
        translations.add(CuringJarComponentProvider.CURING_KEY, "Curing: %s");
        translations.add(ModBlocks.COOKING_POT, "Cooking Pot");
        translations.add(ModItems.HEMP_BUTTER, "Hemp Butter");
        translations.add(ModItems.HEMP_COOKIE, "Hemp Cookie");
        translations.add(ModItems.HEMP_BROWNIE, "Hemp Brownie");
        translations.add(HempEdibleItem.TOOLTIP_KEY, "Kicks in after a while");
        translations.add(Edibles.ONSET_KEY, "Your %s is kicking in…");
        translations.add(ModBlocks.COOKING_POT_TOOLTIP_KEY, "Cooks over a lit campfire or magma block");
        translations.add(CookingPotBlock.NEEDS_MILK_KEY, "Pour milk in first");
        translations.add(CookingPotBlock.DIFFERENT_FLOWER_KEY, "The pot holds a different flower");
        translations.add(CookingPotBlock.PROGRESS_KEY, "Cooking: %s%% (sneak to take the flowers back, the milk is lost)");
        translations.add(CookingPotBlock.NO_HEAT_KEY, "No heat: %s%% (sneak to take the flowers back, the milk is lost)");
        translations.add(CookingPotComponentProvider.COOKING_KEY, "Cooking: %s");
        translations.add(CookingPotComponentProvider.NO_HEAT_KEY, "No heat below");
        translations.add(CookingPotComponentProvider.NEEDS_FLOWERS_KEY, "Needs dried flowers");
        translations.add(CookingPotComponentProvider.DONE_KEY, "Butter is ready");
        translations.add(ModBlocks.COPPER_GROW_LAMP, "Copper Grow Lamp");
        translations.add(ModBlocks.IRON_GROW_LAMP, "Iron Grow Lamp");
        translations.add(ModBlocks.GOLDEN_GROW_LAMP, "Golden Grow Lamp");
        translations.add(ModBlocks.LED_GROW_PANEL, "LED Grow Panel");
        translations.add(ModBlocks.LED_GROWTH_KEY, "Plants below grow %s%% faster");
        translations.add(ModBlocks.GROW_LAMP_REACH_KEY, "Covers %s×%s, up to %s blocks above a plant's base");
        translations.add(PowerUse.TOOLTIP_KEY, "Powered by redstone or %s E/t");
        translations.add(ModBlocks.ELECTRIC_DRYER, "Electric Dryer");
        translations.add(ModBlocks.CLIMATE_CABINET, "Climate Cabinet");
        translations.add(ModBlocks.GROWBOX, "Growbox");
        translations.add(ModBlocks.GROWBOX_TOOLTIP_KEY, "Always Premium, +%s flower per harvest");
        translations.add(GrowboxBlock.PROGRESS_KEY, "Growth: %s%%");
        translations.add(GrowboxBlock.EMPTY_KEY, "Empty: plant seeds, or feed them in with a hopper from above");
        translations.add(GrowboxBlockEntity.Status.EMPTY.translationKey(), "Empty, waiting for seeds");
        translations.add(GrowboxBlockEntity.Status.GROWING.translationKey(), "Growing");
        translations.add(GrowboxBlockEntity.Status.NO_POWER.translationKey(), "Growth paused: no power");
        translations.add(GrowboxBlockEntity.Status.NO_WATER.translationKey(), "Growth paused: tank empty");
        translations.add(GrowboxBlockEntity.Status.OUTPUT_FULL.translationKey(), "Ripe, waiting: harvest slots are full");
        translations.add(GrowboxComponentProvider.SEEDS_KEY, "Seeds: %s");
        translations.add(GrowboxComponentProvider.FERTILIZER_STOCK_KEY, "Fertilizer in stock: %s, %s");
        translations.add(GrowboxComponentProvider.OUTPUT_KEY, "Harvest inside: %s");
        translations.add(ClimateCabinetBlock.PROGRESS_KEY, "Curing: %s%% (sneak to take it out early)");
        translations.add(ClimateCabinetBlock.PAUSED_KEY, "Curing paused, no power: %s%% (sneak to take it out early)");
        translations.add(ElectricDryerBlock.PROGRESS_KEY, "Drying: %s%% (sneak to take it out early)");
        translations.add(ElectricDryerBlock.PAUSED_KEY, "Drying paused, no power: %s%% (sneak to take it out early)");
        translations.add(ModBlocks.GROW_POT, "Grow Pot");
        translations.add(ModItems.WATERING_CAN, "Watering Can");
        translations.add(WateringCanItem.WATER_KEY, "Water: %s/%s");
        translations.add(WateringCanItem.TOOLTIP_KEY, "Fill at a water source, then hold use to water pots or farmland");
        translations.add(WateringCanItem.EMPTY_KEY, "The watering can is empty");
        translations.add(GrowPotComponentProvider.WATER_KEY, "Water: %s");
        translations.add(PowerComponentProvider.POWER_KEY, "Power: %s");
        translations.add(PowerComponentProvider.REDSTONE_KEY, "redstone");
        translations.add(PowerComponentProvider.ENERGY_KEY, "E");
        translations.add(PowerComponentProvider.NONE_KEY, "none");
        translations.add(ModItems.VAPORIZER, "Vaporizer");
        translations.add(VaporizerItem.TOOLTIP_KEY, "Load: drop dried hemp flower onto it, or hold the flower in the other hand and hold use. Then hold use to take a puff");
        translations.add(VaporizerItem.BATTERY_KEY, "Battery: %s/%s E");
        translations.add(VaporizerItem.CHAMBER_KEY, "Chamber: %s");
        translations.add(VaporizerItem.CHAMBER_EMPTY_KEY, "empty");
        translations.add(VaporizerItem.PUFFS_LEFT_KEY, "puffs %s/%s");
        translations.add(VaporizerItem.EMPTY_CHAMBER_MESSAGE_KEY, "The chamber is empty: drop dried hemp flower onto the vaporizer, or hold it in the other hand");
        translations.add(ModItems.LIGHTER, "Petrol Lighter");
        translations.add(LighterItem.TOOLTIP_KEY, "Lights fires, joints and bongs like flint and steel. To light a joint, hold the lighter in the other hand and hold use");
        translations.add(LighterItem.FUEL_KEY, "Petrol: %s/%s");
        translations.add(LighterItem.EMPTY_MESSAGE_KEY, "The lighter is out of petrol: refill it with blaze powder in a crafting grid");
        translations.add("subtitles.stonercraft.lighter_open", "Lighter lid clicks open");
        translations.add("subtitles.stonercraft.lighter_strike", "Lighter sparks");
        translations.add("subtitles.stonercraft.lighter_close", "Lighter lid snaps shut");
        translations.add("advancements.stonercraft.classy.title", "Classy");
        translations.add("advancements.stonercraft.classy.description", "Light a joint with a petrol lighter");
        translations.add(VaporizerItem.BATTERY_EMPTY_MESSAGE_KEY, "The battery is flat, charge it on a charger");
        translations.add(VaporizerItem.DIRTY_KEY, "Dirty: brush it clean");
        translations.add(ModBlocks.CHARGER, "Charger");
        translations.add(ChargerComponentProvider.CHARGING_KEY, "%s: %s");
        translations.add(ChargerComponentProvider.EMPTY_KEY, "Empty");
        translations.add(ChargerComponentProvider.NEEDS_ENERGY_KEY, "Redstone cannot charge this item, it needs E");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(ModItems.LIT_JOINT, "Lit Joint");
        translations.add(JointItem.TOOLTIP_KEY, "Light with flint and steel or a lighter in the other hand, or from fire");
        translations.add(JointItem.PUFFS_LEFT_KEY, "Puffs left: %s/%s");
        translations.add(ModBlocks.BONG, "Bong");
        ColorCollection.zipApply(ModBlocks.DYED_BONGS, new ColorCollection<>(
                "White Bong", "Orange Bong", "Magenta Bong", "Light Blue Bong",
                "Yellow Bong", "Lime Bong", "Pink Bong", "Gray Bong",
                "Light Gray Bong", "Cyan Bong", "Purple Bong", "Blue Bong",
                "Brown Bong", "Green Bong", "Red Bong", "Black Bong"), translations::add);
        translations.add(BongBlock.NEEDS_WATER_KEY, "Fill the bong with a water bottle first");
        translations.add(BongItem.TOOLTIP_KEY, "Hold an igniter in the other hand and hold use to take a hit. A dried flower or a water bottle in the other hand packs or fills it");
        translations.add(BongItem.WATER_KEY, "Water: %s");
        translations.add(BongItem.BOWL_KEY, "Bowl: %s");
        translations.add(BongItem.BOWL_EMPTY_KEY, "empty");
        translations.add(BongItem.HITS_LEFT_KEY, "hits %s/%s");
        translations.add(BongItem.EMPTY_BOWL_MESSAGE_KEY, "The bowl is empty: hold dried hemp flower in the other hand to pack it");
        translations.add(BongBlock.Water.EMPTY.translationKey(), "None");
        translations.add(BongBlock.Water.CLEAN.translationKey(), "Clean");
        translations.add(BongBlock.Water.DIRTY.translationKey(), "Dirty");
        translations.add(ModItems.GROW_FERTILIZER, "Grow Fertilizer");
        translations.add(ModItems.BLOOM_FERTILIZER, "Bloom Fertilizer");
        translations.add(Fertilizer.GROWTH.translationKey(), "grow");
        translations.add(Fertilizer.BLOOM.translationKey(), "bloom");
        translations.add(Fertilizer.GROWTH.wrongStageKey(), "Grow fertilizer works from germination to late vegetation");
        translations.add(Fertilizer.BLOOM.wrongStageKey(), "Bloom fertilizer works from pre-flowering to late flowering");
        translations.add(Fertilizer.ALREADY_FED_KEY, "This plant already got this fertilizer");
        translations.add(ModItems.ROLLING_PAPER, "Rolling Paper");
        translations.add(RollingPaperItem.TOOLTIP_KEY, "Hold use with dried hemp flower in the other hand");
        translations.add(RollingPaperItem.NEEDS_DRYING_KEY, "This flower is still fresh, dry it first");
        translations.add(HempStrain.TOOLTIP_KEY, "Strain: %s");
        translations.add(HempStrain.PLAINS.translationKey(), "Plains Gold");
        translations.add(HempStrain.HIGHLAND.translationKey(), "Highland Kush");
        translations.add(HempStrain.SAVANNA.translationKey(), "Savanna Sun");
        translations.add(HempStrain.JUNGLE.translationKey(), "Jungle Haze");
        translations.add(HempStrain.HYBRID_TOOLTIP_KEY, "%s (%s × %s)");
        translations.add(StrainTraits.GROWTH_KEY, "Growth ×%s, flowering ×%s");
        translations.add(StrainTraits.YIELD_KEY, "Flowers %s, effect time ×%s");
        translations.add(StrainTraits.HARSHNESS_KEY, "Smoke harshness ×%s");
        translations.add(StrainTraits.PARANOIA_KEY, "Paranoia ×%s");
        translations.add(HempHybrid.MEADOW_KUSH.translationKey(), "Meadow Kush");
        translations.add(HempHybrid.GOLDEN_HAZE.translationKey(), "Golden Haze");
        translations.add(HempHybrid.LAGOON_DREAM.translationKey(), "Lagoon Dream");
        translations.add(HempHybrid.EMBER_KUSH.translationKey(), "Ember Kush");
        translations.add(HempHybrid.VIOLET_MIST.translationKey(), "Violet Mist");
        translations.add(HempHybrid.MONSOON_HAZE.translationKey(), "Monsoon Haze");
        translations.add(HempQuality.TOOLTIP_KEY, "Quality: %s");
        translations.add(HempQuality.LOW.translationKey(), "Common");
        translations.add(HempQuality.MEDIUM.translationKey(), "Fine");
        translations.add(HempQuality.HIGH.translationKey(), "Premium");
        translations.add(HempGrowthStage.GERMINATION.translationKey(), "Germination");
        translations.add(HempGrowthStage.SEEDLING.translationKey(), "Seedling");
        translations.add(HempGrowthStage.VEGETATIVE_EARLY.translationKey(), "Early Vegetation");
        translations.add(HempGrowthStage.VEGETATIVE_LATE.translationKey(), "Late Vegetation");
        translations.add(HempGrowthStage.PRE_FLOWER.translationKey(), "Pre-Flowering");
        translations.add(HempGrowthStage.FLOWERING_EARLY.translationKey(), "Early Flowering");
        translations.add(HempGrowthStage.FLOWERING_LATE.translationKey(), "Late Flowering");
        translations.add(HempGrowthStage.RIPE.translationKey(), "Ripe");
        translations.add(HempPlantBlock.GrowthPause.TOO_DARK.translationKey(), "Growth paused: too dark");
        translations.add(HempPlantBlock.GrowthPause.NO_ROOM.translationKey(), "Growth paused: no room above");
        translations.add(HempPlantComponentProvider.GROWTH_KEY, "Growth: %s (%s)");
        translations.add(HempPlantComponentProvider.EXPECTED_QUALITY_KEY, "Expected quality: %s");
        translations.add(GrowthLight.LED.translationKey(), "LED panel (+33%% growth, quality)");
        translations.add(GrowthLight.SUN.translationKey(), "Sunlight (growth + quality)");
        translations.add(GrowthLight.LAMP.translationKey(), "Grow lamp (growth + quality)");
        translations.add(GrowthLight.WEAK.translationKey(), "Weak (growth only)");
        translations.add(HempPlantComponentProvider.LIGHT_KEY, "Light: %s");
        translations.add(HempPlantComponentProvider.GOOD_LIGHT_SHARE_KEY, "Good light: %s (%s from %s)");
        translations.add(HempPlantComponentProvider.HYDRATED_SHARE_KEY, "Watered: %s (%s from %s)");
        translations.add(HempPlantComponentProvider.CHECKS_KEY, "Growth checks: %s (Premium from %s)");
        translations.add(HempPlantComponentProvider.NEEDS_POT_KEY, "Premium needs a grow pot");
        translations.add(HempPlantComponentProvider.POT_CHECK_KEY, "Grow pot: %s (needed for Premium)");
        translations.add(HempPlantComponentProvider.FERTILIZER_KEY, "Fertilizer: %s, %s");
        translations.add(DryingComponentProvider.CURING_KEY, "Curing: %s");
        translations.add(DryingComponentProvider.CURED_KEY, "Cured");
        translations.add(DryingComponentProvider.CURING_NO_POWER_KEY, "Curing paused: no power");
        translations.add(DryingComponentProvider.DRYING_COUNT_KEY, "Drying: %s (%s)");
        translations.add(DryingComponentProvider.DRIED_COUNT_KEY, "Dried: %s");
        translations.add(DryingComponentProvider.CURING_COUNT_KEY, "Curing: %s (%s)");
        translations.add(DryingComponentProvider.CURED_COUNT_KEY, "Cured: %s");
        translations.add(DryingComponentProvider.DRYING_KEY, "Drying: %s");
        translations.add(DryingComponentProvider.DRIED_KEY, "Dried");
        translations.add(DryingComponentProvider.RAIN_KEY, "Drying paused: rain or snow");
        translations.add(DryingComponentProvider.NO_POWER_KEY, "Drying paused: no power");
        translations.add(BongComponentProvider.WATER_KEY, "Water: %s");
        translations.add(BongComponentProvider.HITS_LEFT_KEY, "Hits left: %s/%s");
        translations.add(ModEffects.MELLOW.value(), "Mellow");
        translations.add(ModEffects.COUCH_LOCK.value(), "Couch-Lock");
        translations.add(ModEffects.RUSH.value(), "Rush");
        translations.add(ModEffects.TRIP.value(), "Trip");
        translations.add(ModEffects.NIRVANA.value(), "Nirvana");
        translations.add(ModEffects.MUNCHIES.value(), "Munchies");
        translations.add(ModEffects.COUGH.value(), "Coughing");
        translations.add(ModEffects.UNEASE.value(), "Unease");
        translations.add(ModEffects.BAD_TRIP.value(), "Bad Trip");
        translations.add(ModEntities.BAD_TRIP_GUY, "Bad Trip Guy");
        translations.add(ModEffects.DRY_MOUTH.value(), "Cottonmouth");
        translations.add(DryMouth.DRY_KEY, "Your mouth is dry. Drink some water");
        translations.add("subtitles.stonercraft.cough", "Someone coughs");
        translations.add("subtitles.stonercraft.nirvana_ambient", "Nirvana hums");
        translations.add("subtitles.stonercraft.heartbeat", "Your heart pounds");
        translations.add("advancements.stonercraft.root.title", "StonerCraft");
        translations.add("advancements.stonercraft.root.description", "Get your first hemp seeds");
        translations.add("advancements.stonercraft.nirvana.title", "Nirvana");
        translations.add("advancements.stonercraft.nirvana.description", "Have all four strain effects at level III at once");
        translations.add("advancements.stonercraft.first_harvest.title", "First Harvest");
        translations.add("advancements.stonercraft.first_harvest.description", "Get a hemp flower");
        translations.add("advancements.stonercraft.patience.title", "Patience");
        translations.add("advancements.stonercraft.patience.description", "Dry your first flower");
        translations.add("advancements.stonercraft.aged.title", "Aged to Perfection");
        translations.add("advancements.stonercraft.aged.description", "Get cured dried flower");
        translations.add("advancements.stonercraft.top_shelf.title", "Top Shelf");
        translations.add("advancements.stonercraft.top_shelf.description", "Get a Premium flower");
        translations.add("advancements.stonercraft.hands_off.title", "Hands Off");
        translations.add("advancements.stonercraft.hands_off.description", "Place a growbox");
        translations.add("advancements.stonercraft.world_tour.title", "World Tour");
        translations.add("advancements.stonercraft.world_tour.description", "Get seeds of all four strains");
        translations.add("advancements.stonercraft.matchmaker.title", "Matchmaker");
        translations.add("advancements.stonercraft.matchmaker.description", "Get your first hybrid seeds");
        translations.add("advancements.stonercraft.master_breeder.title", "Master Breeder");
        translations.add("advancements.stonercraft.master_breeder.description", "Get seeds of all six hybrids");
        translations.add("advancements.stonercraft.hand_rolled.title", "Hand Rolled");
        translations.add("advancements.stonercraft.hand_rolled.description", "Roll a joint");
        translations.add("advancements.stonercraft.bubbles.title", "Bubbles");
        translations.add("advancements.stonercraft.bubbles.description", "Take a hit from a bong");
        translations.add("advancements.stonercraft.vape_nation.title", "Vape Nation");
        translations.add("advancements.stonercraft.vape_nation.description", "Take a puff from a vaporizer");
        translations.add("advancements.stonercraft.lungs_on_leave.title", "Lungs on Leave");
        translations.add("advancements.stonercraft.lungs_on_leave.description", "Cough your lungs out");
        translations.add("advancements.stonercraft.seconds.title", "Seconds");
        translations.add("advancements.stonercraft.seconds.description", "Eat on a full stomach, thanks to the munchies");
        translations.add("advancements.stonercraft.chill_dude.title", "Chill, Dude");
        translations.add("advancements.stonercraft.chill_dude.description", "Look an enderman in the eyes and stay friends");
        translations.add("advancements.stonercraft.featherweight.title", "Featherweight");
        translations.add("advancements.stonercraft.featherweight.description", "Glide a long way down");
        translations.add("advancements.stonercraft.interdimensional.title", "Interdimensional Trip");
        translations.add("advancements.stonercraft.interdimensional.description", "Take a puff in the Overworld, the Nether and the End");
        translations.add("advancements.stonercraft.connoisseur.title", "Connoisseur's Cellar");
        translations.add("advancements.stonercraft.connoisseur.description", "Get cured Premium dried flower of all four strains");
        translations.add("advancements.stonercraft.pass_it_on.title", "Puff, Puff, Pass");
        translations.add("advancements.stonercraft.pass_it_on.description", "Share a bong with another player");
        translations.add("advancements.stonercraft.head_in_the_clouds.title", "Head in the Clouds");
        translations.add("advancements.stonercraft.head_in_the_clouds.description", "Take a puff above the clouds");
        translations.add("advancements.stonercraft.wake_and_bake.title", "Wake and Bake");
        translations.add("advancements.stonercraft.wake_and_bake.description", "Take a puff at sunrise");
        translations.add("advancements.stonercraft.peace_pipe.title", "Peace Pipe");
        translations.add("advancements.stonercraft.peace_pipe.description", "Take a puff near the Ender Dragon");
        translations.add("advancements.stonercraft.ride_it_out.title", "Ride It Out");
        translations.add("advancements.stonercraft.ride_it_out.description", "Sit out a bad trip without milk or sleep");
        translations.add("advancements.stonercraft.couch_potato.title", "Couch Potato");
        translations.add("advancements.stonercraft.couch_potato.description", "Sleep through the day on Couch-Lock II and wake up at nightfall");
        translations.add("advancements.stonercraft.staring_contest.title", "Staring Contest");
        translations.add("advancements.stonercraft.staring_contest.description", "Stare down your bad trip");
        translations.add("advancements.stonercraft.wet_whistle.title", "Wet Your Whistle");
        translations.add("advancements.stonercraft.wet_whistle.description", "Cure a dry mouth with a bottle of water");
        translations.add("advancements.stonercraft.butter_up.title", "Butter Up");
        translations.add("advancements.stonercraft.butter_up.description", "Get hemp butter");
        translations.add("advancements.stonercraft.bake_sale.title", "Bake Sale");
        translations.add("advancements.stonercraft.bake_sale.description", "Eat a hemp brownie");
        translations.add("advancements.stonercraft.still_nothing.title", "Still Nothing?");
        translations.add("advancements.stonercraft.still_nothing.description", "Eat another portion before the first one kicks in");
        translations.add("advancements.stonercraft.chefs_special.title", "Chef's Special");
        translations.add("advancements.stonercraft.chefs_special.description", "Get a cured Premium hemp brownie");
        // JEI plugin (client/compat/jei)
        translations.add(JeiTexts.DRYING, "Drying");
        translations.add(JeiTexts.CURING, "Curing");
        translations.add(JeiTexts.GROWING, "Growing");
        translations.add(JeiTexts.ROLLING, "Rolling");
        translations.add(JeiTexts.POLLEN, "Pollen & Crossing");
        translations.add(JeiTexts.TIME, "Time: %s");
        translations.add(JeiTexts.MINUTES, "%s min");
        translations.add(JeiTexts.MINUTES_SECONDS, "%s min %s s");
        translations.add(JeiTexts.SECONDS, "%s s");
        translations.add(JeiTexts.POWER, "Power: redstone or %s E/t");
        translations.add(JeiTexts.NO_POWER, "No power needed");
        translations.add(JeiTexts.PAUSES_IN_RAIN, "Pauses in rain under the open sky");
        translations.add(JeiTexts.CURED_EFFECT, "Cured: half the coughing, longer effects");
        translations.add(JeiTexts.DRIES_AND_CURES, "Dries and cures in one go");
        translations.add(JeiTexts.BEST_QUALITY, "Best quality: %s");
        translations.add(JeiTexts.FARMLAND, "Needs light and watered farmland");
        translations.add(JeiTexts.GROW_POT, "Premium needs sunlight or a grow lamp and steady water");
        translations.add(JeiTexts.GROWBOX, "+%s flower, grows faster");
        translations.add(JeiTexts.GROWBOX_SELF_CARE, "Plants and fertilizes from its slots, takes water from its tank");
        translations.add(JeiTexts.FLOWERS, "Flowers: %s-%s");
        translations.add(JeiTexts.SEEDS, "Seeds: %s-%s");
        translations.add(JeiTexts.HOLD_USE, "Hold use for %s with the flower in the other hand");
        translations.add(JeiTexts.CARRIES_OVER, "Strain, quality and curing carry over to the joint");
        translations.add(JeiTexts.BRUSH, "Use a brush on a flowering plant, wild or grown");
        translations.add(JeiTexts.BRUSH_YIELD, "Pollen: %s from a grown plant, 1 from wild hemp (grows back)");
        translations.add(JeiTexts.CROSS, "Use the pollen on a flowering plant grown from these seeds");
        translations.add(JeiTexts.CROSS_YIELD, "When ripe: %s-%s hybrid seeds, one flower less");
        translations.add(JeiTexts.COOKING, "Cooking");
        translations.add(JeiTexts.COOKING_BATCH, "Up to %s flowers per bucket of milk");
        translations.add(JeiTexts.NEEDS_HEAT, "Needs a lit campfire or magma block below");
        translations.add(JeiTexts.CARRIES_TO_BUTTER, "Strain, quality and curing carry over to the butter");
        translations.add(JeiTexts.INFO_EDIBLES, "Kicks in %s after eating. Portions add up: a brownie counts as %s cookies, and quality limits the level. Milk drunk before it kicks in washes it out.");
        translations.add(JeiTexts.INFO_WILD_HEMP, "Grows wild in grassy biomes, and each biome group has its own strain: Plains in plains (rarer in forests and by rivers), Highland in meadows, cherry groves and windswept hills, Savanna in savannas, Jungle in jungles. Break it for seeds and sometimes a flower, or use shears to keep the plant.");
        translations.add(JeiTexts.INFO_GROW_FERTILIZER, "Use on a hemp plant from germination to late vegetation: those stages need fewer growth points and the harvest gives %s more flower. Works once per plant.");
        translations.add(JeiTexts.INFO_BLOOM_FERTILIZER, "Use on a hemp plant from pre-flowering to late flowering: those stages need fewer growth points and the harvest gives %s more flower. Works once per plant.");
        translations.add(JeiTexts.INFO_WATERING_CAN, "Fill it at any water source (%s pours). Hold use on a grow pot, a growbox or farmland to pour: every half second adds a water level to a pot or a growbox, or wets 3×3 farmland. Sweep across several while pouring; only the dry ones use water.");
        translations.add(JeiTexts.INFO_LIGHTER, "Lights joints, bongs and fires like flint and steel, but never breaks: it holds petrol for %s lightings. Hold use with a joint in the other hand to light it. When it runs dry, refill it with blaze powder in a crafting grid.");
        translations.add(JeiTexts.INFO_GROW_LAMP, "Lights the plants below it while it gets a redstone signal or E power. Only sunlight and grow lamps count for quality: other light lets plants grow, but not reach Premium. A lamp does not speed up growth.");
        translations.add(JeiTexts.INFO_LED_GROW_PANEL, "Hangs under the ceiling and lights a %s×%s area up to %s blocks down. Counts as grow light for quality and makes plants grow faster. Power: redstone or %s E/t.");

        // Names of the plugin options in the Jade settings
        translations.add("config.jade.plugin_stonercraft", "StonerCraft");
        translations.add("config.jade.plugin_stonercraft.hemp_plant", "Hemp Plant");
        translations.add("config.jade.plugin_stonercraft.wild_hemp", "Wild Hemp");
        translations.add("config.jade.plugin_stonercraft.drying", "Drying");
        translations.add("config.jade.plugin_stonercraft.bong", "Bong");
        translations.add("config.jade.plugin_stonercraft.curing_jar", "Curing Jar");
        translations.add("config.jade.plugin_stonercraft.grow_pot", "Grow Pot");
        translations.add("config.jade.plugin_stonercraft.cooking_pot", "Cooking Pot");
        translations.add("config.jade.plugin_stonercraft.power", "Power");
        translations.add("config.jade.plugin_stonercraft.charger", "Charger");

        translations.add(StonerCraftConfigScreen.TITLE_KEY, "StonerCraft Settings");
        translations.add(StonerCraftConfigScreen.CLIENT_TAB_KEY, "Client");
        clientOption(translations, "badTripGuy", "Bad Trip Guy",
                "The figure that watches you during a bad trip. Off: it never appears.");
        clientOption(translations, "badTripSounds", "Bad Trip Sounds",
                "Heartbeat, footsteps, creeper hiss and other noises during Unease and a bad trip.");
        clientOption(translations, "coughCameraShake", "Cough Camera Shake",
                "The camera jerks up when you cough.");
        clientOption(translations, "nirvanaSound", "Nirvana Sound",
                "The ambient hum you hear in Nirvana.");
        clientOption(translations, "reduceFlashing", "Reduce Flashing",
                "Gentler pulsing: a softer heartbeat on the screen edges, shorter Nirvana trails and a fainter kaleidoscope.");

        translations.add(StonerCraftConfigScreen.SERVER_TAB_KEY, "Server");
        translations.add(StonerCraftConfigScreen.SET_BY_SERVER_KEY, "Set by the server");
        translations.add(ModCommands.RELOAD_SUCCESS_KEY, "Reloaded the StonerCraft server config");
        serverOption(translations, "badTrips", "Bad Trips",
                "Smoking too much can bring Unease and a bad trip.");
        serverOption(translations, "dryMouth", "Cottonmouth",
                "Smoking too much can leave you with a dry mouth until you drink water.");
        serverOption(translations, "nirvana", "Nirvana",
                "All four strain effects at level III merge into Nirvana.");
        serverOption(translations, "coughing", "Coughing",
                "Puffs can make you cough. Off: no new coughing fits.");
        serverOption(translations, "wanderingTraderSeeds", "Wandering Trader Seeds",
                "The Wandering Trader sells hemp seeds of a strain from far away. Applies to new traders.");
        serverOption(translations, "chestLoot", "Fertilizers in Chests",
                "Village houses, shipwrecks and jungle temples can hold fertilizers. Applies to chests opened from now on.");
        serverOption(translations, "farmerTrades", "Farmer Trades",
                "Farmers can sell fertilizers. Applies to offers rolled from now on.");
        serverOption(translations, "wildHempWorldgen", "Wild Hemp",
                "Wild hemp grows in the world. Applies the next time the world loads, only in new chunks.");
        serverOption(translations, "growthSpeed", "Growth Speed",
                "How fast hemp grows, in fields, pots and growboxes. Quality is earned the same way at any speed.");
        serverOption(translations, "processingTime", "Processing Time",
                "How long drying, curing and cooking take. Below 1 is faster.");
        serverOption(translations, "energyUse", "Energy Use",
                "How much E per tick lamps, the LED panel, dryer, climate cabinet and growbox draw. Each still needs at least 1 E/t.");
        serverOption(translations, "effectDuration", "Effect Duration",
                "How long the high from a puff or an edible lasts, and its limits. Nirvana and side effects keep their length.");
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
