package net.meffiu.stonercraft.block.entity;

import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A block entity with a hemp plant in it: a plant in the world or a growbox. Fertilizers, pollen
 * and the harvest loot function work through this, so they treat both the same way.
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
        return stage().requiredPoints(StrainTraits.of(mother(), plant.getFather()), plant.fedFertilizers());
    }

    /** The plant at the clicked position (either half of a plant or a growbox), or null. */
    static @Nullable HempPlantHolder find(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof HempPlantBlock) {
            return ModBlockEntities.HEMP_PLANT.getBlockEntity(level, HempPlantBlock.lowerPos(pos, state));
        }
        if (state.getBlock() instanceof GrowboxBlock) {
            GrowboxBlockEntity growbox = ModBlockEntities.GROWBOX.getBlockEntity(level, GrowboxBlock.lowerPos(pos, state));
            return growbox != null && growbox.hasPlant() ? growbox : null;
        }
        return null;
    }
}
