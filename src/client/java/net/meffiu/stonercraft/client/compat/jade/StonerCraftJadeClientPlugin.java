package net.meffiu.stonercraft.client.compat.jade;

import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.ChargerBlock;
import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.block.CuringJarBlock;
import net.meffiu.stonercraft.block.AbstractDryingBlock;
import net.meffiu.stonercraft.block.AbstractElectricDryingBlock;
import net.meffiu.stonercraft.block.GrowLampBlock;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.LedGrowPanelBlock;
import net.meffiu.stonercraft.block.WildHempBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;

/** Client half of the optional Jade integration: the tooltip lines. Data comes from the common plugin. */
public class StonerCraftJadeClientPlugin implements IWailaPlugin {
    // Jade runs providers in priority order; ours must come after its crop progress line to replace it
    static final int PRIORITY = 1000;

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(HempPlantComponentProvider.INSTANCE, HempPlantBlock.class);
        registration.registerBlockComponent(WildHempComponentProvider.INSTANCE, WildHempBlock.class);
        registration.registerBlockComponent(DryingComponentProvider.INSTANCE, AbstractDryingBlock.class);
        registration.registerBlockComponent(BongComponentProvider.INSTANCE, BongBlock.class);
        registration.registerBlockComponent(CuringJarComponentProvider.INSTANCE, CuringJarBlock.class);
        registration.registerBlockComponent(GrowPotComponentProvider.INSTANCE, GrowPotBlock.class);
        registration.registerBlockComponent(CookingPotComponentProvider.INSTANCE, CookingPotBlock.class);
        registration.registerBlockComponent(PowerComponentProvider.INSTANCE, GrowLampBlock.class);
        registration.registerBlockComponent(PowerComponentProvider.INSTANCE, LedGrowPanelBlock.class);
        registration.registerBlockComponent(PowerComponentProvider.INSTANCE, ChargerBlock.class);
        registration.registerBlockComponent(PowerComponentProvider.INSTANCE, AbstractElectricDryingBlock.class);
        registration.registerBlockComponent(ChargerComponentProvider.INSTANCE, ChargerBlock.class);
        registration.registerBlockComponent(GrowboxComponentProvider.INSTANCE, GrowboxBlock.class);
        registration.registerBlockComponent(PowerComponentProvider.INSTANCE, GrowboxBlock.class);
    }
}
