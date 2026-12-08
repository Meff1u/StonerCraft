package net.meffiu.stonercraft.item;

import java.util.function.Function;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.effect.Edibles;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class ModItems {
    // Flowers default to low quality and the default strain, so items from before 0.3 stack with new ones
    public static final Item HEMP_FLOWER = register(
            "hemp_flower",
            Item::new,
            new Item.Properties()
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
                    // Fresh plant matter, like vanilla flowers; the dried one is worth less
                    .compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
    );
    public static final Item DRIED_HEMP_FLOWER = register(
            "dried_hemp_flower",
            Item::new,
            new Item.Properties()
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
                    .compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );
    // Cooked in the cooking pot; the components come from the flowers
    public static final Item HEMP_BUTTER = register(
            "hemp_butter",
            Item::new,
            new Item.Properties()
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
    );
    // Always edible: they are taken for the effect, not against hunger
    public static final Item HEMP_COOKIE = register(
            "hemp_cookie",
            properties -> new HempEdibleItem(Edibles.Kind.COOKIE, properties),
            new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f).alwaysEdible().build())
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
    );
    public static final Item HEMP_BROWNIE = register(
            "hemp_brownie",
            properties -> new HempEdibleItem(Edibles.Kind.BROWNIE, properties),
            new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4f).alwaysEdible().build())
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
    );
    public static final Item ROLLING_PAPER = register("rolling_paper", RollingPaperItem::new, new Item.Properties());
    // One joint item: what it was rolled from lives in the components
    public static final Item JOINT = register(
            "joint",
            JointItem::new,
            new Item.Properties()
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
                    .component(ModDataComponents.JOINT_PUFFS, 0)
    );
    // Same defaults as the joint, so lighting and going out keep only what differs
    public static final Item LIT_JOINT = register(
            "lit_joint",
            LitJointItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.HEMP_QUALITY, HempQuality.LOW)
                    .component(ModDataComponents.JOINT_PUFFS, 0)
    );
    // The battery is Team Reborn Energy's own component; the item starts empty
    public static final Item VAPORIZER = register("vaporizer", VaporizerItem::new, new Item.Properties().stacksTo(1));
    public static final Item LIGHTER = register("lighter", LighterItem::new, new Item.Properties().stacksTo(1));
    public static final Item GROW_FERTILIZER = register(
            "grow_fertilizer", properties -> new FertilizerItem(Fertilizer.GROWTH, properties), new Item.Properties());
    public static final Item BLOOM_FERTILIZER = register(
            "bloom_fertilizer", properties -> new FertilizerItem(Fertilizer.BLOOM, properties), new Item.Properties());
    public static final Item HEMP_POLLEN = register(
            "hemp_pollen",
            PollenItem::new,
            new Item.Properties().component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
    );
    public static final Item WATERING_CAN = register(
            "watering_can",
            WateringCanItem::new,
            new Item.Properties().stacksTo(1).component(ModDataComponents.WATERING_CAN_WATER, 0)
    );
    // Planting seeds places the hemp plant block, like wheat seeds
    public static final Item HEMP_SEEDS = register(
            "hemp_seeds",
            properties -> new BlockItem(ModBlocks.HEMP_PLANT, properties),
            new Item.Properties()
                    .useItemDescriptionPrefix()
                    .component(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT)
                    .component(ModDataComponents.SHOWS_STRAIN_TRAITS, Unit.INSTANCE)
                    .compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, StonerCraft.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
    }
}
