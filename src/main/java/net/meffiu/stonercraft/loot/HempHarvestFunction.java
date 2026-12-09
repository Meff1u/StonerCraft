package net.meffiu.stonercraft.loot;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meffiu.stonercraft.block.HempPlantBlock;
import net.meffiu.stonercraft.block.entity.HempPlantData;
import net.meffiu.stonercraft.block.entity.HempPlantHolder;
import net.meffiu.stonercraft.item.Fertilizer;
import net.meffiu.stonercraft.item.HempStrain;
import net.meffiu.stonercraft.item.ModDataComponents;
import net.meffiu.stonercraft.item.StrainTraits;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

/**
 * Turns the base drop of a harvested hemp plant into its real harvest, reading the plant's block entity
 * (a {@link HempPlantHolder}: the plant itself, or a growbox harvesting through this loot table).
 *
 * Flowers: the genetics' flower bonus (the father is the plant's own, not the pollen), one flower per fertilizer, the holder's own bonus, the quality
 * from the care and the plant's father. Seeds: the plant's father; a ripe pollinated plant gives more
 * seeds instead, fathered by the pollen (and gives one flower less, those buds went to seed).
 */
public class HempHarvestFunction extends LootItemConditionalFunction.ContextUser {
    public static final MapCodec<HempHarvestFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> commonFields(i)
                    .and(Part.CODEC.fieldOf("part").forGetter(function -> function.part))
                    .apply(i, HempHarvestFunction::new));

    // Base drop of a ripe plant, before the bonuses this function adds
    public static final int FLOWERS_MIN = 2;
    public static final int FLOWERS_MAX = 4;
    public static final int RIPE_SEEDS_MIN = 1;
    public static final int RIPE_SEEDS_MAX = 2;
    public static final int POLLINATED_SEEDS_MIN = 3;
    public static final int POLLINATED_SEEDS_MAX = 5;
    public static final int POLLINATED_FLOWER_PENALTY = 1;
    // Penalties never take a ripe harvest down to nothing
    public static final int MIN_RIPE_FLOWERS = 1;

    private final Part part;

    private HempHarvestFunction(Optional<Holder<LootItemCondition>> condition, Part part) {
        super(condition);
        this.part = part;
    }

    public static LootItemConditionalFunction.Builder<?> harvest(Part part) {
        return simpleBuilder(condition -> new HempHarvestFunction(condition, part));
    }

    @Override
    public MapCodec<HempHarvestFunction> codec() {
        return MAP_CODEC;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.BLOCK_STATE, LootContextParams.BLOCK_ENTITY);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
        if (state == null || !state.hasProperty(HempPlantBlock.STRAIN)) {
            return stack;
        }
        HempStrain mother = state.getValue(HempPlantBlock.STRAIN);
        boolean ripe = HempPlantBlock.stageOf(state).isRipe();
        HempPlantHolder holder = context.getOptional(LootContextParams.BLOCK_ENTITY) instanceof HempPlantHolder found
                ? found : null;
        HempPlantData plant = holder != null ? holder.plantData() : null;
        HempStrain pollen = ripe && plant != null ? plant.getPollen() : null;
        HempStrain father = plant != null ? plant.getFather() : null;

        return switch (part) {
            case SEEDS -> {
                if (pollen != null) {
                    father = HempStrain.fatherOf(mother, pollen);
                    stack.setCount(context.getRandom().nextIntBetweenInclusive(POLLINATED_SEEDS_MIN, POLLINATED_SEEDS_MAX));
                }
                yield withFather(stack, father);
            }
            case FLOWERS -> {
                int bonus = roundedBonus(StrainTraits.of(mother, father).flowerBonus(), context.getRandom());
                if (plant != null) {
                    bonus += plant.fedFertilizers().size() * Fertilizer.BONUS_FLOWERS;
                    stack.set(ModDataComponents.HEMP_QUALITY, holder.expectedQuality());
                    if (ripe) {
                        bonus += holder.bonusFlowers();
                    }
                }
                if (pollen != null) {
                    bonus -= POLLINATED_FLOWER_PENALTY;
                }
                stack.setCount(Math.max(ripe ? MIN_RIPE_FLOWERS : 0, stack.getCount() + bonus));
                yield withFather(stack, father);
            }
        };
    }

    // A hybrid's average can be a fraction: that is the chance of one more flower
    private static int roundedBonus(float bonus, RandomSource random) {
        int whole = (int) Math.floor(bonus);
        return random.nextFloat() < bonus - whole ? whole + 1 : whole;
    }

    private static ItemStack withFather(ItemStack stack, @Nullable HempStrain father) {
        stack.set(ModDataComponents.HEMP_FATHER, father);
        return stack;
    }

    /** Which drop of the plant the function shapes. */
    public enum Part implements StringRepresentable {
        SEEDS("seeds"),
        FLOWERS("flowers");

        public static final Codec<Part> CODEC = StringRepresentable.fromEnum(Part::values);

        private final String serializedName;

        Part(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
