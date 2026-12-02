package net.meffiu.stonercraft.client.entity;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * Tall, thin and faceless, about 2.4 blocks. It doesn't walk: it only stands, breathes and turns
 * its head. Box sizes and texture offsets must match {@code docs/art/bad_trip_guy.py}.
 */
public class BadTripGuyModel extends EntityModel<BadTripGuyRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(StonerCraft.id("bad_trip_guy"), "main");

    private static final float BREATH_SPEED = 0.06f;
    private static final float BREATH_ARM_SWAY = 0.03f;
    private static final float HEAD_TILT = 0.12f;

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;

    public BadTripGuyModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
        head = root.getChild("head");
        body = root.getChild("body");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // y = 24 is the ground; legs 16, body 13, head 9 pixels tall
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0f, -9.0f, -3.0f, 6.0f, 9.0f, 6.0f), PartPose.offset(0.0f, -5.0f, 0.0f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-3.0f, 0.0f, -1.5f, 6.0f, 13.0f, 3.0f), PartPose.offset(0.0f, -5.0f, 0.0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 16)
                .addBox(-1.0f, -1.0f, -1.0f, 2.0f, 18.0f, 2.0f), PartPose.offset(-4.0f, -4.0f, 0.0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 16).mirror()
                .addBox(-1.0f, -1.0f, -1.0f, 2.0f, 18.0f, 2.0f), PartPose.offset(4.0f, -4.0f, 0.0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f), PartPose.offset(-1.5f, 8.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f), PartPose.offset(1.5f, 8.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BadTripGuyRenderState state) {
        super.setupAnim(state);
        float breath = Mth.sin(state.ageInTicks * BREATH_SPEED);
        head.yRot = state.headYRot * Mth.DEG_TO_RAD;
        // A slow, crooked tilt of the head: never quite upright
        head.zRot = HEAD_TILT * (0.6f + 0.4f * breath);
        head.y += 0.3f * breath;
        body.y += 0.15f * breath;
        rightArm.zRot = BREATH_ARM_SWAY * (1.0f + breath);
        leftArm.zRot = -BREATH_ARM_SWAY * (1.0f + breath);
    }
}
