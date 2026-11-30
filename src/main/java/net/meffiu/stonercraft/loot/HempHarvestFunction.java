package net.meffiu.stonercraft.loot;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.entity.HempPlantBlockEntity;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Turns the base flower drop of a harvested hemp plant into its real harvest: adds the strain's
 * yield bonus and one flower per fertilizer the plant got, and sets the quality from its care.
 */
public class HempHarvestFunction extends LootItemConditionalFunction {
    public static final MapCodec<HempHarvestFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> commonFields(i).apply(i, HempHarvestFunction::new));

    private HempHarvestFunction(Optional<Holder<LootItemCondition>> condition) {
        super(condition);
    }

    public static LootItemConditionalFunction.Builder<?> harvest() {
        return simpleBuilder(HempHarvestFunction::new);
    }

    @Override
    public MapCodec<HempHarvestFunction> codec() {
        return MAP_CODEC;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_STATE, LootContextParams.BLOCK_ENTITY);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        int bonus = 0;
        BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
        if (state != null && state.hasProperty(HempPlantBlock.STRAIN)) {
            bonus += state.getValue(HempPlantBlock.STRAIN).flowerYieldBonus();
        }
        if (context.getOptional(LootContextParams.BLOCK_ENTITY) instanceof HempPlantBlockEntity plant) {
            bonus += plant.fedFertilizers().size() * Fertilizer.BONUS_FLOWERS;
            stack.set(ModDataComponents.HEMP_QUALITY, plant.expectedQuality());
        }
        stack.setCount(Math.max(0, stack.getCount() + bonus));
        return stack;
    }
}
