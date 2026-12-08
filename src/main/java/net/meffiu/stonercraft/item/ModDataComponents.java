package net.meffiu.stonercraft.item;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.block.BongBlock;
import net.meffiu.stonercraft.power.PowerUse;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;

public class ModDataComponents {
    public static final DataComponentType<HempStrain> HEMP_STRAIN = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("hemp_strain"),
            DataComponentType.<HempStrain>builder()
                    .persistent(HempStrain.CODEC)
                    .networkSynchronized(HempStrain.STREAM_CODEC)
                    .build()
    );
    public static final DataComponentType<HempQuality> HEMP_QUALITY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("hemp_quality"),
            DataComponentType.<HempQuality>builder()
                    .persistent(HempQuality.CODEC)
                    .networkSynchronized(HempQuality.STREAM_CODEC)
                    .build()
    );
    // No default: only hybrids have a father, pure items stay without it (and keep stacking)
    public static final DataComponentType<HempStrain> HEMP_FATHER = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("hemp_father"),
            DataComponentType.<HempStrain>builder()
                    .persistent(HempStrain.CODEC)
                    .networkSynchronized(HempStrain.STREAM_CODEC)
                    .build()
    );
    // No default: only flowers out of a curing jar have it
    public static final DataComponentType<HempCured> HEMP_CURED = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("hemp_cured"),
            DataComponentType.<HempCured>builder()
                    .persistent(HempCured.CODEC)
                    .networkSynchronized(HempCured.STREAM_CODEC)
                    .build()
    );

    // Marks the items whose strain tooltip lists the traits (the seeds); a default, so it is never saved
    public static final DataComponentType<Unit> SHOWS_STRAIN_TRAITS = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("shows_strain_traits"),
            DataComponentType.<Unit>builder()
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC)
                    .build()
    );

    // Puffs already taken from a joint, kept when it goes out so it can be relit
    public static final DataComponentType<Integer> JOINT_PUFFS = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("joint_puffs"),
            DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build()
    );
    // Game time of lighting or the last puff; a lit joint goes out when it is too old
    public static final DataComponentType<Long> LAST_PUFF = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("last_puff"),
            DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build()
    );

    // Charges left in a watering can; pouring should not replay the equip animation
    public static final DataComponentType<Integer> WATERING_CAN_WATER = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("watering_can_water"),
            DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .ignoreSwapAnimation()
                    .build()
    );

    // No default: an empty chamber has no component. A puff should not replay the equip animation
    public static final DataComponentType<VaporizerChamber> VAPORIZER_CHAMBER = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("vaporizer_chamber"),
            DataComponentType.<VaporizerChamber>builder()
                    .persistent(VaporizerChamber.CODEC)
                    .networkSynchronized(VaporizerChamber.STREAM_CODEC)
                    .ignoreSwapAnimation()
                    .build()
    );

    // Puffs since the last brushing; a clean vaporizer has no component
    public static final DataComponentType<Integer> VAPORIZER_RESIDUE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("vaporizer_residue"),
            DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .ignoreSwapAnimation()
                    .build()
    );

    // Petrol left in a lighter; a full one has no component, so refilling only removes it
    public static final DataComponentType<Integer> LIGHTER_FUEL = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("lighter_fuel"),
            DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .ignoreSwapAnimation()
                    .build()
    );

    // A bong carried as an item keeps what the placed one has; none of them replays the equip animation.
    // Separate components so the item model can pick the water and the bowl by themselves.
    // No component = empty bong
    public static final DataComponentType<BongBlock.Water> BONG_WATER = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("bong_water"),
            DataComponentType.<BongBlock.Water>builder()
                    .persistent(BongBlock.Water.CODEC)
                    .networkSynchronized(BongBlock.Water.STREAM_CODEC)
                    .ignoreSwapAnimation()
                    .build()
    );
    // No component = empty bowl
    public static final DataComponentType<BongLoad> BONG_LOAD = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("bong_load"),
            DataComponentType.<BongLoad>builder()
                    .persistent(BongLoad.CODEC)
                    .networkSynchronized(BongLoad.STREAM_CODEC)
                    .ignoreSwapAnimation()
                    .build()
    );
    // Hits since the water was changed; it turns dirty at BongBlockEntity.HITS_UNTIL_DIRTY
    public static final DataComponentType<Integer> BONG_RESIDUE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("bong_residue"),
            DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .ignoreSwapAnimation()
                    .build()
    );
    // Game time until which the bowl is still burning; a hit after that lights it again with the igniter
    public static final DataComponentType<Long> BONG_LIT_UNTIL = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("bong_lit_until"),
            DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .ignoreSwapAnimation()
                    .build()
    );
    public static final DataComponentType<BongLastHit> BONG_LAST_HIT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("bong_last_hit"),
            DataComponentType.<BongLastHit>builder()
                    .persistent(BongLastHit.CODEC)
                    .networkSynchronized(BongLastHit.STREAM_CODEC)
                    .ignoreSwapAnimation()
                    .build()
    );

    // Electric devices: the E per tick in the tooltip, with the server's energy multiplier
    public static final DataComponentType<PowerUse> POWER_USE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            StonerCraft.id("power_use"),
            DataComponentType.<PowerUse>builder()
                    .persistent(PowerUse.CODEC)
                    .networkSynchronized(PowerUse.STREAM_CODEC)
                    .build()
    );

    public static void initialize() {
        // Strain above quality in the tooltip; the strain line also shows the father, so it has no line of its own
        ItemComponentTooltipProviderRegistry.addLast(HEMP_STRAIN);
        ItemComponentTooltipProviderRegistry.addLast(HEMP_QUALITY);
        ItemComponentTooltipProviderRegistry.addLast(HEMP_CURED);
        ItemComponentTooltipProviderRegistry.addAfter(DataComponents.LORE, POWER_USE);
    }
}
