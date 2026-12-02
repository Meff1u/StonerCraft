package net.meffiu.stonercraft.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.entity.BadTripGuy;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** A see-through, slightly trembling silhouette with two pale eyes that glow in the dark. */
public class BadTripGuyRenderer extends EntityRenderer<BadTripGuy, BadTripGuyRenderState> {
    private static final Identifier TEXTURE = StonerCraft.id("textures/entity/bad_trip_guy.png");
    private static final RenderType EYES = RenderTypes.eyes(StonerCraft.id("textures/entity/bad_trip_guy_eyes.png"));

    private static final float MAX_ALPHA = 0.85f;
    private static final float FADE_IN_TICKS = 20.0f;
    // Blurry edges: a small random offset every frame, like a creepy enderman
    private static final double JITTER = 0.012;

    private final BadTripGuyModel model;
    private final RandomSource random = RandomSource.create();

    public BadTripGuyRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new BadTripGuyModel(context.bakeLayer(BadTripGuyModel.LAYER));
        shadowRadius = 0.0f;
    }

    @Override
    public BadTripGuyRenderState createRenderState() {
        return new BadTripGuyRenderState();
    }

    @Override
    public void extractRenderState(BadTripGuy entity, BadTripGuyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.bodyYRot = entity.getYRot(partialTicks);
        state.headYRot = Mth.wrapDegrees(entity.getHeadYRot(partialTicks) - state.bodyYRot);
        state.alpha = MAX_ALPHA * Math.min(1.0f, state.ageInTicks / FADE_IN_TICKS);
    }

    @Override
    public Vec3 getRenderOffset(BadTripGuyRenderState state) {
        return new Vec3(random.nextGaussian() * JITTER, 0.0, random.nextGaussian() * JITTER);
    }

    @Override
    public void submit(BadTripGuyRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0f - state.bodyYRot);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.translate(0.0f, EntityModel.MODEL_Y_OFFSET, 0.0f);
        submitNodeCollector.submitModel(model, state, poseStack, model.renderType(TEXTURE), state.lightCoords,
                OverlayTexture.NO_OVERLAY, ARGB.white(state.alpha), null, state.outlineColor);
        // The eyes add light, so fading them means dimming the colour
        float eyes = state.alpha / MAX_ALPHA;
        submitNodeCollector.order(1).submitModel(model, state, poseStack, EYES, state.lightCoords,
                OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(1.0f, eyes, eyes, eyes), null, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
