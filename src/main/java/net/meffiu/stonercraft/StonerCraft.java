package net.meffiu.stonercraft;

import net.fabricmc.api.ModInitializer;
import net.meffiu.stonercraft.advancement.ModCriteria;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.command.ModCommands;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.effect.ModAttachments;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.ModSounds;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.meffiu.stonercraft.entity.ModEntities;
import net.meffiu.stonercraft.item.ModCreativeTabs;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.crafting.ModRecipeSerializers;
import net.meffiu.stonercraft.loot.ModChestLoot;
import net.meffiu.stonercraft.loot.ModLootConditions;
import net.meffiu.stonercraft.loot.ModLootFunctions;
import net.meffiu.stonercraft.network.ModNetworking;
import net.meffiu.stonercraft.particle.ModParticles;
import net.meffiu.stonercraft.worldgen.ModWorldGen;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StonerCraft implements ModInitializer {
    public static final String MOD_ID = "stonercraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // First: worldgen and loot read it
        ServerConfig.load();
        ModDataComponents.initialize();
        ModEffects.initialize();
        ModEntities.initialize();
        ModAttachments.initialize();
        ModSounds.initialize();
        ModParticles.initialize();
        NirvanaAbilities.initialize();
        ModItems.initialize();
        ModBlocks.initialize();
        ModRecipeSerializers.initialize();
        ModBlockEntities.initialize();
        ModCreativeTabs.initialize();
        ModWorldGen.initialize();
        ModLootFunctions.initialize();
        ModLootConditions.initialize();
        ModCriteria.initialize();
        ModChestLoot.initialize();
        ModNetworking.initialize();
        ModCommands.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
