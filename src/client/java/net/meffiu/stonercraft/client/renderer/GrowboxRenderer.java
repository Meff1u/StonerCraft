package net.meffiu.stonercraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the plant inside a growbox with the normal hemp plant block models, shrunk so a ripe plant
 * (30 px) fits between the soil tray and the lamp hood (27 px).
 */
public class GrowboxRenderer implements BlockEntityRenderer<GrowboxBlockEntity, GrowboxRenderState> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    // Matches models/block/template_growbox_lower.json: the soil tray is 3 px high
    private static final float SOIL_TOP = 3.0f / 16.0f;
    private static final float PLANT_SCALE = 0.85f;

    private final BlockModelResolver blockModelResolver;

    public GrowboxRenderer(BlockEntityRendererProvider.Context context) {
        this.blockModelResolver = context.blockModelResolver();
    }

    @Override
    public GrowboxRenderState createRenderState() {
        return new GrowboxRenderState();
    }

    @Override
    public void extractRenderState(
            GrowboxBlockEntity growbox, GrowboxRenderState state, float partialTicks, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(growbox, state, partialTicks, cameraPosition, breakProgress);
        if (!growbox.hasPlant()) {
            state.lowerPlant.clear();
            state.upperPlant.clear();
            return;
        }
        blockModelResolver.update(state.lowerPlant, growbox.plantState(DoubleBlockHalf.LOWER), DISPLAY_CONTEXT);
        if (growbox.stage().isDouble()) {
            blockModelResolver.update(state.upperPlant, growbox.plantState(DoubleBlockHalf.UPPER), DISPLAY_CONTEXT);
        } else {
            state.upperPlant.clear();
        }
    }

    @Override
    public void submit(GrowboxRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.lowerPlant.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5f, SOIL_TOP, 0.5f);
        poseStack.scale(PLANT_SCALE, PLANT_SCALE, PLANT_SCALE);
        // The plant models sit 1 px low for farmland; lift them back onto the soil tray
        poseStack.translate(-0.5f, 1.0f / 16.0f, -0.5f);
        submitPart(state.lowerPlant, state, poseStack, collector);
        poseStack.translate(0.0f, 1.0f, 0.0f);
        submitPart(state.upperPlant, state, poseStack, collector);
        poseStack.popPose();
    }

    private static void submitPart(BlockModelRenderState part, GrowboxRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if (!part.isEmpty()) {
            part.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
    }
}
