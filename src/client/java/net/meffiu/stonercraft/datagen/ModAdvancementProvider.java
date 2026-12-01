package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.triggers.EffectsChangedTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The StonerCraft advancements tab. */
public class ModAdvancementProvider extends FabricAdvancementProvider {
    public ModAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {
        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(ModItems.HEMP_SEEDS, title("root"), description("root"),
                        Identifier.withDefaultNamespace("gui/advancements/backgrounds/husbandry"),
                        AdvancementType.TASK, false, false, false)
                .addCriterion("seeds", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.HEMP_SEEDS))
                .build(StonerCraft.id("root"));
        consumer.accept(root);

        // Hidden: it shows up in the tab only once reached
        consumer.accept(Advancement.Builder.advancement()
                .parent(root)
                .display(ModItems.LIT_JOINT, title("nirvana"), description("nirvana"),
                        AdvancementType.CHALLENGE, true, true, true)
                .addCriterion("nirvana", EffectsChangedTrigger.TriggerInstance.hasEffects(
                        MobEffectsPredicate.Builder.effects().and(ModEffects.NIRVANA)))
                .build(StonerCraft.id("nirvana")));
    }

    private static Component title(String name) {
        return Component.translatable("advancements." + StonerCraft.MOD_ID + "." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements." + StonerCraft.MOD_ID + "." + name + ".description");
    }
}
