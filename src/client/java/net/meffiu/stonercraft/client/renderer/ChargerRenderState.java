package net.meffiu.stonercraft.client.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public class ChargerRenderState extends BlockEntityRenderState {
    public @Nullable ItemStackRenderState item;
    public Direction facing = Direction.NORTH;
}
