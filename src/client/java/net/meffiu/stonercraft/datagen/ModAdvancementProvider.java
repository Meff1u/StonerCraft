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
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.EffectsChangedTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** The StonerCraft advancements tab: farming, genetics and smoking branches, plus a few hidden jokes. */
public class ModAdvancementProvider extends FabricAdvancementProvider {
    public ModAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {
        HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);

        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(ModItems.HEMP_SEEDS, title("root"), description("root"),
                        Identifier.withDefaultNamespace("gui/advancements/backgrounds/husbandry"),
                        AdvancementType.TASK, false, false, false)
                .addCriterion("seeds", has(ModItems.HEMP_SEEDS))
                .build(StonerCraft.id("root"));
        consumer.accept(root);

        farming(consumer, items, registries, root);
        genetics(consumer, items, root);
        smoking(consumer, root);
    }

    private static void farming(Consumer<AdvancementHolder> consumer, HolderGetter<Item> items,
            HolderLookup.Provider registries, AdvancementHolder root) {
        AdvancementHolder harvest = save(consumer, "first_harvest",
                task(root, "first_harvest", ModItems.HEMP_FLOWER).addCriterion("flower", has(ModItems.HEMP_FLOWER)));
        AdvancementHolder patience = save(consumer, "patience",
                task(harvest, "patience", ModBlocks.DRYING_RACK).addCriterion("dried", has(ModItems.DRIED_HEMP_FLOWER)));
        DataComponentMatchers cured = DataComponentMatchers.Builder.components().any(ModDataComponents.HEMP_CURED).build();
        save(consumer, "aged", task(patience, "aged", ModBlocks.CURING_JAR)
                .addCriterion("cured", has(items, ModItems.DRIED_HEMP_FLOWER, cured)));

        DataComponentMatchers premium = exact(DataComponentExactPredicate.expect(ModDataComponents.HEMP_QUALITY, HempQuality.HIGH));
        AdvancementHolder topShelf = save(consumer, "top_shelf", task(harvest, "top_shelf", ModItems.DRIED_HEMP_FLOWER)
                .requirements(AdvancementRequirements.Strategy.OR)
                .addCriterion("fresh", has(items, ModItems.HEMP_FLOWER, premium))
                .addCriterion("dried", has(items, ModItems.DRIED_HEMP_FLOWER, premium)));
        save(consumer, "hands_off", task(topShelf, "hands_off", ModBlocks.GROWBOX)
                .addCriterion("growbox", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(
                        registries.lookupOrThrow(Registries.BLOCK), ModBlocks.GROWBOX)));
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
        Advancement.Builder breeder = Advancement.Builder.advancement()
                .parent(matchmaker)
                .display(Items.BRUSH, title("master_breeder"), description("master_breeder"),
                        AdvancementType.CHALLENGE, true, true, false);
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

    private static void smoking(Consumer<AdvancementHolder> consumer, AdvancementHolder root) {
        AdvancementHolder handRolled = save(consumer, "hand_rolled",
                task(root, "hand_rolled", ModItems.JOINT).addCriterion("joint", has(ModItems.JOINT)));
        AdvancementHolder bubbles = save(consumer, "bubbles", task(handRolled, "bubbles", ModBlocks.BONG)
                .addCriterion("hit", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.BONG_HIT)));
        save(consumer, "vape_nation", task(bubbles, "vape_nation", ModItems.VAPORIZER)
                .addCriterion("puff", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.VAPE_PUFF)));

        // Hidden ones show up in the tab only once reached
        MobEffectsPredicate.MobEffectInstancePredicate secondLevel = new MobEffectsPredicate.MobEffectInstancePredicate(
                MinMaxBounds.Ints.atLeast(1), MinMaxBounds.Ints.ANY, Optional.empty(), Optional.empty());
        save(consumer, "lungs_on_leave", hidden(handRolled, "lungs_on_leave", Items.MILK_BUCKET)
                .addCriterion("cough", EffectsChangedTrigger.TriggerInstance.hasEffects(
                        MobEffectsPredicate.Builder.effects().and(ModEffects.COUGH, secondLevel))));
        save(consumer, "seconds", hidden(handRolled, "seconds", Items.COOKIE)
                .addCriterion("ate", DeedTrigger.TriggerInstance.did(DeedTrigger.Deed.SECOND_HELPING)));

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
