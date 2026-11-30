package net.meffiu.stonercraft.datagen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.block.WildHempBlock;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class ModModelProvider extends FabricModelProvider {
    private static final ModelTemplate DRYING_RACK_TEMPLATE = new ModelTemplate(
            Optional.of(StonerCraft.id("block/template_drying_rack")), Optional.empty(), TextureSlot.TEXTURE);

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModels) {
        createWildHemp(blockModels);
        createHempPlant(blockModels);
        createDryingRack(blockModels);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
        // Untinted by default; the drying rack renderer sets the colour to show drying progress
        strainSelect(itemModels.itemModelOutput, ModItems.HEMP_FLOWER, strain -> ItemModelUtils.tintedModel(
                flatStrainModel(itemModels, ModItems.HEMP_FLOWER, strain), new CustomModelDataSource(0, 0xFFFFFF)));
        strainSelect(itemModels.itemModelOutput, ModItems.DRIED_HEMP_FLOWER,
                strain -> ItemModelUtils.plainModel(flatStrainModel(itemModels, ModItems.DRIED_HEMP_FLOWER, strain)));
        strainSelect(itemModels.itemModelOutput, ModItems.HEMP_SEEDS,
                strain -> ItemModelUtils.plainModel(flatStrainModel(itemModels, ModItems.HEMP_SEEDS, strain)));
        itemModels.generateFlatItem(ModItems.ROLLING_PAPER, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.JOINT, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LIT_JOINT, ModelTemplates.FLAT_ITEM);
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
                        strain -> createCross(blockModels, block, "_" + strain.getSerializedName()))));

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
        Block block = ModBlocks.HEMP_PLANT;
        Map<HempStrain, Map<HempGrowthStage, MultiVariant>> lower = new EnumMap<>(HempStrain.class);
        Map<HempStrain, Map<HempGrowthStage, MultiVariant>> upper = new EnumMap<>(HempStrain.class);
        for (HempStrain strain : HempStrain.values()) {
            Map<HempGrowthStage, MultiVariant> strainLower = new EnumMap<>(HempGrowthStage.class);
            Map<HempGrowthStage, MultiVariant> strainUpper = new EnumMap<>(HempGrowthStage.class);
            for (HempGrowthStage stage : HempGrowthStage.values()) {
                String suffix = "_" + strain.getSerializedName() + "_" + stage.getSerializedName();
                MultiVariant lowerModel = createCross(blockModels, block, suffix);
                strainLower.put(stage, lowerModel);
                strainUpper.put(stage, stage.isDouble() ? createCross(blockModels, block, suffix + "_top") : lowerModel);
            }
            lower.put(strain, strainLower);
            upper.put(strain, strainUpper);
        }

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(HempPlantBlock.STRAIN, HempPlantBlock.AGE, HempPlantBlock.HALF).generate(
                        (HempStrain strain, Integer age, DoubleBlockHalf half) ->
                                (half == DoubleBlockHalf.LOWER ? lower : upper).get(strain).get(HempGrowthStage.byAge(age)))
        ));
    }

    // The frame geometry lives in the hand-written template; datagen only fills in the texture
    private static void createDryingRack(BlockModelGenerators blockModels) {
        Block block = ModBlocks.DRYING_RACK;
        Identifier model = DRYING_RACK_TEMPLATE.create(block, TextureMapping.defaultTexture(block), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModels.registerSimpleItemModel(block, model);
    }

    private static MultiVariant createCross(BlockModelGenerators blockModels, Block block, String suffix) {
        TextureMapping texture = TextureMapping.cross(TextureMapping.getBlockTexture(block, suffix));
        return BlockModelGenerators.plainVariant(BlockModelGenerators.PlantType.NOT_TINTED.getCross()
                .createWithSuffix(block, suffix, texture, blockModels.modelOutput));
    }
}
