package net.meffiu.stonercraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.meffiu.stonercraft.client.network.ModClientNetworking;
import net.meffiu.stonercraft.client.renderer.ChargerRenderer;
import net.meffiu.stonercraft.client.renderer.DryingRackRenderer;
import net.meffiu.stonercraft.client.renderer.GrowboxRenderer;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class StonerCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlockEntities.DRYING_RACK, DryingRackRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CHARGER, ChargerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GROWBOX, GrowboxRenderer::new);
        ModClientNetworking.initialize();
        HighVisuals.initialize();
        NirvanaAbilities.setClientJumpInput(
                player -> player instanceof LocalPlayer local && local.input.keyPresses.jump());
    }
}
