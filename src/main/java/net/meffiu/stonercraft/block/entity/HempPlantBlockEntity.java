package net.meffiu.stonercraft.block.entity;

import net.meffiu.stonercraft.block.GrowPotBlock;
import net.meffiu.stonercraft.block.HempGrowthStage;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The lower half of a hemp plant in the world: its {@link HempPlantData}, plus how it drinks from a grow pot.
 * The mother strain and the stage are the block state.
 */
public class HempPlantBlockEntity extends BlockEntity implements HempPlantHolder {
    private final HempPlantData plant = new HempPlantData(this::setChanged);
    private int potTicks;
    private boolean potted;

    public HempPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEMP_PLANT, pos, state);
    }

    /** Records one random tick and returns the progress of the current stage. */
    public int recordTick(int growthPoints, boolean goodLight, boolean hydrated, boolean inPot) {
        potted = inPot;
        return plant.recordTick(growthPoints, goodLight, hydrated);
    }

    /** Counts a growing tick in a grow pot; true when the plant used up a water level. */
    public boolean drinkFromPot(int ticksPerLevel) {
        boolean emptied = ++potTicks >= ticksPerLevel;
        if (emptied) {
            potTicks = 0;
        }
        setChanged();
        return emptied;
    }

    @Override
    public HempPlantData plantData() {
        return plant;
    }

    @Override
    public HempStrain mother() {
        return getBlockState().getValue(HempPlantBlock.STRAIN);
    }

    @Override
    public HempGrowthStage stage() {
        return HempPlantBlock.stageOf(getBlockState());
    }

    @Override
    public HempQuality expectedQuality() {
        return plant.quality(isPotted());
    }

    // The remembered flag covers a harvest caused by breaking the pot: by then the soil is already gone.
    // The live check covers ripe plants saved before the flag existed, as they no longer tick.
    private boolean isPotted() {
        return potted || level != null && level.getBlockState(worldPosition.below()).getBlock() instanceof GrowPotBlock;
    }

    // Planting seeds hands their components to the block entity
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        // The mother is the block state; reading it here only keeps it out of the leftover components
        HempStrain mother = components.getOrDefault(ModDataComponents.HEMP_STRAIN, HempStrain.DEFAULT);
        plant.setFather(HempStrain.fatherOf(mother, components.get(ModDataComponents.HEMP_FATHER)));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (plant.getFather() != null) {
            components.set(ModDataComponents.HEMP_FATHER, plant.getFather());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        plant.save(output);
        output.putInt("pot_ticks", potTicks);
        output.putBoolean("potted", potted);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        plant.load(input);
        potTicks = input.getIntOr("pot_ticks", 0);
        potted = input.getBooleanOr("potted", false);
    }
}
