package net.meffiu.stonercraft.item;

import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.meffiu.stonercraft.StonerCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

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

    public static void initialize() {
        // Strain above quality in the tooltip
        ItemComponentTooltipProviderRegistry.addLast(HEMP_STRAIN);
        ItemComponentTooltipProviderRegistry.addLast(HEMP_QUALITY);
    }
}
