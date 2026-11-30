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
        translations.add(DryingRackBlock.PROGRESS_KEY, "Drying: %s%% (sneak to take it off early)");
        translations.add(DryingRackBlock.PAUSED_KEY, "Drying paused by rain or snow: %s%% (sneak to take it off early)");
        translations.add(ModBlocks.CURING_JAR, "Curing Jar");
        translations.add(CuringJarBlock.DIFFERENT_FLOWER_KEY, "The jar holds a different flower");
        translations.add(CuringJarBlock.PROGRESS_KEY, "Curing: %s%% (sneak to open it early)");
        translations.add(HempCured.TOOLTIP_KEY, "Cured");
        translations.add(CuringJarComponentProvider.CURING_KEY, "Curing: %s");
        translations.add(ModBlocks.COPPER_GROW_LAMP, "Copper Grow Lamp");
        translations.add(ModBlocks.IRON_GROW_LAMP, "Iron Grow Lamp");
        translations.add(ModBlocks.GOLDEN_GROW_LAMP, "Golden Grow Lamp");
        translations.add(ModBlocks.GROW_LAMP_REACH_KEY, "Covers %s×%s, up to %s blocks above a plant's base");
        translations.add(ModBlocks.GROW_LAMP_REDSTONE_KEY, "Needs a redstone signal");
        translations.add(ModItems.JOINT, "Joint");
        translations.add(ModItems.LIT_JOINT, "Lit Joint");
        translations.add(JointItem.TOOLTIP_KEY, "Light with flint and steel in the other hand, or from fire");
        translations.add(JointItem.PUFFS_LEFT_KEY, "Puffs left: %s/%s");
        translations.add(ModBlocks.BONG, "Bong");
        translations.add(BongBlock.NEEDS_WATER_KEY, "Fill the bong with a water bottle first");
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
        translations.add(GrowthLight.SUN.translationKey(), "Sunlight (growth + quality)");
        translations.add(GrowthLight.LAMP.translationKey(), "Grow lamp (growth + quality)");
        translations.add(GrowthLight.WEAK.translationKey(), "Weak (growth only)");
        translations.add(HempPlantComponentProvider.LIGHT_KEY, "Light: %s");
        translations.add(HempPlantComponentProvider.GOOD_LIGHT_SHARE_KEY, "Good light: %s (%s from %s)");
        translations.add(HempPlantComponentProvider.HYDRATED_SHARE_KEY, "Watered: %s (%s from %s)");
        translations.add(HempPlantComponentProvider.CHECKS_KEY, "Growth checks: %s (Premium from %s)");
        translations.add(HempPlantComponentProvider.FERTILIZER_KEY, "Fertilizer: %s, %s");
        translations.add(DryingRackComponentProvider.DRYING_KEY, "Drying: %s");
        translations.add(DryingRackComponentProvider.DRIED_KEY, "Dried");
        translations.add(DryingRackComponentProvider.PAUSED_KEY, "Drying paused: rain or snow");
        translations.add(BongComponentProvider.WATER_KEY, "Water: %s");
        translations.add(BongComponentProvider.HITS_LEFT_KEY, "Hits left: %s/%s");
        translations.add(ModEffects.MELLOW.value(), "Mellow");
        translations.add(ModEffects.COUCH_LOCK.value(), "Couch-Lock");
        translations.add(ModEffects.RUSH.value(), "Rush");
        translations.add(ModEffects.TRIP.value(), "Trip");
        translations.add(ModEffects.MUNCHIES.value(), "Munchies");
        // Names of the plugin options in the Jade settings
        translations.add("config.jade.plugin_stonercraft", "StonerCraft");
        translations.add("config.jade.plugin_stonercraft.hemp_plant", "Hemp Plant");
        translations.add("config.jade.plugin_stonercraft.wild_hemp", "Wild Hemp");
        translations.add("config.jade.plugin_stonercraft.drying_rack", "Drying Rack");
        translations.add("config.jade.plugin_stonercraft.bong", "Bong");
        translations.add("config.jade.plugin_stonercraft.curing_jar", "Curing Jar");
    }
}
