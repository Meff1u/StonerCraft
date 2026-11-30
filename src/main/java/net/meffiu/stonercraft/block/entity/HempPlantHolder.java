package net.meffiu.stonercraft.block.entity;

import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A block entity with a hemp plant in it. Fertilizers, pollen and the harvest loot function work
 * through this, so other places a plant can grow in work with them too.
 */
public interface HempPlantHolder {
    HempPlantData plantData();

    /** The mother strain, the one the plant looks like. */
    HempStrain mother();

    HempGrowthStage stage();

    /** The quality the flowers would have if the plant were harvested with its care so far. */
    HempQuality expectedQuality();

    /** Flowers the holder adds to a ripe harvest on top of the plant's own. */
    default int bonusFlowers() {
        return 0;
    }

    /** Points the plant needs to leave its current stage. */
    default int requiredPoints() {
        HempPlantData plant = plantData();
        return stage().requiredPoints(HempStrain.floweringSpeed(mother(), plant.getFather()), plant.fedFertilizers());
    }

    /** The plant at the clicked position (either half of a plant), or null. */
    static @Nullable HempPlantHolder find(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof HempPlantBlock) {
            return ModBlockEntities.HEMP_PLANT.getBlockEntity(level, HempPlantBlock.lowerPos(pos, state));
        }
        return null;
    }
}
