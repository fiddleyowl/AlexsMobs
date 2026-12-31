package com.github.alexthe666.alexsmobs.effect;

import com.github.alexthe666.citadel.server.entity.EntityFluidHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class EffectOiled extends MobEffect {

    public EffectOiled() {
        super(MobEffectCategory.BENEFICIAL, 0XFFE89C);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        applyOiled(entity);
        return true;
    }

    public static void applyOiled(LivingEntity entity) {
       if(EntityFluidHelper.isInWaterRainOrBubble(entity)){
           if(!entity.isShiftKeyDown()){
               entity.setDeltaMovement(entity.getDeltaMovement().add(0, 0.1D, 0));
           }else{
               entity.fallDistance = 0;
           }
           if (!entity.onGround()) {
               Vec3 vector3d = entity.getDeltaMovement();
               entity.setDeltaMovement(vector3d.multiply(1.0D, 0.9D, 1.0D));
           }
       }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    public String getDescriptionId() {
        return "alexsmobs.potion.oiled";
    }

}
