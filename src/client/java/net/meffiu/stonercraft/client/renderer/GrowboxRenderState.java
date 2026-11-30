package net.meffiu.stonercraft.client.renderer;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

public class GrowboxRenderState extends BlockEntityRenderState {
    // Empty when the box has no plant, or the plant is still one block tall
    public final BlockModelRenderState lowerPlant = new BlockModelRenderState();
    public final BlockModelRenderState upperPlant = new BlockModelRenderState();
}
