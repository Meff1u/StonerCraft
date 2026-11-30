package net.meffiu.stonercraft.trade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.worldgen.ModWorldGen;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * The wandering trader always brings seeds of one strain from far away: one extra offer,
 * picked among the strains that do not grow wild where the trader stands.
 */
public class ModVillagerTrades {
    public static final ResourceKey<TradeSet> HEMP_SEEDS_SET =
            ResourceKey.create(Registries.TRADE_SET, StonerCraft.id("wandering_trader/hemp_seeds"));
    private static final Map<HempStrain, ResourceKey<VillagerTrade>> HEMP_SEEDS_TRADES = Stream.of(HempStrain.values())
            .collect(Collectors.toMap(Function.identity(), strain -> ResourceKey.create(
                    Registries.VILLAGER_TRADE,
                    StonerCraft.id("wandering_trader/emerald_hemp_seeds_" + strain.getSerializedName()))));

    private static final int EMERALD_PRICE = 5;
    private static final int MAX_USES = 3;
    private static final int TRADER_XP = 1;
    private static final float REPUTATION_DISCOUNT = 0.05f;

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        for (HempStrain strain : HempStrain.values()) {
            List<Holder<Biome>> homeBiomes = new ArrayList<>();
            ModWorldGen.homeBiomes(strain).forEach(key -> homeBiomes.add(biomes.getOrThrow(key)));

            ItemStackTemplate seeds = new ItemStackTemplate(
                    ModItems.HEMP_SEEDS,
                    DataComponentPatch.builder().set(ModDataComponents.HEMP_STRAIN, strain).build());
            context.register(HEMP_SEEDS_TRADES.get(strain), VillagerTrade
                    .builder(new TradeCost(Items.EMERALD, EMERALD_PRICE), seeds, MAX_USES, TRADER_XP, REPUTATION_DISCOUNT)
                    .merchantPredicate(Holder.direct(InvertedLootItemCondition.invert(LocationCheck.checkLocation(
                            LocationPredicate.Builder.location().setBiomes(HolderSet.direct(homeBiomes)))).build()))
                    .build());
        }
    }

    public static void bootstrapTradeSets(BootstrapContext<TradeSet> context) {
        HolderGetter<VillagerTrade> trades = context.lookup(Registries.VILLAGER_TRADE);
        List<Holder<VillagerTrade>> offers = new ArrayList<>();
        for (HempStrain strain : HempStrain.values()) {
            offers.add(trades.getOrThrow(HEMP_SEEDS_TRADES.get(strain)));
        }

        context.register(HEMP_SEEDS_SET, new TradeSet(
                HolderSet.direct(offers),
                ContextIntProviders.exactly(1),
                false,
                Optional.of(HEMP_SEEDS_SET.identifier().withPrefix("trade_set/"))));
    }
}
