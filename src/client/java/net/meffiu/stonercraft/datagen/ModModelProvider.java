package net.meffiu.stonercraft.datagen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.IntStream;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.block.AbstractElectricDryingBlock;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.block.ChargerBlock;
import net.meffiu.stonercraft.block.CookingPotBlock;
import net.meffiu.stonercraft.block.CuringJarBlock;
import net.meffiu.stonercraft.block.ElectricLight;
import net.meffiu.stonercraft.block.GrowLampBlock;
import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.WildHempBlock;
import net.meffiu.stonercraft.client.animation.ModPlayerAnimations;
import net.meffiu.stonercraft.client.item.BatteryProperty;
import net.meffiu.stonercraft.client.item.LighterProperty;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.VaporizerItem;
import net.meffiu.stonercraft.item.WateringCanItem;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class ModModelProvider extends FabricModelProvider {
    private static final ModelTemplate DRYING_RACK_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_drying_rack")), Optional.empty(), TextureSlot.TEXTURE);

    // The vanilla cross lowered by 1 px, like vanilla crops, because farmland is only 15 px high
    private static final ModelTemplate HEMP_CROSS_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_hemp_cross")), Optional.empty(), TextureSlot.CROSS);
    // The same cross, lowered onto the soil of a grow pot
    private static final ModelTemplate POTTED_HEMP_CROSS_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_hemp_cross_potted")), Optional.empty(), TextureSlot.CROSS);

    private static final TextureSlot METAL = TextureSlot.create("metal");
    private static final TextureSlot TOP = TextureSlot.create("top");
    private static final TextureSlot PANEL = TextureSlot.create("panel");
    private static final ModelTemplate GROW_LAMP_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_grow_lamp")), Optional.empty(), METAL, TOP, PANEL);
    private static final ModelTemplate GROW_LAMP_HANGING_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_grow_lamp_hanging")), Optional.empty(), METAL, TOP, PANEL);

    private static final TextureSlot CASING = TextureSlot.create("casing");
    private static final TextureSlot DIODES = TextureSlot.create("diodes");
    private static final ModelTemplate LED_PANEL_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_led_grow_panel")), Optional.empty(), CASING, DIODES);
    private static final ModelTemplate LED_PANEL_ITEM_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_led_grow_panel_item")), Optional.empty(), CASING, DIODES);

    private static final TextureSlot GLASS = TextureSlot.create("glass");
    private static final TextureSlot WATER = TextureSlot.create("water");
    private static final TextureSlot LOAD = TextureSlot.create("load");
    private static final ModelTemplate BONG_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_bong")), Optional.empty(), GLASS, METAL);
    private static final ModelTemplate BONG_WATER_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_bong_water")), Optional.empty(), WATER);
    // The lit load glows on its own (light_emission in the template)
    private static final Map<BongBlock.Bowl, ModelTemplate> BONG_LOAD_TEMPLATES = new EnumMap<>(Map.of(
            BongBlock.Bowl.PACKED, new ModelTemplate(Optional.of(StonerCraft.id("block/template_bong_load_packed")), Optional.empty(), LOAD),
            BongBlock.Bowl.LIT, new ModelTemplate(Optional.of(StonerCraft.id("block/template_bong_load_lit")), Optional.empty(), LOAD)));
    // 3D joint held in hand (templates written by docs/art/joint_models.py); a lit joint has one per puff count
    private static final TextureSlot JOINT = TextureSlot.create("joint");
    private static final TextureSlot EMBER = TextureSlot.create("ember");
    private static final ModelTemplate JOINT_HELD_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_joint_held")), Optional.empty(), JOINT);
    private static final List<ModelTemplate> LIT_JOINT_HELD_TEMPLATES = IntStream.range(0, JointItem.MAX_PUFFS)
            .mapToObj(puffs -> new ModelTemplate(Optional.of(StonerCraft.id("item/template_lit_joint_held_" + puffs)),
                    Optional.empty(), JOINT, EMBER))
            .toList();
    // Contexts that show the flat icon; everything else (hands, head) shows the 3D joint
    private static final List<ItemDisplayContext> FLAT_CONTEXTS = List.of(
            ItemDisplayContext.GUI, ItemDisplayContext.GROUND, ItemDisplayContext.FIXED, ItemDisplayContext.ON_SHELF);
    // 3D vaporizer held in hand (template written by docs/art/vaporizer_models.py)
    private static final TextureSlot BODY = TextureSlot.create("body");
    private static final TextureSlot WINDOW = TextureSlot.create("window");
    private static final TextureSlot HERB = TextureSlot.create("herb");
    // Battery LED of the vaporizer: red below the first threshold, then amber, then green
    private static final float BATTERY_AMBER = 0.25f;
    private static final float BATTERY_GREEN = 0.6f;
    private static final TextureSlot LID = TextureSlot.create("lid");
    private static final TextureSlot FLOWER = TextureSlot.create("flower");
    private static final TextureSlot LABEL = TextureSlot.create("label");
    private static final ModelTemplate CURING_JAR_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_curing_jar")), Optional.empty(), GLASS, LID);
    private static final ModelTemplate CURING_JAR_LABEL_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_curing_jar_label")), Optional.empty(), LABEL);
    // Tint of the dust layer of hemp_pollen, so one grey texture serves every strain
    private static final Map<HempStrain, Integer> POLLEN_COLORS = new EnumMap<>(Map.of(
            HempStrain.PLAINS, 0xF2D45C,
            HempStrain.HIGHLAND, 0xC9A6E8,
            HempStrain.SAVANNA, 0xF0A050,
            HempStrain.JUNGLE, 0xA8E6D8));
    private static final TextureSlot SIDE = TextureSlot.create("side");
    private static final ModelTemplate GROW_POT_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_grow_pot")), Optional.empty(), SIDE, TOP);
    private static final TextureSlot LED = TextureSlot.create("led");
    private static final ModelTemplate VAPORIZER_HELD_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_vaporizer_held")), Optional.empty(), BODY, WINDOW, LED);
    // Loaded: a block of buds inside the glass
    private static final ModelTemplate VAPORIZER_HELD_LOADED_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_vaporizer_held_loaded")), Optional.empty(), BODY, WINDOW, LED, HERB);
    // Loading from the other hand: the mouthpiece pulled off, before and after the buds drop in
    private static final ModelTemplate VAPORIZER_HELD_OPEN_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_vaporizer_held_open")), Optional.empty(), BODY, WINDOW, LED);
    private static final ModelTemplate VAPORIZER_HELD_OPEN_LOADED_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_vaporizer_held_open_loaded")), Optional.empty(), BODY, WINDOW, LED, HERB);
    // 3D lighter in hand: shut, lid open, burning (the flame is animated and glows)
    private static final TextureSlot FLAME = TextureSlot.create("flame");
    private static final ModelTemplate LIGHTER_HELD_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_lighter_held")), Optional.empty(), BODY);
    private static final ModelTemplate LIGHTER_HELD_OPEN_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_lighter_held_open")), Optional.empty(), BODY);
    private static final ModelTemplate LIGHTER_HELD_LIT_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_lighter_held_lit")), Optional.empty(), BODY, FLAME);
    // 3D watering can in hand: empty (no water surface), about half and more than half full
    private static final ModelTemplate WATERING_CAN_HELD_EMPTY_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_watering_can_held_empty")), Optional.empty(), BODY);
    private static final ModelTemplate WATERING_CAN_HELD_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_watering_can_held")), Optional.empty(), BODY, WATER);
    private static final ModelTemplate WATERING_CAN_HELD_FULL_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("item/template_watering_can_held_full")), Optional.empty(), BODY, WATER);
    private static final ModelTemplate CHARGER_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_charger")), Optional.empty(), SIDE, TOP);
    // The lit LED glows on its own (light_emission in the template)
    private static final ModelTemplate CHARGER_LED_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_charger_led")), Optional.empty(), LED);
    private static final ModelTemplate CHARGER_LED_LIT_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_charger_led_lit")), Optional.empty(), LED);
    // Overlays written by docs/art/drying.py: the glowing coil while charging, the spinning dryer fan
    private static final TextureSlot COIL = TextureSlot.create("coil");
    private static final ModelTemplate CHARGER_COIL_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_charger_coil")), Optional.empty(), COIL);
    private static final TextureSlot FAN = TextureSlot.create("fan");
    private static final TextureSlot BACK = TextureSlot.create("back");
    private static final ModelTemplate ELECTRIC_DRYER_FAN_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_electric_dryer_fan")), Optional.empty(), FAN);
    private static final TextureSlot FRONT = TextureSlot.create("front");
    private static final TextureSlot INSIDE = TextureSlot.create("inside");
    private static final TextureSlot TRAY = TextureSlot.create("tray");
    private static final TextureSlot RIM = TextureSlot.create("rim");
    private static final TextureSlot HANDLE = TextureSlot.create("handle");
    private static final TextureSlot LEG = TextureSlot.create("leg");
    private static final TextureSlot CONTENTS = TextureSlot.create("contents");
    private static final ModelTemplate COOKING_POT_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_cooking_pot")), Optional.empty(), SIDE, INSIDE, RIM, HANDLE);
    private static final ModelTemplate COOKING_POT_CONTENTS_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_cooking_pot_contents")), Optional.empty(), CONTENTS);
    private static final ModelTemplate COOKING_POT_TRIPOD_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_cooking_pot_tripod")), Optional.empty(), LEG);
    private static final TextureSlot SOIL = TextureSlot.create("soil");
    private static final TextureSlot HOOD = TextureSlot.create("hood");
    private static final TextureSlot LAMP = TextureSlot.create("lamp");
    private static final ModelTemplate GROWBOX_LOWER_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_growbox_lower")), Optional.empty(), FRONT, SIDE, SOIL, GLASS);
    private static final ModelTemplate GROWBOX_UPPER_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_growbox_upper")), Optional.empty(), GLASS, HOOD, TOP, LAMP);
    // EnumMaps keep the generated blockstate in a stable order
    private static final Map<Direction, VariantMutator> HORIZONTAL_ROTATION = new EnumMap<>(Map.of(
            Direction.NORTH, BlockModelGenerators.NOP,
            Direction.EAST, BlockModelGenerators.Y_ROT_90,
            Direction.SOUTH, BlockModelGenerators.Y_ROT_180,
            Direction.WEST, BlockModelGenerators.Y_ROT_270));

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModels) {
        createWildHemp(blockModels);
        createHempPlant(blockModels);
        createDryingRack(blockModels);
        createBongs(blockModels);
        createCuringJar(blockModels);
        createGrowPot(blockModels);
        createCookingPot(blockModels);
        createCharger(blockModels);
        createDryingCabinet(blockModels, ModBlocks.ELECTRIC_DRYER, "electric_dryer", "_tray", true);
        createDryingCabinet(blockModels, ModBlocks.CLIMATE_CABINET, "climate_cabinet", "_shelf", false);
        ModBlocks.GROW_LAMPS.forEach(lamp -> createGrowLamp(blockModels, lamp));
        createLedGrowPanel(blockModels);
        createGrowbox(blockModels);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
        BatteryProperty.register();
        LighterProperty.register();
        // Untinted by default; the drying rack renderer sets the colour to show drying progress
        strainSelect(itemModels.itemModelOutput, ModItems.HEMP_FLOWER, strain -> ItemModelUtils.tintedModel(
                flatStrainModel(itemModels, ModItems.HEMP_FLOWER, strain), new CustomModelDataSource(0, 0xFFFFFF)));
        strainSelect(itemModels.itemModelOutput, ModItems.DRIED_HEMP_FLOWER,
                strain -> ItemModelUtils.plainModel(flatStrainModel(itemModels, ModItems.DRIED_HEMP_FLOWER, strain)));
        strainSelect(itemModels.itemModelOutput, ModItems.HEMP_SEEDS,
                strain -> ItemModelUtils.plainModel(flatStrainModel(itemModels, ModItems.HEMP_SEEDS, strain)));
        // Paper (untinted) under a dust layer in the strain's pollen colour
        Identifier pollen = ModelTemplates.TWO_LAYERED_ITEM.create(ModItems.HEMP_POLLEN, TextureMapping.layered(
                TextureMapping.getItemTexture(ModItems.HEMP_POLLEN), TextureMapping.getItemTexture(ModItems.HEMP_POLLEN, "_dust")),
                itemModels.modelOutput);
        strainSelect(itemModels.itemModelOutput, ModItems.HEMP_POLLEN, strain -> ItemModelUtils.tintedModel(
                pollen, ItemModelUtils.constantTint(0xFFFFFF), ItemModelUtils.constantTint(POLLEN_COLORS.get(strain))));
        itemModels.generateFlatItem(ModItems.GROW_FERTILIZER, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.BLOOM_FERTILIZER, ModelTemplates.FLAT_ITEM);
        createWateringCan(itemModels);
        itemModels.generateFlatItem(ModItems.HEMP_BUTTER, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEMP_COOKIE, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEMP_BROWNIE, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ROLLING_PAPER, ModelTemplates.FLAT_ITEM);
        createJoints(itemModels);
        createVaporizer(itemModels);
        createLighter(itemModels);
    }

    // Flat icon (lid open) in the inventory, on the ground and in frames; in hand a 3D lighter whose lid and flame
    // follow what the other hand is lighting (stonercraft:lighter)
    private static void createLighter(ItemModelGenerators itemModels) {
        Item lighter = ModItems.LIGHTER;
        TextureMapping body = new TextureMapping().put(BODY, TextureMapping.getItemTexture(lighter, "_held"));
        Identifier shut = LIGHTER_HELD_TEMPLATE.create(ModelLocationUtils.getModelLocation(lighter, "_held"), body,
                itemModels.modelOutput);
        Identifier open = LIGHTER_HELD_OPEN_TEMPLATE.create(ModelLocationUtils.getModelLocation(lighter, "_held_open"), body,
                itemModels.modelOutput);
        Identifier lit = LIGHTER_HELD_LIT_TEMPLATE.create(ModelLocationUtils.getModelLocation(lighter, "_held_lit"),
                body.copyAndUpdate(FLAME, TextureMapping.getItemTexture(lighter, "_flame")), itemModels.modelOutput);
        itemModels.itemModelOutput.accept(lighter, inHand(
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(lighter, ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.rangeSelect(new LighterProperty(), ItemModelUtils.plainModel(shut),
                        ItemModelUtils.override(ItemModelUtils.plainModel(open), ModPlayerAnimations.LIGHTER_OPEN),
                        ItemModelUtils.override(ItemModelUtils.plainModel(lit), ModPlayerAnimations.LIGHTER_BURNING))));
    }

    // Water shows in the can's opening: empty, about half (the fallback) or more than half full.
    // Flat icon in the inventory, on the ground and in frames; a 3D can in hand with the water at the same level.
    private static void createWateringCan(ItemModelGenerators itemModels) {
        Item can = ModItems.WATERING_CAN;
        TextureMapping held = new TextureMapping()
                .put(BODY, TextureMapping.getItemTexture(can, "_held"))
                .put(WATER, TextureMapping.getItemTexture(can, "_water"));
        itemModels.itemModelOutput.accept(can, inHand(
                wateringCanLevels(
                        itemModels.createFlatItemModel(can, "_empty", ModelTemplates.FLAT_ITEM),
                        itemModels.createFlatItemModel(can, ModelTemplates.FLAT_ITEM),
                        itemModels.createFlatItemModel(can, "_full", ModelTemplates.FLAT_ITEM)),
                wateringCanLevels(
                        WATERING_CAN_HELD_EMPTY_TEMPLATE.create(ModelLocationUtils.getModelLocation(can, "_held_empty"),
                                new TextureMapping().put(BODY, TextureMapping.getItemTexture(can, "_held")), itemModels.modelOutput),
                        WATERING_CAN_HELD_TEMPLATE.create(ModelLocationUtils.getModelLocation(can, "_held"), held, itemModels.modelOutput),
                        WATERING_CAN_HELD_FULL_TEMPLATE.create(ModelLocationUtils.getModelLocation(can, "_held_full"), held,
                                itemModels.modelOutput))));
    }

    private static ItemModel.Unbaked wateringCanLevels(Identifier empty, Identifier half, Identifier full) {
        List<Integer> moreThanHalf = new ArrayList<>();
        for (int water = WateringCanItem.CAPACITY / 2 + 1; water <= WateringCanItem.CAPACITY; water++) {
            moreThanHalf.add(water);
        }
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.WATERING_CAN_WATER),
                ItemModelUtils.plainModel(half),
                ItemModelUtils.when(0, ItemModelUtils.plainModel(empty)),
                ItemModelUtils.when(moreThanHalf, ItemModelUtils.plainModel(full)));
    }

    // Flat icon in the inventory, on the ground and in frames; a small 3D joint in hand. The lit joint burns down
    // (one look per joint_puffs value) and its ember glows brighter while the player takes a puff.
    private static void createJoints(ItemModelGenerators itemModels) {
        TextureMapping held = new TextureMapping().put(JOINT, TextureMapping.getItemTexture(ModItems.JOINT, "_held"));
        Identifier jointHeld = JOINT_HELD_TEMPLATE.create(
                ModelLocationUtils.getModelLocation(ModItems.JOINT, "_held"), held, itemModels.modelOutput);
        itemModels.itemModelOutput.accept(ModItems.JOINT, inHand(
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.JOINT, ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.plainModel(jointHeld)));

        Item lit = ModItems.LIT_JOINT;
        List<SelectItemModel.SwitchCase<Integer>> flatCases = new ArrayList<>();
        List<SelectItemModel.SwitchCase<Integer>> heldCases = new ArrayList<>();
        for (int puffs = 0; puffs < JointItem.MAX_PUFFS; puffs++) {
            String suffix = "_" + puffs;
            ItemModel.Unbaked flat = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(),
                    ItemModelUtils.plainModel(itemModels.createFlatItemModel(lit, suffix + "_puffing", ModelTemplates.FLAT_ITEM)),
                    ItemModelUtils.plainModel(itemModels.createFlatItemModel(lit, suffix, ModelTemplates.FLAT_ITEM)));
            ModelTemplate template = LIT_JOINT_HELD_TEMPLATES.get(puffs);
            ItemModel.Unbaked inHand = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(),
                    ItemModelUtils.plainModel(template.create(ModelLocationUtils.getModelLocation(lit, "_held" + suffix + "_puffing"),
                            held.copyAndUpdate(EMBER, TextureMapping.getItemTexture(ModItems.JOINT, "_ember_puffing")), itemModels.modelOutput)),
                    ItemModelUtils.plainModel(template.create(ModelLocationUtils.getModelLocation(lit, "_held" + suffix),
                            held.copyAndUpdate(EMBER, TextureMapping.getItemTexture(ModItems.JOINT, "_ember")), itemModels.modelOutput)));
            flatCases.add(ItemModelUtils.when(puffs, flat));
            heldCases.add(ItemModelUtils.when(puffs, inHand));
        }
        ComponentContents<Integer> puffs = new ComponentContents<>(ModDataComponents.JOINT_PUFFS);
        itemModels.itemModelOutput.accept(lit, inHand(
                ItemModelUtils.select(puffs, flatCases.getFirst().model(), flatCases),
                ItemModelUtils.select(puffs, heldCases.getFirst().model(), heldCases)));
    }

    private static ItemModel.Unbaked inHand(ItemModel.Unbaked flat, ItemModel.Unbaked held) {
        return ItemModelUtils.select(new DisplayContext(), held, ItemModelUtils.when(FLAT_CONTEXTS, flat));
    }

    // Flat icon: the pen with its chamber window (empty, loaded, residue, glowing during a puff) under a battery LED layer.
    // In hand: the 3D pen with the same window looks and LED, and the loading steps while flower goes in from the other hand.
    private static void createVaporizer(ItemModelGenerators itemModels) {
        itemModels.itemModelOutput.accept(ModItems.VAPORIZER, inHand(
                vaporizerTree((look, led) -> vaporizerFlat(itemModels, look, led), false),
                vaporizerTree((look, led) -> vaporizerHeld(itemModels, look, led), true)));
    }

    private static ItemModel.Unbaked vaporizerTree(BiFunction<String, String, ItemModel.Unbaked> leaf, boolean loadingSteps) {
        ItemModel.Unbaked loadedUsing = dirtySelect(withBattery(leaf, "_loaded_glow"), withBattery(leaf, "_loaded_dirty_glow"));
        ItemModel.Unbaked loaded = dirtySelect(withBattery(leaf, "_loaded"), withBattery(leaf, "_loaded_dirty"));
        ItemModel.Unbaked empty = dirtySelect(withBattery(leaf, ""), withBattery(leaf, "_dirty"));
        // An empty chamber is only ever in use while it is being loaded
        ItemModel.Unbaked emptyUsing = loadingSteps
                ? ItemModelUtils.rangeSelect(new UseDuration(false), empty,
                        ItemModelUtils.override(dirtySelect(withBattery(leaf, "_open"), withBattery(leaf, "_open_dirty")),
                                VaporizerItem.LOAD_OPEN_TICK),
                        ItemModelUtils.override(dirtySelect(withBattery(leaf, "_open_loaded"), withBattery(leaf, "_open_loaded_dirty")),
                                VaporizerItem.LOAD_DROP_TICK),
                        ItemModelUtils.override(loaded, VaporizerItem.LOAD_CLOSE_TICK))
                : empty;
        return ItemModelUtils.conditional(ItemModelUtils.hasComponent(ModDataComponents.VAPORIZER_CHAMBER),
                ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), loadedUsing, loaded),
                ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), emptyUsing, empty));
    }

    // Residue is capped at the dirty threshold, so the pen looks dirty exactly when it smokes dirty
    private static ItemModel.Unbaked dirtySelect(ItemModel.Unbaked clean, ItemModel.Unbaked dirty) {
        return ItemModelUtils.select(new ComponentContents<>(ModDataComponents.VAPORIZER_RESIDUE), clean,
                ItemModelUtils.when(VaporizerItem.PUFFS_UNTIL_DIRTY, dirty));
    }

    private static ItemModel.Unbaked withBattery(BiFunction<String, String, ItemModel.Unbaked> leaf, String look) {
        return ItemModelUtils.rangeSelect(new BatteryProperty(), leaf.apply(look, "red"),
                ItemModelUtils.override(leaf.apply(look, "amber"), BATTERY_AMBER),
                ItemModelUtils.override(leaf.apply(look, "green"), BATTERY_GREEN));
    }

    // item/vaporizer<look>_<led>: textures item/vaporizer<look> and item/vaporizer_led_<led>
    private static ItemModel.Unbaked vaporizerFlat(ItemModelGenerators itemModels, String look, String led) {
        Item item = ModItems.VAPORIZER;
        return ItemModelUtils.plainModel(ModelTemplates.TWO_LAYERED_ITEM.create(
                ModelLocationUtils.getModelLocation(item, look + "_" + led),
                TextureMapping.layered(TextureMapping.getItemTexture(item, look), TextureMapping.getItemTexture(item, "_led_" + led)),
                itemModels.modelOutput));
    }

    // item/vaporizer_held<look>_<led>: body sheet, clear or dirty glass, the LED colour, buds inside when loaded,
    // the mouthpiece off when open
    private static ItemModel.Unbaked vaporizerHeld(ItemModelGenerators itemModels, String look, String led) {
        Item item = ModItems.VAPORIZER;
        boolean loaded = look.contains("_loaded");
        boolean open = look.startsWith("_open");
        TextureMapping textures = new TextureMapping()
                .put(BODY, TextureMapping.getItemTexture(item, "_held"))
                .put(WINDOW, TextureMapping.getItemTexture(item, look.contains("dirty") ? "_glass_dirty" : "_glass"))
                .put(LED, TextureMapping.getItemTexture(item, "_led_" + led));
        if (loaded) {
            textures.put(HERB, TextureMapping.getItemTexture(item, look.endsWith("_glow") ? "_herb_glow" : "_herb"));
        }
        ModelTemplate template = open
                ? (loaded ? VAPORIZER_HELD_OPEN_LOADED_TEMPLATE : VAPORIZER_HELD_OPEN_TEMPLATE)
                : (loaded ? VAPORIZER_HELD_LOADED_TEMPLATE : VAPORIZER_HELD_TEMPLATE);
        return ItemModelUtils.plainModel(template.create(
                ModelLocationUtils.getModelLocation(item, "_held" + look + "_" + led), textures, itemModels.modelOutput));
    }

    // Each strain item looks like its strain: a select on the hemp_strain component, plains as fallback
    private static void strainSelect(ItemModelOutput output, Item item, Function<HempStrain, ItemModel.Unbaked> modelFactory) {
        Map<HempStrain, ItemModel.Unbaked> models = new EnumMap<>(HempStrain.class);
        List<SelectItemModel.SwitchCase<HempStrain>> cases = new ArrayList<>();
        for (HempStrain strain : HempStrain.values()) {
            ItemModel.Unbaked model = modelFactory.apply(strain);
            models.put(strain, model);
            cases.add(ItemModelUtils.when(strain, model));
        }
        output.accept(item, ItemModelUtils.select(
                new ComponentContents<>(ModDataComponents.HEMP_STRAIN), models.get(HempStrain.DEFAULT), cases));
    }

    // item/<item>_<strain> with texture item/<item>_<strain>
    private static Identifier flatStrainModel(ItemModelGenerators itemModels, Item item, HempStrain strain) {
        String suffix = "_" + strain.getSerializedName();
        return ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item, suffix),
                TextureMapping.layer0(TextureMapping.getItemTexture(item, suffix)), itemModels.modelOutput);
    }

    // Cross model per strain; the item uses the same block texture as a flat item
    private static void createWildHemp(BlockModelGenerators blockModels) {
        Block block = ModBlocks.WILD_HEMP;
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(WildHempBlock.STRAIN).generate(
                        strain -> createCross(blockModels, BlockModelGenerators.PlantType.NOT_TINTED.getCross(),
                                block, "_" + strain.getSerializedName()))));

        // Vanilla flower pot cross with the same per-strain texture
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.POTTED_WILD_HEMP).with(
                PropertyDispatch.initial(WildHempBlock.STRAIN).generate(strain -> {
                    String suffix = "_" + strain.getSerializedName();
                    return BlockModelGenerators.plainVariant(BlockModelGenerators.PlantType.NOT_TINTED.getCrossPot()
                            .createWithSuffix(ModBlocks.POTTED_WILD_HEMP, suffix,
                                    TextureMapping.plant(TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput));
                })));

        Item item = block.asItem();
        strainSelect(blockModels.itemModelOutput, item, strain -> {
            String suffix = "_" + strain.getSerializedName();
            return ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item, suffix),
                    TextureMapping.layer0(TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput));
        });
    }

    // Cross models: block/hemp_plant_<strain>_<stage> for the lower half, block/hemp_plant_<strain>_<stage>_top
    // for the upper half of two-block stages. An upper half never exists in one-block stages, but the
    // dispatch must cover every state, so it reuses the lower model there.
    private static void createHempPlant(BlockModelGenerators blockModels) {
        HempPlantModels field = hempPlantModels(blockModels, HEMP_CROSS_TEMPLATE, "");
        HempPlantModels potted = hempPlantModels(blockModels, POTTED_HEMP_CROSS_TEMPLATE, "_potted");

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.HEMP_PLANT).with(
                PropertyDispatch.initial(HempPlantBlock.STRAIN, HempPlantBlock.AGE, HempPlantBlock.HALF, HempPlantBlock.POTTED)
                        .generate((HempStrain strain, Integer age, DoubleBlockHalf half, Boolean inPot) -> {
                            HempPlantModels models = inPot ? potted : field;
                            return (half == DoubleBlockHalf.LOWER ? models.lower() : models.upper())
                                    .get(strain).get(HempGrowthStage.byAge(age));
                        })
        ));
    }

    /** A cross model per strain, stage and half; {@code ending} tells the model files of two templates apart. */
    private static HempPlantModels hempPlantModels(BlockModelGenerators blockModels, ModelTemplate template, String ending) {
        Map<HempStrain, Map<HempGrowthStage, MultiVariant>> lower = new EnumMap<>(HempStrain.class);
        Map<HempStrain, Map<HempGrowthStage, MultiVariant>> upper = new EnumMap<>(HempStrain.class);
        for (HempStrain strain : HempStrain.values()) {
            Map<HempGrowthStage, MultiVariant> strainLower = new EnumMap<>(HempGrowthStage.class);
            Map<HempGrowthStage, MultiVariant> strainUpper = new EnumMap<>(HempGrowthStage.class);
            for (HempGrowthStage stage : HempGrowthStage.values()) {
                String suffix = "_" + strain.getSerializedName() + "_" + stage.getSerializedName();
                MultiVariant lowerModel = hempCross(blockModels, template, suffix, ending);
                strainLower.put(stage, lowerModel);
                strainUpper.put(stage, stage.isDouble()
                        ? hempCross(blockModels, template, suffix + "_top", ending) : lowerModel);
            }
            lower.put(strain, strainLower);
            upper.put(strain, strainUpper);
        }
        return new HempPlantModels(lower, upper);
    }

    private static MultiVariant hempCross(BlockModelGenerators blockModels, ModelTemplate template, String suffix, String ending) {
        Block block = ModBlocks.HEMP_PLANT;
        TextureMapping texture = TextureMapping.cross(TextureMapping.getBlockTexture(block, suffix));
        return BlockModelGenerators.plainVariant(template.createWithSuffix(block, suffix + ending, texture, blockModels.modelOutput));
    }

    private record HempPlantModels(Map<HempStrain, Map<HempGrowthStage, MultiVariant>> lower,
            Map<HempStrain, Map<HempGrowthStage, MultiVariant>> upper) {
    }

    // The frame geometry lives in the hand-written template; datagen only fills in the texture
    private static void createDryingRack(BlockModelGenerators blockModels) {
        Block block = ModBlocks.DRYING_RACK;
        Identifier model = DRYING_RACK_TEMPLATE.create(block, TextureMapping.defaultTexture(block), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModels.registerSimpleItemModel(block, model);
    }

    // Multipart: the glass body always, plus the water and the bowl load when the state has them.
    // The water sits in the middle, so only the body and the load turn with the facing.
    // Every colour shares the water, load and metal of the plain bong; only the glass body differs.
    private static void createBongs(BlockModelGenerators blockModels) {
        Block block = ModBlocks.BONG;
        Map<BongBlock.Water, Identifier> waters = new EnumMap<>(BongBlock.Water.class);
        for (BongBlock.Water water : List.of(BongBlock.Water.CLEAN, BongBlock.Water.DIRTY)) {
            String suffix = "_water_" + water.getSerializedName();
            waters.put(water, BONG_WATER_TEMPLATE.createWithSuffix(block, suffix,
                    TextureMapping.singleSlot(WATER, TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput));
        }

        Map<BongBlock.Bowl, Identifier> loads = new EnumMap<>(BongBlock.Bowl.class);
        BONG_LOAD_TEMPLATES.forEach((bowl, template) -> {
            String suffix = "_bowl_" + bowl.getSerializedName();
            loads.put(bowl, template.createWithSuffix(block, suffix,
                    TextureMapping.singleSlot(LOAD, TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput));
        });

        ModBlocks.BONGS.forEach(bong -> createBong(blockModels, bong, waters, loads));
    }

    private static void createBong(BlockModelGenerators blockModels, Block block,
            Map<BongBlock.Water, Identifier> waters, Map<BongBlock.Bowl, Identifier> loads) {
        TextureMapping bodyTextures = new TextureMapping()
                .put(GLASS, TextureMapping.getBlockTexture(block, "_glass"))
                .put(METAL, TextureMapping.getBlockTexture(ModBlocks.BONG, "_metal"));
        Identifier body = BONG_TEMPLATE.create(block, bodyTextures, blockModels.modelOutput);
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block);

        waters.forEach((water, model) -> generator.with(
                BlockModelGenerators.condition().term(BongBlock.WATER, water), BlockModelGenerators.plainVariant(model)));
        HORIZONTAL_ROTATION.forEach((facing, rotation) -> {
            generator.with(BlockModelGenerators.condition().term(BongBlock.FACING, facing),
                    BlockModelGenerators.plainVariant(body).with(rotation));
            loads.forEach((bowl, model) -> generator.with(
                    BlockModelGenerators.condition().term(BongBlock.FACING, facing).term(BongBlock.BOWL, bowl),
                    BlockModelGenerators.plainVariant(model).with(rotation)));
        });

        blockModels.blockStateOutput.accept(generator);
        blockModels.itemModelOutput.accept(block.asItem(), bongItemModel(body, waters, loads));
    }

    // The carried bong shows what is in it, from its components; the ember glows while it is smoked
    private static ItemModel.Unbaked bongItemModel(Identifier body,
            Map<BongBlock.Water, Identifier> waters, Map<BongBlock.Bowl, Identifier> loads) {
        ItemModel.Unbaked none = new EmptyModel.Unbaked();
        List<SelectItemModel.SwitchCase<BongBlock.Water>> waterCases = new ArrayList<>();
        waters.forEach((water, model) -> waterCases.add(ItemModelUtils.when(water, ItemModelUtils.plainModel(model))));
        return ItemModelUtils.composite(
                ItemModelUtils.plainModel(body),
                ItemModelUtils.select(new ComponentContents<>(ModDataComponents.BONG_WATER), none, waterCases),
                ItemModelUtils.conditional(ItemModelUtils.hasComponent(ModDataComponents.BONG_LOAD),
                        ItemModelUtils.conditional(ItemModelUtils.isUsingItem(),
                                ItemModelUtils.plainModel(loads.get(BongBlock.Bowl.LIT)),
                                ItemModelUtils.plainModel(loads.get(BongBlock.Bowl.PACKED))),
                        none));
    }

    // Multipart: the empty jar, the flowers up to the fill level, and a label once they are cured
    private static void createCuringJar(BlockModelGenerators blockModels) {
        Block block = ModBlocks.CURING_JAR;
        TextureMapping jarTextures = new TextureMapping()
                .put(GLASS, TextureMapping.getBlockTexture(block, "_glass"))
                .put(LID, TextureMapping.getBlockTexture(block, "_lid"));
        Identifier jar = CURING_JAR_TEMPLATE.create(block, jarTextures, blockModels.modelOutput);
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block).with(BlockModelGenerators.plainVariant(jar));

        for (int fill = 1; fill <= 3; fill++) {
            String suffix = "_fill" + fill;
            ModelTemplate template = new ModelTemplate(
                    Optional.of(StonerCraft.id("block/template_curing_jar" + suffix)), Optional.empty(), FLOWER);
            Identifier model = template.createWithSuffix(block, suffix,
                    TextureMapping.singleSlot(FLOWER, TextureMapping.getBlockTexture(block, "_flower")), blockModels.modelOutput);
            generator.with(BlockModelGenerators.condition().term(CuringJarBlock.FILL, fill), BlockModelGenerators.plainVariant(model));
        }

        Identifier label = CURING_JAR_LABEL_TEMPLATE.createWithSuffix(block, "_label",
                TextureMapping.singleSlot(LABEL, TextureMapping.getBlockTexture(block, "_label")), blockModels.modelOutput);
        generator.with(BlockModelGenerators.condition().term(CuringJarBlock.CURED, true), BlockModelGenerators.plainVariant(label));

        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, jar);
    }

    // Multipart: the pot, the surface of what is in it, and the tripod legs over a campfire
    private static void createCookingPot(BlockModelGenerators blockModels) {
        Block block = ModBlocks.COOKING_POT;
        TextureMapping bodyTextures = new TextureMapping()
                .put(SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(INSIDE, TextureMapping.getBlockTexture(block, "_inside"))
                .put(RIM, TextureMapping.getBlockTexture(block, "_rim"))
                .put(HANDLE, TextureMapping.getBlockTexture(block, "_handle"));
        Identifier body = COOKING_POT_TEMPLATE.create(block, bodyTextures, blockModels.modelOutput);
        Identifier tripod = COOKING_POT_TRIPOD_TEMPLATE.createWithSuffix(block, "_tripod",
                TextureMapping.singleSlot(LEG, TextureMapping.getBlockTexture(block, "_leg")), blockModels.modelOutput);
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(body))
                .with(BlockModelGenerators.condition().term(CookingPotBlock.TRIPOD, true), BlockModelGenerators.plainVariant(tripod));

        // The surface of a finished batch is the butter
        Map<CookingPotBlock.Contents, String> surfaces = new EnumMap<>(Map.of(
                CookingPotBlock.Contents.MILK, "_milk",
                CookingPotBlock.Contents.COOKING, "_cooking",
                CookingPotBlock.Contents.DONE, "_butter"));
        surfaces.forEach((contents, suffix) -> {
            Identifier model = COOKING_POT_CONTENTS_TEMPLATE.createWithSuffix(block, suffix,
                    TextureMapping.singleSlot(CONTENTS, TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput);
            generator.with(BlockModelGenerators.condition().term(CookingPotBlock.CONTENTS, contents),
                    BlockModelGenerators.plainVariant(model));
        });

        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, body);
    }

    // One pot shape; the soil on top darkens with the water level (dry, damp, wet)
    private static void createGrowPot(BlockModelGenerators blockModels) {
        Block block = ModBlocks.GROW_POT;
        Identifier dry = growPotModel(blockModels, block, "", "_dry");
        Identifier damp = growPotModel(blockModels, block, "_damp", "_damp");
        Identifier wet = growPotModel(blockModels, block, "_wet", "_wet");

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(GrowPotBlock.WATER).generate(water -> BlockModelGenerators.plainVariant(
                        water == 0 ? dry : water <= GrowPotBlock.MAX_WATER / 2 ? damp : wet))));
        blockModels.registerSimpleItemModel(block, dry);
    }

    private static Identifier growPotModel(BlockModelGenerators blockModels, Block block, String suffix, String soil) {
        TextureMapping textures = new TextureMapping()
                .put(SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TOP, TextureMapping.getBlockTexture(block, "_top" + soil));
        return GROW_POT_TEMPLATE.createWithSuffix(block, suffix, textures, blockModels.modelOutput);
    }

    // Multipart: the symmetric body, plus the LED on the front, turned with the facing and lit while charging
    private static void createCharger(BlockModelGenerators blockModels) {
        Block block = ModBlocks.CHARGER;
        TextureMapping bodyTextures = new TextureMapping()
                .put(SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TOP, TextureMapping.getBlockTexture(block, "_top"));
        Identifier body = CHARGER_TEMPLATE.create(block, bodyTextures, blockModels.modelOutput);
        Identifier led = CHARGER_LED_TEMPLATE.createWithSuffix(block, "_led",
                TextureMapping.singleSlot(LED, TextureMapping.getBlockTexture(block, "_led")), blockModels.modelOutput);
        Identifier ledLit = CHARGER_LED_LIT_TEMPLATE.createWithSuffix(block, "_led_lit",
                TextureMapping.singleSlot(LED, TextureMapping.getBlockTexture(block, "_led_lit")), blockModels.modelOutput);

        Identifier coil = CHARGER_COIL_TEMPLATE.createWithSuffix(block, "_coil_lit",
                TextureMapping.singleSlot(COIL, TextureMapping.getBlockTexture(block, "_coil_lit")), blockModels.modelOutput);

        // The coil is symmetric, so it needs no rotation
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block).with(BlockModelGenerators.plainVariant(body))
                .with(BlockModelGenerators.condition().term(ChargerBlock.CHARGING, true), BlockModelGenerators.plainVariant(coil));
        HORIZONTAL_ROTATION.forEach((facing, rotation) -> {
            for (boolean charging : new boolean[] {false, true}) {
                generator.with(BlockModelGenerators.condition().term(ChargerBlock.FACING, facing).term(ChargerBlock.CHARGING, charging),
                        BlockModelGenerators.plainVariant(charging ? ledLit : led).with(rotation));
            }
        });
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, body);
    }

    // Multipart: the cabinet and its LED turned with the facing, plus flowers on the filled trays,
    // which take the dried colour once everything is done. Geometry: template_<name>*.json.
    // With a fan, the back of the casing has its own texture with a still fan, and a spinning one covers it while it dries.
    private static void createDryingCabinet(BlockModelGenerators blockModels, Block block, String name, String traySuffix,
            boolean fan) {
        String template = "block/template_" + name;
        ModelTemplate bodyTemplate = new ModelTemplate(
                Optional.of(StonerCraft.id(template)), Optional.empty(), FRONT, SIDE, BACK, TOP, INSIDE, GLASS, TRAY);
        ModelTemplate ledTemplate = new ModelTemplate(Optional.of(StonerCraft.id(template + "_led")), Optional.empty(), LED);
        TextureMapping bodyTextures = new TextureMapping();
        Map.of(FRONT, "_front", SIDE, "_side", BACK, fan ? "_back" : "_side", TOP, "_top", INSIDE, "_inside",
                        GLASS, "_glass", TRAY, traySuffix)
                .forEach((slot, suffix) -> bodyTextures.put(slot, TextureMapping.getBlockTexture(block, suffix)));
        Identifier body = bodyTemplate.create(block, bodyTextures, blockModels.modelOutput);
        Identifier ledOff = cabinetLedModel(blockModels, block, ledTemplate, "_led");
        Identifier ledOn = cabinetLedModel(blockModels, block, ledTemplate, "_led_on");
        Identifier ledDone = cabinetLedModel(blockModels, block, ledTemplate, "_led_done");
        // Per fill level: fresh flowers first, dried ones second
        List<List<Identifier>> flowers = new ArrayList<>();
        for (int fill = 1; fill <= 4; fill++) {
            ModelTemplate fillTemplate = new ModelTemplate(
                    Optional.of(StonerCraft.id(template + "_fill" + fill)), Optional.empty(), FLOWER);
            flowers.add(List.of(
                    fillTemplate.createWithSuffix(block, "_fill" + fill,
                            TextureMapping.singleSlot(FLOWER, TextureMapping.getBlockTexture(block, "_flower")), blockModels.modelOutput),
                    fillTemplate.createWithSuffix(block, "_fill" + fill + "_dried",
                            TextureMapping.singleSlot(FLOWER, TextureMapping.getBlockTexture(block, "_flower_dried")), blockModels.modelOutput)));
        }

        Identifier fanOn = fan ? ELECTRIC_DRYER_FAN_TEMPLATE.createWithSuffix(block, "_fan_on",
                TextureMapping.singleSlot(FAN, TextureMapping.getBlockTexture(block, "_fan_on")), blockModels.modelOutput) : null;

        MultiPartGenerator generator = MultiPartGenerator.multiPart(block);
        HORIZONTAL_ROTATION.forEach((facing, rotation) -> {
            generator.with(BlockModelGenerators.condition().term(AbstractElectricDryingBlock.FACING, facing),
                    BlockModelGenerators.plainVariant(body).with(rotation));
            if (fanOn != null) {
                // Dries only with power, something on the trays and something still fresh
                generator.with(BlockModelGenerators.condition().term(AbstractElectricDryingBlock.FACING, facing)
                                .term(AbstractElectricDryingBlock.POWERED, true).term(AbstractElectricDryingBlock.DONE, false)
                                .term(AbstractElectricDryingBlock.FILL, 1, 2, 3, 4),
                        BlockModelGenerators.plainVariant(fanOn).with(rotation));
            }
            generator.with(BlockModelGenerators.condition().term(AbstractElectricDryingBlock.FACING, facing).term(AbstractElectricDryingBlock.POWERED, false),
                    BlockModelGenerators.plainVariant(ledOff).with(rotation));
            for (boolean done : new boolean[] {false, true}) {
                generator.with(BlockModelGenerators.condition()
                                .term(AbstractElectricDryingBlock.FACING, facing).term(AbstractElectricDryingBlock.POWERED, true).term(AbstractElectricDryingBlock.DONE, done),
                        BlockModelGenerators.plainVariant(done ? ledDone : ledOn).with(rotation));
                for (int fill = 1; fill <= 4; fill++) {
                    generator.with(BlockModelGenerators.condition()
                                    .term(AbstractElectricDryingBlock.FACING, facing).term(AbstractElectricDryingBlock.FILL, fill).term(AbstractElectricDryingBlock.DONE, done),
                            BlockModelGenerators.plainVariant(flowers.get(fill - 1).get(done ? 1 : 0)).with(rotation));
                }
            }
        });
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, body);
    }

    private static Identifier cabinetLedModel(
            BlockModelGenerators blockModels, Block block, ModelTemplate template, String suffix) {
        return template.createWithSuffix(block, suffix,
                TextureMapping.singleSlot(LED, TextureMapping.getBlockTexture(block, suffix)), blockModels.modelOutput);
    }

    // Hanging and standing geometry, each with a dark and a glowing panel; the item shows it switched on.
    // Tiers have their own metal and share the panels.
    private static void createGrowLamp(BlockModelGenerators blockModels, Block block) {
        Identifier standing = growLampModel(blockModels, block, GROW_LAMP_TEMPLATE, "", "");
        Identifier standingLit = growLampModel(blockModels, block, GROW_LAMP_TEMPLATE, "_lit", "_lit");
        Identifier hanging = growLampModel(blockModels, block, GROW_LAMP_HANGING_TEMPLATE, "_hanging", "");
        Identifier hangingLit = growLampModel(blockModels, block, GROW_LAMP_HANGING_TEMPLATE, "_hanging_lit", "_lit");

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(GrowLampBlock.HANGING, ElectricLight.LIT).generate(
                        (Boolean isHanging, Boolean lit) -> BlockModelGenerators.plainVariant(
                                isHanging ? (lit ? hangingLit : hanging) : (lit ? standingLit : standing)))));
        blockModels.registerSimpleItemModel(block, standingLit);
    }

    private static Identifier growLampModel(
            BlockModelGenerators blockModels, Block block, ModelTemplate template, String suffix, String panel) {
        TextureMapping textures = new TextureMapping()
                .put(METAL, TextureMapping.getBlockTexture(block, "_metal"))
                .put(TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(PANEL, new Material(StonerCraft.id("block/grow_lamp_panel" + panel)));
        return template.createWithSuffix(block, suffix, textures, blockModels.modelOutput);
    }

    // The item has its own model with the lit diodes on top, as the inventory view never shows the underside
    private static void createLedGrowPanel(BlockModelGenerators blockModels) {
        Block block = ModBlocks.LED_GROW_PANEL;
        TextureMapping lit = ledPanelTextures(block, "_diodes_lit");
        Identifier offModel = LED_PANEL_TEMPLATE.create(block, ledPanelTextures(block, "_diodes"), blockModels.modelOutput);
        Identifier litModel = LED_PANEL_TEMPLATE.createWithSuffix(block, "_lit", lit, blockModels.modelOutput);

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(ElectricLight.LIT).generate(
                        isLit -> BlockModelGenerators.plainVariant(isLit ? litModel : offModel))));
        blockModels.registerSimpleItemModel(block, LED_PANEL_ITEM_TEMPLATE.createWithSuffix(block, "_item", lit, blockModels.modelOutput));
    }

    private static TextureMapping ledPanelTextures(Block block, String diodes) {
        return new TextureMapping()
                .put(CASING, TextureMapping.getBlockTexture(block, "_casing"))
                .put(DIODES, TextureMapping.getBlockTexture(block, diodes));
    }

    // Each half has an unpowered and a powered model (green LED below, bright lamp above); the item is a flat sprite
    private static void createGrowbox(BlockModelGenerators blockModels) {
        Block block = ModBlocks.GROWBOX;
        Identifier lower = growboxLower(blockModels, block, "_lower", "_front");
        Identifier lowerOn = growboxLower(blockModels, block, "_lower_on", "_front_on");
        Identifier upper = growboxUpper(blockModels, block, "_upper", "");
        Identifier upperOn = growboxUpper(blockModels, block, "_upper_on", "_on");

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(GrowboxBlock.FACING, GrowboxBlock.HALF, GrowboxBlock.LIT).generate(
                        (Direction facing, DoubleBlockHalf half, Boolean lit) -> BlockModelGenerators.plainVariant(
                                half == DoubleBlockHalf.LOWER ? (lit ? lowerOn : lower) : (lit ? upperOn : upper))
                                .with(HORIZONTAL_ROTATION.get(facing)))));
        blockModels.registerSimpleFlatItemModel(block.asItem());
    }

    private static Identifier growboxLower(BlockModelGenerators blockModels, Block block, String suffix, String front) {
        TextureMapping textures = new TextureMapping()
                .put(FRONT, TextureMapping.getBlockTexture(block, front))
                .put(SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(SOIL, TextureMapping.getBlockTexture(block, "_soil"))
                .put(GLASS, TextureMapping.getBlockTexture(block, "_glass"));
        return GROWBOX_LOWER_TEMPLATE.createWithSuffix(block, suffix, textures, blockModels.modelOutput);
    }

    // Powered: the lamp glows and the exhaust fan on top turns (animated texture)
    private static Identifier growboxUpper(BlockModelGenerators blockModels, Block block, String suffix, String power) {
        TextureMapping textures = new TextureMapping()
                .put(GLASS, TextureMapping.getBlockTexture(block, "_glass"))
                .put(HOOD, TextureMapping.getBlockTexture(block, "_hood"))
                .put(TOP, TextureMapping.getBlockTexture(block, "_top" + power))
                .put(LAMP, TextureMapping.getBlockTexture(block, "_lamp" + power));
        return GROWBOX_UPPER_TEMPLATE.createWithSuffix(block, suffix, textures, blockModels.modelOutput);
    }

    private static MultiVariant createCross(BlockModelGenerators blockModels, ModelTemplate template, Block block, String suffix) {
        TextureMapping texture = TextureMapping.cross(TextureMapping.getBlockTexture(block, suffix));
        return BlockModelGenerators.plainVariant(template.createWithSuffix(block, suffix, texture, blockModels.modelOutput));
    }
}
