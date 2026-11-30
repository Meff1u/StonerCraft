package net.meffiu.stonercraft.datagen;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.resources.Identifier;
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
        blockModels.createCrossBlockWithDefaultItem(ModBlocks.WILD_HEMP, BlockModelGenerators.PlantType.NOT_TINTED);
        createHempPlant(blockModels);
        createDryingRack(blockModels);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
        // Untinted by default; the drying rack renderer sets the colour to show drying progress
        itemModels.itemModelOutput.accept(ModItems.HEMP_FLOWER, ItemModelUtils.tintedModel(
                itemModels.createFlatItemModel(ModItems.HEMP_FLOWER, ModelTemplates.FLAT_ITEM),
                new CustomModelDataSource(0, 0xFFFFFF)));
        itemModels.generateFlatItem(ModItems.DRIED_HEMP_FLOWER, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.JOINT, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEMP_SEEDS, ModelTemplates.FLAT_ITEM);
    }

    // Cross models: block/hemp_plant_<stage> for the lower half, block/hemp_plant_<stage>_top for the
    // upper half of two-block stages. An upper half never exists in one-block stages, but the
    // dispatch must cover every state, so it reuses the lower model there.
    private static void createHempPlant(BlockModelGenerators blockModels) {
        Block block = ModBlocks.HEMP_PLANT;
        Map<HempGrowthStage, MultiVariant> lower = new EnumMap<>(HempGrowthStage.class);
        Map<HempGrowthStage, MultiVariant> upper = new EnumMap<>(HempGrowthStage.class);
        for (HempGrowthStage stage : HempGrowthStage.values()) {
            String suffix = "_" + stage.getSerializedName();
            MultiVariant lowerModel = createCross(blockModels, block, suffix);
            lower.put(stage, lowerModel);
            upper.put(stage, stage.isDouble() ? createCross(blockModels, block, suffix + "_top") : lowerModel);
        }

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(HempPlantBlock.AGE, HempPlantBlock.HALF).generate(
                        (Integer age, DoubleBlockHalf half) ->
                                (half == DoubleBlockHalf.LOWER ? lower : upper).get(HempGrowthStage.byAge(age)))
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
