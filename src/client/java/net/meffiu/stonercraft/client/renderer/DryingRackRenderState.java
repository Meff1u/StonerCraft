package net.meffiu.stonercraft.client.renderer;

import net.meffiu.stonercraft.block.entity.DryingRackBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public class DryingRackRenderState extends BlockEntityRenderState {
    public final @Nullable ItemStackRenderState[] items = new ItemStackRenderState[DryingRackBlockEntity.SLOTS];
    public Direction facing = Direction.NORTH;
}
