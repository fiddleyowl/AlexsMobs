package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.common.NeoForgeMod;

public class ItemModArmor extends Item {
    private Multimap<Holder<Attribute>, AttributeModifier> attributeMapCroc;
    private Multimap<Holder<Attribute>, AttributeModifier> attributeMapMoose;
    private Multimap<Holder<Attribute>, AttributeModifier> attributeMapFlyingFish;
    private Multimap<Holder<Attribute>, AttributeModifier> attributeMapKimono;
    private final AMArmorMaterial amMaterial;
    private final ArmorType type;

    public ItemModArmor(Item.Properties properties, AMArmorMaterial armorMaterial, ArmorType slot) {
        super(properties.humanoidArmor(armorMaterial.getMaterial(), slot).durability(armorMaterial.getDurabilityForType(slot)));
        this.amMaterial = armorMaterial;
        this.type = slot;
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (this.amMaterial == AMItemRegistry.CENTIPEDE_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.centipede_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.EMU_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.emu_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (this.amMaterial == AMItemRegistry.ROADRUNNER_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.roadrunner_boots.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.amMaterial == AMItemRegistry.RACCOON_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.frontier_cap.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.amMaterial == AMItemRegistry.FROSTSTALKER_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.froststalker_helmet.desc").withStyle(ChatFormatting.AQUA));
        }
        if (this.amMaterial == AMItemRegistry.ROCKY_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.rocky_chestplate.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.SOMBRERO_ARMOR_MATERIAL && AlexsMobs.isAprilFools()) {
            tooltip.accept(Component.translatable("item.alexsmobs.sombrero.special_desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.FLYING_FISH_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.flying_fish_boots.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.NOVELTY_HAT_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.novelty_hat.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.KIMONO_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.unsettling_kimono.desc").withStyle(ChatFormatting.GRAY));
        }
    }

    private void buildCrocAttributes(AMArmorMaterial materialIn) {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
        Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_croc_" + type.getName());
        builder.put(Attributes.ARMOR, new AttributeModifier(id, materialIn.getDefenseForType(this.type), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, materialIn.getToughness(), AttributeModifier.Operation.ADD_VALUE));
        builder.put(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 1.0, AttributeModifier.Operation.ADD_VALUE));
        float knockbackResistance = materialIn.getKnockbackResistance();
        if (knockbackResistance > 0) {
            builder.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, knockbackResistance, AttributeModifier.Operation.ADD_VALUE));
        }
        attributeMapCroc = builder.build();
    }

    private void buildFlyingFishAttributes(AMArmorMaterial materialIn) {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
        Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_flyingfish_" + type.getName());
        builder.put(Attributes.ARMOR, new AttributeModifier(id, materialIn.getDefenseForType(this.type), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, materialIn.getToughness(), AttributeModifier.Operation.ADD_VALUE));
        builder.put(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 0.5, AttributeModifier.Operation.ADD_VALUE));
        attributeMapFlyingFish = builder.build();
    }

    private void buildMooseAttributes(AMArmorMaterial materialIn) {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
        Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_moose_" + type.getName());
        builder.put(Attributes.ARMOR, new AttributeModifier(id, materialIn.getDefenseForType(this.type), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, materialIn.getToughness(), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE));
        float knockbackResistance = materialIn.getKnockbackResistance();
        if (knockbackResistance > 0) {
            builder.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, knockbackResistance, AttributeModifier.Operation.ADD_VALUE));
        }
        attributeMapMoose = builder.build();
    }

    private void buildKimonoAttributes(AMArmorMaterial materialIn) {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
        Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_kimono_" + type.getName());
        builder.put(Attributes.ARMOR, new AttributeModifier(id, materialIn.getDefenseForType(this.type), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, materialIn.getToughness(), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE));
        attributeMapKimono = builder.build();
    }

    public Multimap<Holder<Attribute>, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        if (amMaterial == AMItemRegistry.CROCODILE_ARMOR_MATERIAL && equipmentSlot == this.type.getSlot()) {
            if (attributeMapCroc == null) {
                buildCrocAttributes(AMItemRegistry.CROCODILE_ARMOR_MATERIAL);
            }
            return attributeMapCroc;
        }
        if (amMaterial == AMItemRegistry.MOOSE_ARMOR_MATERIAL && equipmentSlot == this.type.getSlot()) {
            if (attributeMapMoose == null) {
                buildMooseAttributes(AMItemRegistry.MOOSE_ARMOR_MATERIAL);
            }
            return attributeMapMoose;
        }
        if (amMaterial == AMItemRegistry.FLYING_FISH_MATERIAL && equipmentSlot == this.type.getSlot()) {
            if (attributeMapFlyingFish == null) {
                buildFlyingFishAttributes(AMItemRegistry.FLYING_FISH_MATERIAL);
            }
            return attributeMapFlyingFish;
        }
        if (amMaterial == AMItemRegistry.KIMONO_MATERIAL && equipmentSlot == this.type.getSlot()) {
            if (attributeMapKimono == null) {
                buildKimonoAttributes(AMItemRegistry.KIMONO_MATERIAL);
            }
            return attributeMapKimono;
        }
        return ImmutableMultimap.of();
    }
}

