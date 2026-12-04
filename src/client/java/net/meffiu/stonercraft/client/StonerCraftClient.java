package net.meffiu.stonercraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.config.SyncedServerConfig;
import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.meffiu.stonercraft.client.entity.BadTripGuyModel;
import net.meffiu.stonercraft.client.entity.BadTripGuyRenderer;
import net.meffiu.stonercraft.client.item.BatteryProperty;
import net.meffiu.stonercraft.client.network.ModClientNetworking;
import net.meffiu.stonercraft.client.renderer.ChargerRenderer;
import net.meffiu.stonercraft.client.renderer.DryingRackRenderer;
import net.meffiu.stonercraft.client.renderer.GrowboxRenderer;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.meffiu.stonercraft.entity.ModEntities;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class StonerCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        // Shared code running on this client (tooltips, progress shown in Jade) uses the values the server sent
        ServerConfig.setClientView(SyncedServerConfig::get);
        BlockEntityRenderers.register(ModBlockEntities.DRYING_RACK, DryingRackRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CHARGER, ChargerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GROWBOX, GrowboxRenderer::new);
        ModelLayerRegistry.registerModelLayer(BadTripGuyModel.LAYER, BadTripGuyModel::createBodyLayer);
        EntityRendererRegistry.register(ModEntities.BAD_TRIP_GUY, BadTripGuyRenderer::new);
        BatteryProperty.register();
        ModClientNetworking.initialize();
        HighVisuals.initialize();
        NirvanaAbilities.setClientJumpInput(
                player -> player instanceof LocalPlayer local && local.input.keyPresses.jump());
    }
}
