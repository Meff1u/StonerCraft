package net.meffiu.stonercraft.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.advancement.DeedTrigger;
import net.meffiu.stonercraft.block.ModBlocks;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.item.HempQuality;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.EffectsChangedTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.dimension.DimensionDefaults;
import net.minecraft.world.level.storage.loot.IntRangePredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.TimeCheck;

/** The StonerCraft advancements tab: farming, kitchen, genetics and smoking branches, plus a few hidden jokes. */
public class ModAdvancementProvider extends FabricAdvancementProvider {
    private static final int DAY_TICKS = 24000;
    // Day time around sunrise, while the sky still glows
    private static final int SUNRISE_START = 23000;
    private static final int SUNRISE_END = 1000;
    private static final int CLOUD_THICKNESS = 4;

    public ModAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {
        HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);

        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(ModItems.HEMP_SEEDS, title("root"), description("root"),
                        StonerCraft.id("gui/advancements/backgrounds/stonercraft"),
                        AdvancementType.TASK, false, false, false)
                .addCriterion("seeds", has(ModItems.HEMP_SEEDS))
                .build(StonerCraft.id("root"));
        consumer.accept(root);

        farming(consumer, items, registries, root);
        genetics(consumer, items, root);
        smoking(consumer, registries, root);
    }

    private static void farming(Consumer<AdvancementHolder> consumer, HolderGetter<Item> items,
            HolderLookup.Provider registries, AdvancementHolder root) {
        AdvancementHolder harvest = save(consumer, "first_harvest",
                task(root, "first_harvest", ModItems.HEMP_FLOWER).addCriterion("flower", has(ModItems.HEMP_FLOWER)));
        AdvancementHolder patience = save(consumer, "patience",
                task(harvest, "patience", ModBlocks.DRYING_RACK).addCriterion("dried", has(ModItems.DRIED_HEMP_FLOWER)));
        kitchen(consumer, items, patience);
        DataComponentMatchers cured = DataComponentMatchers.Builder.components().any(ModDataComponents.HEMP_CURED).build();
        AdvancementHolder aged = save(consumer, "aged", task(patience, "aged", ModBlocks.CURING_JAR)
                .addCriterion("cured", has(items, ModItems.DRIED_HEMP_FLOWER, cured)));
        // One criterion per strain, so the four jars never have to be carried at once
        Advancement.Builder cellar = challenge(aged, "connoisseur", Items.BARREL);
        for (HempStrain strain : HempStrain.values()) {
            DataComponentMatchers finest = DataComponentMatchers.Builder.components()
                    .exact(DataComponentExactPredicate.builder()
                            .expect(ModDataComponents.HEMP_STRAIN, strain)
                            .expect(ModDataComponents.HEMP_QUALITY, HempQuality.HIGH)
                            .build())
                    .any(ModDataComponents.HEMP_CURED)
                    .build();
            cellar.addCriterion(strain.getSerializedName(), has(items, ModItems.DRIED_HEMP_FLOWER, finest));
        }
        save(consumer, "connoisseur", cellar);

        DataComponentMatchers premium = exact(DataComponentExactPredicate.expect(ModDataComponents.HEMP_QUALITY, HempQuality.HIGH));
        AdvancementHolder topShelf = save(consumer, "top_shelf", task(harvest, "top_shelf", ModItems.DRIED_HEMP_FLOWER)
                .requirements(AdvancementRequirements.Strategy.OR)
                .addCriterion("fresh", has(items, ModItems.HEMP_FLOWER, premium))
                .addCriterion("dried", has(items, ModItems.DRIED_HEMP_FLOWER, premium)));
        save(consumer, "hands_off", task(topShelf, "hands_off", ModBlocks.GROWBOX)
                .addCriterion("growbox", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(
                        registries.lookupOrThrow(Registries.BLOCK), ModBlocks.GROWBOX)));
    }

    private static void kitchen(Consumer<AdvancementHolder> consumer, HolderGetter<Item> items, AdvancementHolder patience) {
        AdvancementHolder butter = save(consumer, "butter_up",
                task(patience, "butter_up", ModItems.HEMP_BUTTER).addCriterion("butter", has(ModItems.HEMP_BUTTER)));
        AdvancementHolder bakeSale = save(consumer, "bake_sale", task(butter, "bake_sale", ModItems.HEMP_BROWNIE)
                .addCriterion("ate", ConsumeItemTrigger.TriggerInstance.usedItem(items, ModItems.HEMP_BROWNIE)));
        save(consumer, "still_nothing", hidden(butter, "still_nothing", ModItems.HEMP_COOKIE)
                .addCriterion("ate", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.IMPATIENT_BITE)));
        DataComponentMatchers finest = DataComponentMatchers.Builder.components()
                .exact(DataComponentExactPredicate.expect(ModDataComponents.HEMP_QUALITY, HempQuality.HIGH))
                .any(ModDataComponents.HEMP_CURED)
                .build();
        save(consumer, "chefs_special", challenge(bakeSale, "chefs_special", Items.CAKE)
                .addCriterion("brownie", has(items, ModItems.HEMP_BROWNIE, finest)));
    }

    private static void genetics(Consumer<AdvancementHolder> consumer, HolderGetter<Item> items, AdvancementHolder root) {
        Advancement.Builder worldTour = task(root, "world_tour", ModBlocks.WILD_HEMP);
        for (HempStrain strain : HempStrain.values()) {
            worldTour.addCriterion(strain.getSerializedName(), has(items, ModItems.HEMP_SEEDS,
                    exact(DataComponentExactPredicate.expect(ModDataComponents.HEMP_STRAIN, strain))));
        }
        AdvancementHolder tour = save(consumer, "world_tour", worldTour);

        DataComponentMatchers anyFather = DataComponentMatchers.Builder.components().any(ModDataComponents.HEMP_FATHER).build();
        AdvancementHolder matchmaker = save(consumer, "matchmaker", task(tour, "matchmaker", ModItems.HEMP_POLLEN)
                .addCriterion("hybrid", has(items, ModItems.HEMP_SEEDS, anyFather)));

        // Six hybrids, and either parent may be the mother
        Advancement.Builder breeder = challenge(matchmaker, "master_breeder", Items.BRUSH);
        List<List<String>> pairs = new ArrayList<>();
        HempStrain[] strains = HempStrain.values();
        for (int a = 0; a < strains.length; a++) {
            for (int b = a + 1; b < strains.length; b++) {
                List<String> either = new ArrayList<>();
                either.add(cross(breeder, items, strains[a], strains[b]));
                either.add(cross(breeder, items, strains[b], strains[a]));
                pairs.add(either);
            }
        }
        save(consumer, "master_breeder", breeder.requirements(new AdvancementRequirements(pairs)));
    }

    private static String cross(Advancement.Builder builder, HolderGetter<Item> items, HempStrain mother, HempStrain father) {
        String name = mother.getSerializedName() + "_x_" + father.getSerializedName();
        builder.addCriterion(name, has(items, ModItems.HEMP_SEEDS, exact(DataComponentExactPredicate.builder()
                .expect(ModDataComponents.HEMP_STRAIN, mother)
                .expect(ModDataComponents.HEMP_FATHER, father)
                .build())));
        return name;
    }

    private static void smoking(Consumer<AdvancementHolder> consumer, HolderLookup.Provider registries,
            AdvancementHolder root) {
        AdvancementHolder handRolled = save(consumer, "hand_rolled",
                task(root, "hand_rolled", ModItems.JOINT).addCriterion("joint", has(ModItems.JOINT)));
        AdvancementHolder bubbles = save(consumer, "bubbles", task(handRolled, "bubbles", ModBlocks.BONG)
                .addCriterion("hit", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.BONG_HIT)));
        save(consumer, "vape_nation", task(bubbles, "vape_nation", ModItems.VAPORIZER)
                .addCriterion("puff", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.VAPE_PUFF)));
        save(consumer, "classy", task(handRolled, "classy", ModItems.LIGHTER)
                .addCriterion("lit", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.LIT_WITH_LIGHTER)));
        save(consumer, "couch_potato", task(handRolled, "couch_potato", Items.BED.pick(DyeColor.PURPLE))
                .addCriterion("slept", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.SLEPT_THROUGH_DAY)));
        save(consumer, "interdimensional", challenge(handRolled, "interdimensional", Items.ENDER_EYE)
                .addCriterion("overworld", puffWhere(in(Level.OVERWORLD)))
                .addCriterion("nether", puffWhere(in(Level.NETHER)))
                .addCriterion("end", puffWhere(in(Level.END))));

        // Hidden ones show up in the tab only once reached
        MobEffectsPredicate.MobEffectInstancePredicate secondLevel = new MobEffectsPredicate.MobEffectInstancePredicate(
                MinMaxBounds.Ints.atLeast(1), MinMaxBounds.Ints.ANY, Optional.empty(), Optional.empty());
        save(consumer, "lungs_on_leave", hidden(handRolled, "lungs_on_leave", Items.MILK_BUCKET)
                .addCriterion("cough", EffectsChangedTrigger.TriggerInstance.hasEffects(
                        MobEffectsPredicate.Builder.effects().and(ModEffects.COUGH, secondLevel))));
        save(consumer, "seconds", hidden(handRolled, "seconds", Items.COOKIE)
                .addCriterion("ate", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.SECOND_HELPING)));

        save(consumer, "pass_it_on", hidden(bubbles, "pass_it_on", Items.CAKE)
                .addCriterion("shared", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.SHARED_BONG)));
        double aboveClouds = Math.ceil(DimensionDefaults.OVERWORLD_CLOUD_HEIGHT + CLOUD_THICKNESS);
        save(consumer, "head_in_the_clouds", hidden(handRolled, "head_in_the_clouds", Items.PHANTOM_MEMBRANE)
                .addCriterion("puff", puffWhere(playerAt(LocationPredicate.Builder.inDimension(Level.OVERWORLD)
                        .setY(MinMaxBounds.Doubles.atLeast(aboveClouds))))));
        Holder<WorldClock> clock = registries.lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        // The window wraps around the end of the day, hence two ranges
        LootItemCondition.Builder sunrise = AnyOfCondition.anyOf(
                TimeCheck.time(clock, IntRangePredicate.lowerBound(SUNRISE_START)).setPeriod(DAY_TICKS),
                TimeCheck.time(clock, IntRangePredicate.upperBound(SUNRISE_END)).setPeriod(DAY_TICKS));
        save(consumer, "wake_and_bake", hidden(handRolled, "wake_and_bake", Items.SUNFLOWER)
                .addCriterion("puff", puffWhere(AllOfCondition.allOf(in(Level.OVERWORLD), sunrise))));
        save(consumer, "peace_pipe", hidden(handRolled, "peace_pipe", Items.DRAGON_BREATH)
                .addCriterion("puff", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.PUFF_NEAR_DRAGON)));

        save(consumer, "ride_it_out", hidden(handRolled, "ride_it_out", Items.CLOCK)
                .addCriterion("endured", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.BAD_TRIP_ENDURED)));
        save(consumer, "wet_whistle", hidden(handRolled, "wet_whistle", Items.GLASS_BOTTLE)
                .addCriterion("drank", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.WET_WHISTLE)));
        save(consumer, "staring_contest", hidden(handRolled, "staring_contest", Items.ENDER_EYE)
                .addCriterion("stare", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.STARED_DOWN_GUY)));

        AdvancementHolder nirvana = save(consumer, "nirvana", Advancement.Builder.advancement()
                .parent(handRolled)
                .display(ModItems.LIT_JOINT, title("nirvana"), description("nirvana"),
                        AdvancementType.CHALLENGE, true, true, true)
                .addCriterion("nirvana", EffectsChangedTrigger.TriggerInstance.hasEffects(
                        MobEffectsPredicate.Builder.effects().and(ModEffects.NIRVANA))));
        save(consumer, "chill_dude", hidden(nirvana, "chill_dude", Items.ENDER_PEARL)
                .addCriterion("stare", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.STARED_AT_ENDERMAN)));
        save(consumer, "featherweight", hidden(nirvana, "featherweight", Items.FEATHER)
                .addCriterion("glide", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.LONG_GLIDE)));
    }

    private static Advancement.Builder task(AdvancementHolder parent, String name, ItemLike icon) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon.asItem(), title(name), description(name), AdvancementType.TASK, true, true, false);
    }

    private static Advancement.Builder hidden(AdvancementHolder parent, String name, ItemLike icon) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon.asItem(), title(name), description(name), AdvancementType.TASK, true, true, true);
    }

    private static Advancement.Builder challenge(AdvancementHolder parent, String name, ItemLike icon) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon.asItem(), title(name), description(name), AdvancementType.CHALLENGE, true, true, false);
    }

    private static Criterion<?> puffWhere(LootItemCondition.Builder player) {
        return DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.PUFF, player);
    }

    private static LootItemCondition.Builder in(ResourceKey<Level> dimension) {
        return playerAt(LocationPredicate.Builder.inDimension(dimension));
    }

    private static LootItemCondition.Builder playerAt(LocationPredicate.Builder location) {
        return LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
                EntityPredicate.Builder.entity().located(location));
    }

    private static AdvancementHolder save(Consumer<AdvancementHolder> consumer, String name, Advancement.Builder builder) {
        AdvancementHolder advancement = builder.build(StonerCraft.id(name));
        consumer.accept(advancement);
        return advancement;
    }

    private static Criterion<?> has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Criterion<?> has(HolderGetter<Item> items, ItemLike item, DataComponentMatchers components) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(
                ItemPredicate.Builder.item().of(items, item).withComponents(components));
    }

    private static DataComponentMatchers exact(DataComponentExactPredicate predicate) {
        return DataComponentMatchers.Builder.components().exact(predicate).build();
    }

    private static Component title(String name) {
        return Component.translatable("advancements." + StonerCraft.MOD_ID + "." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements." + StonerCraft.MOD_ID + "." + name + ".description");
    }
}
