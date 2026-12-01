package net.meffiu.stonercraft.block.entity;

import java.util.stream.Stream;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.GrowboxBlock;
import net.meffiu.stonercraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public class ModBlockEntities {
    public static final BlockEntityType<HempPlantBlockEntity> HEMP_PLANT =
            register("hemp_plant", HempPlantBlockEntity::new, ModBlocks.HEMP_PLANT);
    public static final BlockEntityType<DryingRackBlockEntity> DRYING_RACK =
            register("drying_rack", DryingRackBlockEntity::new, ModBlocks.DRYING_RACK);
    public static final BlockEntityType<BongBlockEntity> BONG =
            register("bong", BongBlockEntity::new, ModBlocks.BONGS.toArray(Block[]::new));
    public static final BlockEntityType<CuringJarBlockEntity> CURING_JAR =
            register("curing_jar", CuringJarBlockEntity::new, ModBlocks.CURING_JAR);

    public static final BlockEntityType<CookingPotBlockEntity> COOKING_POT =
            register("cooking_pot", CookingPotBlockEntity::new, ModBlocks.COOKING_POT);

    public static final BlockEntityType<GrowPotBlockEntity> GROW_POT =
            register("grow_pot", GrowPotBlockEntity::new, ModBlocks.GROW_POT);
    public static final BlockEntityType<GrowLampBlockEntity> GROW_LAMP =
            register("grow_lamp", GrowLampBlockEntity::new,
                    Stream.concat(ModBlocks.GROW_LAMPS.stream(), Stream.of(ModBlocks.LED_GROW_PANEL)).toArray(Block[]::new));
    public static final BlockEntityType<ChargerBlockEntity> CHARGER =
            register("charger", ChargerBlockEntity::new, ModBlocks.CHARGER);
    public static final BlockEntityType<ElectricDryerBlockEntity> ELECTRIC_DRYER =
            register("electric_dryer", ElectricDryerBlockEntity::new, ModBlocks.ELECTRIC_DRYER);
    public static final BlockEntityType<ClimateCabinetBlockEntity> CLIMATE_CABINET =
            register("climate_cabinet", ClimateCabinetBlockEntity::new, ModBlocks.CLIMATE_CABINET);
    public static final BlockEntityType<GrowboxBlockEntity> GROWBOX =
            register("growbox", GrowboxBlockEntity::new, ModBlocks.GROWBOX);

    private static <T extends BlockEntity> BlockEntityType<T> register(
            String name, FabricBlockEntityTypeBuilder.Factory<? extends T> factory, Block... blocks) {
        return Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                StonerCraft.id(name),
                FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build()
        );
    }

    public static void initialize() {
        FluidStorage.SIDED.registerForBlockEntity((pot, side) -> pot.waterInput(), GROW_POT);
        EnergyStorage.SIDED.registerForBlockEntity((lamp, side) -> lamp.energyStorage(), GROW_LAMP);
        EnergyStorage.SIDED.registerForBlockEntity((charger, side) -> charger.energyStorage(), CHARGER);
        EnergyStorage.SIDED.registerForBlockEntity((dryer, side) -> dryer.energyStorage(), ELECTRIC_DRYER);
        EnergyStorage.SIDED.registerForBlockEntity((cabinet, side) -> cabinet.energyStorage(), CLIMATE_CABINET);
        // By block, not block entity: the upper half has none, but pipes on top must reach the box below
        ItemStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> {
            GrowboxBlockEntity growbox = growboxAt(level, pos, state);
            return growbox == null ? null : ContainerStorage.of(growbox, side);
        }, ModBlocks.GROWBOX);
        FluidStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> {
            GrowboxBlockEntity growbox = growboxAt(level, pos, state);
            return growbox == null ? null : growbox.waterInput();
        }, ModBlocks.GROWBOX);
        EnergyStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> {
            GrowboxBlockEntity growbox = growboxAt(level, pos, state);
            return growbox == null ? null : growbox.energyStorage();
        }, ModBlocks.GROWBOX);
    }

    private static @Nullable GrowboxBlockEntity growboxAt(Level level, BlockPos pos, BlockState state) {
        return GROWBOX.getBlockEntity(level, GrowboxBlock.lowerPos(pos, state));
    }
}
