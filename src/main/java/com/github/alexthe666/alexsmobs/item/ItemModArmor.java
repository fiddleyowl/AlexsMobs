package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.common.NeoForgeMod;

public class ItemModArmor extends Item {
    private final AMArmorMaterial amMaterial;

    public ItemModArmor(Item.Properties properties, AMArmorMaterial armorMaterial, ArmorType slot) {
        super(applyAttributes(properties.humanoidArmor(armorMaterial.getMaterial(), slot).durability(armorMaterial.getDurabilityForType(slot)), armorMaterial, slot));
        this.amMaterial = armorMaterial;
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

    private static Item.Properties applyAttributes(Item.Properties properties, AMArmorMaterial material, ArmorType slot) {
        ItemAttributeModifiers attributes = material.getMaterial().createAttributes(slot);
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot.getSlot());
        if (material == AMItemRegistry.CROCODILE_ARMOR_MATERIAL) {
            Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_croc_" + slot.getName());
            attributes = attributes.withModifierAdded(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 1.0, AttributeModifier.Operation.ADD_VALUE), group);
        } else if (material == AMItemRegistry.MOOSE_ARMOR_MATERIAL) {
            Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_moose_" + slot.getName());
            attributes = attributes.withModifierAdded(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), group);
        } else if (material == AMItemRegistry.FLYING_FISH_MATERIAL) {
            Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_flyingfish_" + slot.getName());
            attributes = attributes.withModifierAdded(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 0.5, AttributeModifier.Operation.ADD_VALUE), group);
        } else if (material == AMItemRegistry.KIMONO_MATERIAL) {
            Identifier id = Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "armor_kimono_" + slot.getName());
            attributes = attributes.withModifierAdded(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), group)
                    .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), group);
        }
        return properties.attributes(attributes);
    }
}
