package net.meffiu.stonercraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import net.meffiu.stonercraft.block.DryingRackBlock;
import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the flowers hanging upside down from the rack's string. */
public class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity, DryingRackRenderState> {
    private static final float ITEM_SCALE = 0.3125f;
    // In the north-facing model the string runs along X at y = 11.5..12 px, z = 8 px
    private static final float STRING_Y = 11.5f / 16.0f;
    private static final float SLOT_SPACING = 3.0f / 16.0f;

    private final ItemModelResolver itemModelResolver;

    public DryingRackRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public DryingRackRenderState createRenderState() {
        return new DryingRackRenderState();
    }

    @Override
    public void extractRenderState(
            DryingRackBlockEntity rack, DryingRackRenderState state, float partialTicks, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(rack, state, partialTicks, cameraPosition, breakProgress);
        state.facing = rack.getBlockState().getValue(DryingRackBlock.FACING);

        NonNullList<ItemStack> items = rack.getItems();
        int seed = (int) rack.getBlockPos().asLong();
        Arrays.fill(state.items, null);
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty()) {
                ItemStackRenderState itemState = new ItemStackRenderState();
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, rack.getLevel(), null, seed + slot);
                state.items[slot] = itemState;
            }
        }
    }

    @Override
    public void submit(DryingRackRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        // Same rotation the blockstate applies to the north-facing model
        float yRot = 180.0f - state.facing.toYRot();

        for (int slot = 0; slot < state.items.length; slot++) {
            ItemStackRenderState itemState = state.items[slot];
            if (itemState == null) {
                continue;
            }

            float offsetX = (slot - (state.items.length - 1) / 2.0f) * SLOT_SPACING;
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.0f, 0.5f);
            poseStack.rotateDegrees(Axis.YP, yRot);
            poseStack.translate(offsetX, STRING_Y - ITEM_SCALE / 2.0f, 0.0f);
            // Upside down, so the stem is tied to the string and the bud hangs below
            poseStack.rotateDegrees(Axis.ZP, 180.0f);
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
