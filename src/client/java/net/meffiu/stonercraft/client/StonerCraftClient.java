package net.meffiu.stonercraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.meffiu.stonercraft.block.entity.ModBlockEntities;
import net.meffiu.stonercraft.client.animation.ModPlayerAnimations;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.config.SyncedServerConfig;
import net.meffiu.stonercraft.client.effect.HighVisuals;
import net.meffiu.stonercraft.client.entity.BadTripGuyModel;
import net.meffiu.stonercraft.client.entity.BadTripGuyRenderer;
import net.meffiu.stonercraft.client.item.BatteryProperty;
import net.meffiu.stonercraft.client.item.LighterProperty;
import net.meffiu.stonercraft.client.network.ModClientNetworking;
import net.meffiu.stonercraft.client.particle.BubbleParticle;
import net.meffiu.stonercraft.client.particle.SmokePuffParticle;
import net.meffiu.stonercraft.client.particle.WaterDropParticle;
import net.meffiu.stonercraft.client.renderer.ChargerRenderer;
import net.meffiu.stonercraft.client.renderer.DryingRackRenderer;
import net.meffiu.stonercraft.client.renderer.GrowboxRenderer;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.effect.NirvanaAbilities;
import net.meffiu.stonercraft.entity.ModEntities;
import net.meffiu.stonercraft.particle.ModParticles;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.particles.SimpleParticleType;

public class StonerCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        // Shared code running on this client (tooltips, progress shown in Jade) uses the values the server sent
        ServerConfig.setClientView(SyncedServerConfig::get);
        var blockEntities = (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
        BlockEntityRenderers.register(blockEntities, ModBlockEntities.DRYING_RACK, DryingRackRenderer::new);
        BlockEntityRenderers.register(blockEntities, ModBlockEntities.CHARGER, ChargerRenderer::new);
        BlockEntityRenderers.register(blockEntities, ModBlockEntities.GROWBOX, GrowboxRenderer::new);
        ModelLayerRegistry.registerModelLayer(BadTripGuyModel.LAYER, BadTripGuyModel::createBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BAD_TRIP_GUY, BadTripGuyRenderer::new);
        BatteryProperty.register();
        LighterProperty.register();
        registerParticles();
        ModClientNetworking.initialize();
        HighVisuals.initialize();
        ModPlayerAnimations.initialize();
        NirvanaAbilities.setClientJumpInput(
                player -> player instanceof LocalPlayer local && local.input.keyPresses.jump());
    }

    private static void registerParticles() {
        ParticleProviderRegistry particles = ParticleProviderRegistry.getInstance();
        smoke(particles, ModParticles.SMOKE, SmokePuffParticle.Style.SMOKE);
        smoke(particles, ModParticles.DIRTY_SMOKE, SmokePuffParticle.Style.DIRTY_SMOKE);
        smoke(particles, ModParticles.LARGE_SMOKE, SmokePuffParticle.Style.LARGE_SMOKE);
        smoke(particles, ModParticles.HUGE_SMOKE, SmokePuffParticle.Style.HUGE_SMOKE);
        smoke(particles, ModParticles.HUGE_DIRTY_SMOKE, SmokePuffParticle.Style.HUGE_DIRTY_SMOKE);
        smoke(particles, ModParticles.VAPOUR, SmokePuffParticle.Style.VAPOUR);
        particles.register(ModParticles.BUBBLE, (FabricSpriteSet sprites) -> new BubbleParticle.Provider(sprites));
        particles.register(ModParticles.WATER_DROP, (FabricSpriteSet sprites) -> new WaterDropParticle.Provider(sprites));
    }

    private static void smoke(ParticleProviderRegistry particles, SimpleParticleType type, SmokePuffParticle.Style style) {
        particles.register(type, (FabricSpriteSet sprites) -> new SmokePuffParticle.Provider(sprites, style));
    }
}
