package net.meffiu.stonercraft.block;

import java.util.function.Function;

import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
    // Not replaceable, unlike vanilla grass: it's a resource the player is looking for
    public static final Block WILD_HEMP = registerWithItem(
            "wild_hemp",
            WildHempBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .ignitedByLava()
                    .pushReaction(PushReaction.POPPED)
    );

    private static Block registerWithItem(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Identifier id = StonerCraft.id(name);
        BlockItemId ids = BlockItemId.create(id, id);

        Block block = Registry.register(BuiltInRegistries.BLOCK, ids.block(), factory.apply(properties.setId(ids.block())));
        Item.Properties itemProperties = new Item.Properties().useBlockDescriptionPrefix().setId(ids.item());
        Registry.register(BuiltInRegistries.ITEM, ids.item(), new BlockItem(block, itemProperties));
        return block;
    }

    public static void initialize() {
    }
}
