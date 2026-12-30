package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class AMLootRegistry {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> DEF_REG = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, AlexsMobs.MODID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> BANANA_DROP = DEF_REG.register("banana_drop", () -> BananaLootModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> BLOSSOM_DROP = DEF_REG.register("blossom_drop", () -> BlossomLootModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> ANCIENT_DART = DEF_REG.register("ancient_dart", () -> AncientDartLootModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> PIGSHOES = DEF_REG.register("pigshoes", () -> PigshoesLootModifier.CODEC);

    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_DEF_REG = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AlexsMobs.MODID);
    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<ConfigEnabledLootCondition>> CONFIG_ENABLED = LOOT_CONDITION_DEF_REG.register("config_enabled", () -> ConfigEnabledLootCondition.CODEC);
}
