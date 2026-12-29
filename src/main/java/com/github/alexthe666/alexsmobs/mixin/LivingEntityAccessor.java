package com.github.alexthe666.alexsmobs.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Invoker("readAdditionalSaveData")
    void alexsmobs$readAdditionalSaveData(ValueInput input);

    @Invoker("addAdditionalSaveData")
    void alexsmobs$addAdditionalSaveData(ValueOutput output);
}
