package net.meffiu.stonercraft.loot;

import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meffiu.stonercraft.config.ServerConfig;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

/**
 * Passes while a server config toggle is on. Checked each time a chest is filled or a villager rolls
 * its offers, so changing the config needs neither /reload nor a restart.
 */
public record ConfigOptionCondition(Option option) implements LootItemCondition {
    public static final MapCodec<ConfigOptionCondition> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Option.CODEC.fieldOf("option").forGetter(ConfigOptionCondition::option)
    ).apply(instance, ConfigOptionCondition::new));

    public enum Option implements StringRepresentable {
        CHEST_LOOT("chest_loot", ServerConfig::chestLoot),
        FARMER_TRADES("farmer_trades", ServerConfig::farmerTrades),
        WANDERING_TRADER_SEEDS("wandering_trader_seeds", ServerConfig::wanderingTraderSeeds);

        public static final Codec<Option> CODEC = StringRepresentable.fromEnum(Option::values);

        private final String name;
        private final Predicate<ServerConfig> enabled;

        Option(String name, Predicate<ServerConfig> enabled) {
            this.name = name;
            this.enabled = enabled;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    @Override
    public MapCodec<ConfigOptionCondition> codec() {
        return MAP_CODEC;
    }

    // The config can change at any time, so validation must not treat the value as fixed
    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        return null;
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public boolean test(LootContext context) {
        return option.enabled.test(ServerConfig.get());
    }

    public static LootItemCondition.Builder enabled(Option option) {
        return () -> new ConfigOptionCondition(option);
    }
}
