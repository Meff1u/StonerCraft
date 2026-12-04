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
import net.meffiu.stonercraft.loot.ConfigOptionCondition;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Farmers can sell fertilizers: the offers join the vanilla level pools through tags (see
 * ModTradeTagProvider), so a farmer may or may not roll them.
 * <p>
 * The wandering trader always brings seeds of one strain from far away: one extra offer,
 * picked among the strains that do not grow wild where the trader stands.
 */
public class ModVillagerTrades {
    public static final ResourceKey<VillagerTrade> FARMER_GROW_FERTILIZER =
            tradeKey("farmer/emerald_grow_fertilizer");
    public static final ResourceKey<VillagerTrade> FARMER_BLOOM_FERTILIZER =
            tradeKey("farmer/emerald_bloom_fertilizer");

    public static final ResourceKey<TradeSet> HEMP_SEEDS_SET =
            ResourceKey.create(Registries.TRADE_SET, StonerCraft.id("wandering_trader/hemp_seeds"));
    private static final Map<HempStrain, ResourceKey<VillagerTrade>> HEMP_SEEDS_TRADES = Stream.of(HempStrain.values())
            .collect(Collectors.toMap(Function.identity(),
                    strain -> tradeKey("wandering_trader/emerald_hemp_seeds_" + strain.getSerializedName())));

    private static final int EMERALD_PRICE = 5;
    private static final int MAX_USES = 3;
    private static final int TRADER_XP = 1;
    private static final float REPUTATION_DISCOUNT = 0.05f;

    // A convenience, not a bargain: crafting stays the cheap way. XP matches vanilla offers of the level
    private static final int FERTILIZER_COUNT = 3;
    private static final int FERTILIZER_MAX_USES = 12;
    private static final int GROW_FERTILIZER_PRICE = 2;
    private static final int GROW_FERTILIZER_XP = 5;
    private static final int BLOOM_FERTILIZER_PRICE = 3;
    private static final int BLOOM_FERTILIZER_XP = 10;

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> context) {
        registerFertilizer(context, FARMER_GROW_FERTILIZER, ModItems.GROW_FERTILIZER,
                GROW_FERTILIZER_PRICE, GROW_FERTILIZER_XP);
        registerFertilizer(context, FARMER_BLOOM_FERTILIZER, ModItems.BLOOM_FERTILIZER,
                BLOOM_FERTILIZER_PRICE, BLOOM_FERTILIZER_XP);

        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        for (HempStrain strain : HempStrain.values()) {
            List<Holder<Biome>> homeBiomes = new ArrayList<>();
            ModWorldGen.homeBiomes(strain).forEach(key -> homeBiomes.add(biomes.getOrThrow(key)));

            ItemStackTemplate seeds = new ItemStackTemplate(
                    ModItems.HEMP_SEEDS,
                    DataComponentPatch.builder().set(ModDataComponents.HEMP_STRAIN, strain).build());
            context.register(HEMP_SEEDS_TRADES.get(strain), VillagerTrade
                    .builder(new TradeCost(Items.EMERALD, EMERALD_PRICE), seeds, MAX_USES, TRADER_XP, REPUTATION_DISCOUNT)
                    .merchantPredicate(Holder.direct(AllOfCondition.allOf(
                            ConfigOptionCondition.enabled(ConfigOptionCondition.Option.WANDERING_TRADER_SEEDS),
                            InvertedLootItemCondition.invert(LocationCheck.checkLocation(
                                    LocationPredicate.Builder.location().setBiomes(HolderSet.direct(homeBiomes))))).build()))
                    .build());
        }
    }

    private static void registerFertilizer(BootstrapContext<VillagerTrade> context, ResourceKey<VillagerTrade> key,
            Item fertilizer, int price, int xp) {
        context.register(key, VillagerTrade
                .builder(new TradeCost(Items.EMERALD, price), new ItemStackTemplate(fertilizer, FERTILIZER_COUNT),
                        FERTILIZER_MAX_USES, xp, REPUTATION_DISCOUNT)
                .merchantPredicate(Holder.direct(
                        ConfigOptionCondition.enabled(ConfigOptionCondition.Option.FARMER_TRADES).build()))
                .build());
    }

    private static ResourceKey<VillagerTrade> tradeKey(String path) {
        return ResourceKey.create(Registries.VILLAGER_TRADE, StonerCraft.id(path));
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
