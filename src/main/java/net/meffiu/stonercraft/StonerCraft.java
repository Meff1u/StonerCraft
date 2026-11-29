package net.meffiu.stonercraft;

import net.fabricmc.api.ModInitializer;

import net.meffiu.stonercraft.item.ModItemGroups;
import net.meffiu.stonercraft.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StonerCraft implements ModInitializer {
	public static final String MOD_ID = "stonercraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing StonerCraft");

		// Register item groups
		ModItemGroups.registerItemGroups();

		// Register mod items
		ModItems.registerModItems();

	}
}