package net.meffiu.stonercraft.compat.jade;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.entity.ChargerBlockEntity;
import net.meffiu.stonercraft.block.entity.AbstractDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.AbstractElectricDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.GrowLampBlockEntity;
import net.minecraft.resources.Identifier;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;

/**
 * Optional Jade integration, loaded through the "jade" entrypoint only when Jade is installed.
 * This half sends server-side data; the tooltips live in the client plugin.
 */
public class StonerCraftJadePlugin implements IWailaPlugin {
    public static final Identifier HEMP_PLANT = StonerCraft.id("hemp_plant");
    public static final Identifier WILD_HEMP = StonerCraft.id("wild_hemp");
    public static final Identifier DRYING = StonerCraft.id("drying");
    public static final Identifier POWER = StonerCraft.id("power");
    public static final Identifier GROWBOX = StonerCraft.id("growbox");
    // Client only: these block entities already sync what their tooltips need
    public static final Identifier BONG = StonerCraft.id("bong");
    public static final Identifier CURING_JAR = StonerCraft.id("curing_jar");
    public static final Identifier GROW_POT = StonerCraft.id("grow_pot");
    public static final Identifier COOKING_POT = StonerCraft.id("cooking_pot");
    public static final Identifier CHARGER = StonerCraft.id("charger");

    @Override
    public void register(IWailaCommonRegistration registration) {
        // Registered for the block, not the block entity, so the upper half (without one) gets data too
        registration.registerBlockDataProvider(HempPlantDataProvider.INSTANCE, HempPlantBlock.class);
        registration.registerBlockDataProvider(DryingDataProvider.INSTANCE, AbstractDryingBlockEntity.class);
        registration.registerBlockDataProvider(PowerDataProvider.INSTANCE, GrowLampBlockEntity.class);
        registration.registerBlockDataProvider(PowerDataProvider.INSTANCE, ChargerBlockEntity.class);
        registration.registerBlockDataProvider(PowerDataProvider.INSTANCE, AbstractElectricDryingBlockEntity.class);
        // By block as well, so both halves of the box get data
        registration.registerBlockDataProvider(PowerDataProvider.INSTANCE, GrowboxBlock.class);
        registration.registerBlockDataProvider(GrowboxDataProvider.INSTANCE, GrowboxBlock.class);
    }
}
