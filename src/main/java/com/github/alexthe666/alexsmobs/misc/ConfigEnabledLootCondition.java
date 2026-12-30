package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

/**
 * Loot condition that mirrors a config toggle so data-driven content
 * (villager trades) can stay in sync with the config option.
 */
public record ConfigEnabledLootCondition(String option) implements LootItemCondition {

    public static final MapCodec<ConfigEnabledLootCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.fieldOf("option").forGetter(ConfigEnabledLootCondition::option)
            ).apply(instance, ConfigEnabledLootCondition::new)
    );

    @Override
    public MapCodec<ConfigEnabledLootCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        return switch (option) {
            case "wanderingTraderOffers" -> AMConfig.wanderingTraderOffers;
            case "cockroachSpawnWeight" -> AMConfig.cockroachSpawnWeight > 0;
            case "blobfishSpawnWeight" -> AMConfig.blobfishSpawnWeight > 0;
            case "crocodileSpawnWeight" -> AMConfig.crocodileSpawnWeight > 0;
            default -> false;
        };
    }

    @Override
    public @Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
        return null;
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
