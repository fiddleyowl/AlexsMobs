package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

public class AMArmorMaterial {

    protected static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};

    private final String name;
    private final int durability;
    private final int[] damageReduction;
    private final int enchantability;
    private final Holder<SoundEvent> sound;
    private final float toughness;
    public float knockbackResistance = 0.0F;
    private final ArmorMaterial material;

    public AMArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = 0;
        this.material = createMaterial();
    }

    public AMArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness, float knockbackResist) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResist;
        this.material = createMaterial();
    }

    private ArmorMaterial createMaterial() {
        EnumMap<ArmorType, Integer> defenseMap = Util.make(new EnumMap<>(ArmorType.class), map -> {
            map.put(ArmorType.BOOTS, this.damageReduction[3]);
            map.put(ArmorType.LEGGINGS, this.damageReduction[2]);
            map.put(ArmorType.CHESTPLATE, this.damageReduction[1]);
            map.put(ArmorType.HELMET, this.damageReduction[0]);
            map.put(ArmorType.BODY, this.damageReduction[1]);
        });
        Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, this.name);
        return new ArmorMaterial(this.durability, defenseMap, this.enchantability, this.sound, this.toughness,
                this.knockbackResistance, TagKey.create(Registries.ITEM, id.withPrefix("repairs_")),
                ResourceKey.create(EquipmentAssets.ROOT_ID, id));
    }

    public int getDurabilityForType(ArmorType type) {
        return MAX_DAMAGE_ARRAY[type.ordinal()] * this.durability;
    }

    public int getDefenseForType(ArmorType type) {
        return switch (type) {
            case HELMET -> this.damageReduction[0];
            case CHESTPLATE, BODY -> this.damageReduction[1];
            case LEGGINGS -> this.damageReduction[2];
            case BOOTS -> this.damageReduction[3];
        };
    }

    public int getEnchantmentValue() {
        return this.enchantability;
    }

    public Holder<SoundEvent> getEquipSound() {
        return this.sound;
    }

    public String getName() {
        return name;
    }

    public float getToughness() {
        return toughness;
    }

    public float getKnockbackResistance() {
        return knockbackResistance;
    }

    public ArmorMaterial getMaterial() {
        return material;
    }
}
