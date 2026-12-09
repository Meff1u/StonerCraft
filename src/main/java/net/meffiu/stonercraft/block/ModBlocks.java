package net.meffiu.stonercraft.block;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.meffiu.stonercraft.block.entity.ElectricDryerBlockEntity;
import net.meffiu.stonercraft.block.entity.GrowboxBlockEntity;
import net.meffiu.stonercraft.item.BongItem;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.power.PowerUse;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
                    .sound(BlockSoundSets.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .ignitedByLava()
                    .pushReaction(PushReaction.POPPED),
            item -> item.component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
    );

    // No item: planted by using wild hemp on a vanilla flower pot
    public static final Block POTTED_WILD_HEMP = register(
            "potted_wild_hemp",
            PottedWildHempBlock::new,
            Blocks.flowerPotProperties()
    );

    // Item is hemp_seeds, registered in ModItems
    public static final Block HEMP_PLANT = register(
            "hemp_plant",
            HempPlantBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(BlockSoundSets.CROP)
                    .pushReaction(PushReaction.POPPED)
    );

    public static final Block DRYING_RACK = registerWithItem(
            "drying_rack",
            DryingRackBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0f)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
    );

    public static final Block BONG = registerBong("bong", MapColor.NONE);
    // Only the look differs: each is crafted with its stained glass instead of clear glass
    public static final ColorCollection<Block> DYED_BONGS =
            ColorCollection.VALUES.map(color -> registerBong(color.getName() + "_bong", MapColor.DYE_TO_DEFAULT_COLOR.pick(color)));
    public static final List<Block> BONGS = Stream.concat(Stream.of(BONG), DYED_BONGS.asList().stream()).toList();

    public static final Block CURING_JAR = registerWithItem(
            "curing_jar",
            CuringJarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.3f)
                    .sound(BlockSoundSets.GLASS)
                    .noOcclusion()
                    .pushReaction(PushReaction.POPPED)
    );

    public static final String COOKING_POT_TOOLTIP_KEY = "tooltip.stonercraft.cooking_pot";

    public static final Block COOKING_POT = registerWithItem(
            "cooking_pot",
            CookingPotBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5f)
                    .sound(BlockSoundSets.METAL)
                    .noOcclusion(),
            item -> item.component(DataComponents.LORE, new ItemLore(List.of(
                    tooltipLine(Component.translatable(COOKING_POT_TOOLTIP_KEY))))));

    public static final Block GROW_POT = registerWithItem(
            "grow_pot",
            GrowPotBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0f)
                    .sound(BlockSoundSets.DECORATED_POT)
                    .noOcclusion()
    );

    public static final Block CHARGER = registerWithItem(
            "charger",
            ChargerBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5f)
                    .sound(BlockSoundSets.COPPER)
                    .noOcclusion()
    );

    // Not a redstone conductor: a lever on it would otherwise power it strongly and lock the hopper below
    public static final Block ELECTRIC_DRYER = registerWithItem(
            "electric_dryer",
            ElectricDryerBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .sound(BlockSoundSets.METAL)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false),
            item -> item.component(ModDataComponents.POWER_USE, new PowerUse(ElectricDryerBlockEntity.ENERGY_PER_TICK)));

    public static final Block CLIMATE_CABINET = registerWithItem(
            "climate_cabinet",
            ClimateCabinetBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0f)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false),
            item -> item.component(ModDataComponents.POWER_USE, new PowerUse(ClimateCabinetBlockEntity.ENERGY_PER_TICK)));

    public static final String GROW_LAMP_REACH_KEY = "tooltip.stonercraft.grow_lamp.reach";

    public static final Block COPPER_GROW_LAMP = registerGrowLamp("copper_grow_lamp", GrowLampBlock.Tier.COPPER, MapColor.COLOR_ORANGE);
    public static final Block IRON_GROW_LAMP = registerGrowLamp("iron_grow_lamp", GrowLampBlock.Tier.IRON, MapColor.METAL);
    public static final Block GOLDEN_GROW_LAMP = registerGrowLamp("golden_grow_lamp", GrowLampBlock.Tier.GOLDEN, MapColor.GOLD);
    public static final List<Block> GROW_LAMPS = List.of(COPPER_GROW_LAMP, IRON_GROW_LAMP, GOLDEN_GROW_LAMP);

    public static final String LED_GROWTH_KEY = "tooltip.stonercraft.led_grow_panel.growth";

    public static final Block LED_GROW_PANEL = registerWithItem(
            "led_grow_panel",
            LedGrowPanelBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5f)
                    .sound(BlockSoundSets.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ElectricLight.LIT) ? ElectricLight.LIGHT : 0)
                    .pushReaction(PushReaction.POPPED),
            item -> item.component(DataComponents.LORE, new ItemLore(List.of(
                            tooltipLine(Component.translatable(
                                    GROW_LAMP_REACH_KEY, LedGrowPanelBlock.WIDTH, LedGrowPanelBlock.WIDTH, LedGrowPanelBlock.HEIGHT)),
                            tooltipLine(Component.translatable(LED_GROWTH_KEY, HempPlantBlock.LED_SPEED_PERCENT)))))
                    .component(ModDataComponents.POWER_USE, new PowerUse((int) LedGrowPanelBlock.ENERGY_PER_TICK)));

    public static final String GROWBOX_TOOLTIP_KEY = "tooltip.stonercraft.growbox";

    // Not a redstone conductor, like the dryer, so a lever on it does not lock the hopper below
    public static final Block GROWBOX = registerWithItem(
            "growbox",
            GrowboxBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .sound(BlockSoundSets.GLASS)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)
                    .lightLevel(state -> state.getValue(GrowboxBlock.LIT)
                            && state.getValue(GrowboxBlock.HALF) == DoubleBlockHalf.UPPER ? GrowboxBlock.LIGHT : 0),
            item -> item.component(DataComponents.LORE, new ItemLore(List.of(
                            tooltipLine(Component.translatable(GROWBOX_TOOLTIP_KEY, GrowboxBlockEntity.BONUS_FLOWERS)))))
                    .component(ModDataComponents.POWER_USE, new PowerUse(GrowboxBlockEntity.ENERGY_PER_TICK)));

    private static Block registerBong(String name, MapColor color) {
        return registerWithItem(
                name,
                BongBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .strength(0.3f)
                        .sound(BlockSoundSets.GLASS)
                        .noOcclusion()
                        .lightLevel(state -> state.getValue(BongBlock.BOWL) == BongBlock.Bowl.LIT ? BongBlock.LIT_LIGHT : 0)
                        .pushReaction(PushReaction.POPPED),
                // Glass with water and a packed bowl: one per slot
                item -> item.stacksTo(1),
                BongItem::new);
    }

    private static Block registerGrowLamp(String name, GrowLampBlock.Tier tier, MapColor color) {
        // The reach differs between tiers and cannot be seen on the block, so the item says it
        ItemLore lore = new ItemLore(List.of(
                tooltipLine(Component.translatable(GROW_LAMP_REACH_KEY, tier.width(), tier.width(), tier.height()))));
        return registerWithItem(
                name,
                properties -> new GrowLampBlock(tier, properties),
                BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .strength(1.5f)
                        .sound(BlockSoundSets.LANTERN)
                        .noOcclusion()
                        .lightLevel(state -> state.getValue(ElectricLight.LIT) ? ElectricLight.LIGHT : 0)
                        .pushReaction(PushReaction.POPPED),
                item -> item.component(DataComponents.LORE, lore)
                        .component(ModDataComponents.POWER_USE, new PowerUse((int) tier.energyPerTick())));
    }

    // Lore is purple italic by default; this makes it look like a normal tooltip line
    private static Component tooltipLine(MutableComponent line) {
        return line.withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false));
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, StonerCraft.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static Block registerWithItem(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        return registerWithItem(name, factory, properties, UnaryOperator.identity());
    }

    private static Block registerWithItem(
            String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties,
            UnaryOperator<Item.Properties> itemProperties) {
        return registerWithItem(name, factory, properties, itemProperties, BlockItem::new);
    }

    private static Block registerWithItem(
            String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties,
            UnaryOperator<Item.Properties> itemProperties, BiFunction<Block, Item.Properties, Item> itemFactory) {
        Identifier id = StonerCraft.id(name);
        BlockItemId ids = BlockItemId.create(id, id);

        Block block = Registry.register(BuiltInRegistries.BLOCK, ids.block(), factory.apply(properties.setId(ids.block())));
        Item.Properties item = itemProperties.apply(new Item.Properties().useBlockDescriptionPrefix().setId(ids.item()));
        Registry.register(BuiltInRegistries.ITEM, ids.item(), itemFactory.apply(block, item));
        return block;
    }

    public static void initialize() {
        PottedWildHempBlock.registerPlanting();
    }
}
