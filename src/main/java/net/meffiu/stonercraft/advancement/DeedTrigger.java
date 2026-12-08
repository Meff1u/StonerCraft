package net.meffiu.stonercraft.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** One trigger for everything vanilla criteria cannot see; the code that notices a deed reports it. */
public class DeedTrigger extends SimpleCriterionTrigger<DeedTrigger.TriggerInstance> {
    public enum Deed implements StringRepresentable {
        // A puff from anything smoked; conditions on the player narrow it down
        PUFF("puff"),
        PUFF_NEAR_DRAGON("puff_near_dragon"),
        SHARED_BONG("shared_bong"),
        BONG_HIT("bong_hit"),
        VAPE_PUFF("vape_puff"),
        SECOND_HELPING("second_helping"),
        STARED_AT_ENDERMAN("stared_at_enderman"),
        LONG_GLIDE("long_glide"),
        BAD_TRIP_ENDURED("bad_trip_endured"),
        // Another edible while one is still on its way
        IMPATIENT_BITE("impatient_bite"),
        // A bottle of water drunk against a dry mouth
        WET_WHISTLE("wet_whistle"),
        // The Bad Trip Guy vanished because the player stared it down
        STARED_DOWN_GUY("stared_down_guy"),
        // Slept through the day on Couch Lock and woke up at nightfall
        SLEPT_THROUGH_DAY("slept_through_day"),
        // A joint lit with the petrol lighter
        LIT_WITH_LIGHTER("lit_with_lighter");

        public static final Codec<Deed> CODEC = StringRepresentable.fromEnum(Deed::values);

        private final String name;

        Deed(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Deed deed) {
        trigger(player, instance -> instance.deed() == deed);
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player, Deed deed)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Deed.CODEC.fieldOf("deed").forGetter(TriggerInstance::deed)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> did(Deed deed) {
            return ModCriteria.DEED.createCriterion(new TriggerInstance(Optional.empty(), deed));
        }

        public static Criterion<TriggerInstance> did(Deed deed, LootItemCondition.Builder player) {
            return ModCriteria.DEED.createCriterion(new TriggerInstance(Optional.of(Holder.direct(player.build())), deed));
        }
    }
}
