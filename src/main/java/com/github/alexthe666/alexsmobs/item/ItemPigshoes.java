package com.github.alexthe666.alexsmobs.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class ItemPigshoes extends Item {

    public ItemPigshoes(Item.Properties props) {
        super(props.enchantable(1));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.FEATHER_FALLING) || enchantment.is(Enchantments.DEPTH_STRIDER)
                || enchantment.is(Enchantments.FROST_WALKER) || enchantment.is(Enchantments.SOUL_SPEED);
    }
}
