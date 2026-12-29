package com.github.alexthe666.alexsmobs.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemTarantulaHawkElytra extends Item {

    public ItemTarantulaHawkElytra(Item.Properties props, AMArmorMaterial mat) {
        super(props.humanoidArmor(mat.getMaterial(), ArmorType.CHESTPLATE).durability(800).rarity(Rarity.UNCOMMON)
                .component(DataComponents.GLIDER, Unit.INSTANCE));
    }

    public static boolean isUsable(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }
}
