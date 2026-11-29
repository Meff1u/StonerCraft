package net.meffiu.stonercraft.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.world.level.block.Block;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModels) {
        blockModels.createCrossBlockWithDefaultItem(ModBlocks.WILD_HEMP, BlockModelGenerators.PlantType.NOT_TINTED);
        createHempPlant(blockModels);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(ModItems.HEMP_FLOWER, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.JOINT, ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEMP_SEEDS, ModelTemplates.FLAT_ITEM);
    }

    // One cross model per growth stage: block/hemp_plant_<stage>
    private static void createHempPlant(BlockModelGenerators blockModels) {
        Block block = ModBlocks.HEMP_PLANT;
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(HempPlantBlock.STAGE).generate((HempGrowthStage stage) -> {
                    String suffix = "_" + stage.getSerializedName();
                    TextureMapping texture = TextureMapping.cross(TextureMapping.getBlockTexture(block, suffix));
                    return BlockModelGenerators.plainVariant(BlockModelGenerators.PlantType.NOT_TINTED.getCross()
                            .createWithSuffix(block, suffix, texture, blockModels.modelOutput));
                })
        ));
    }
}
