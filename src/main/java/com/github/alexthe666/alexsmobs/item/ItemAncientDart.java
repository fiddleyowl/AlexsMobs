package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.entity.EntityTossedItem;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class ItemAncientDart extends Item implements ProjectileItem {

    public ItemAncientDart(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        EntityTossedItem tossedItem = new EntityTossedItem(level, position.x(), position.y(), position.z());
        tossedItem.setDart(true);
        return tossedItem;
    }
}
