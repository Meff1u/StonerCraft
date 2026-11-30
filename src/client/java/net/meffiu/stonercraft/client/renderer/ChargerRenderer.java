package net.meffiu.stonercraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.meffiu.stonercraft.block.ChargerBlock;
import net.meffiu.stonercraft.block.entity.ChargerBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the item lying flat on the charging pad. */
public class ChargerRenderer implements BlockEntityRenderer<ChargerBlockEntity, ChargerRenderState> {
    private static final float ITEM_SCALE = 0.5f;

    private final ItemModelResolver itemModelResolver;

    public ChargerRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public ChargerRenderState createRenderState() {
        return new ChargerRenderState();
    }

    @Override
    public void extractRenderState(
            ChargerBlockEntity charger, ChargerRenderState state, float partialTicks, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(charger, state, partialTicks, cameraPosition, breakProgress);
        state.facing = charger.getBlockState().getValue(ChargerBlock.FACING);
        ItemStack stack = charger.getItem();
        if (stack.isEmpty()) {
            state.item = null;
            return;
        }
        ItemStackRenderState itemState = new ItemStackRenderState();
        itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, charger.getLevel(), null, (int) charger.getBlockPos().asLong());
        state.item = itemState;
    }

    @Override
    public void submit(ChargerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item == null) {
            return;
        }
        poseStack.pushPose();
        // Just above the pad, so the item does not flicker into it
        poseStack.translate(0.5f, ChargerBlock.PAD_TOP + 0.01f, 0.5f);
        poseStack.rotateDegrees(Axis.YP, 180.0f - state.facing.toYRot());
        poseStack.rotateDegrees(Axis.XP, 90.0f);
        poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
