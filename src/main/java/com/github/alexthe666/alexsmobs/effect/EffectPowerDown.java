package com.github.alexthe666.alexsmobs.effect;

import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import com.github.alexthe666.citadel.server.entity.EntityFluidHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.gameevent.GameEvent;

public class EffectPowerDown extends MobEffect {

    protected EffectPowerDown() {
        super(MobEffectCategory.NEUTRAL, 0x00000);
        // ClientEvents limits the fade by the remaining duration, even for effects shorter than 20 ticks.
        this.setBlendDuration(20, 0, 0);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.parse("alexsmobs:power_down_speed"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        applyPowerDown(entity);
        return true;
    }

    public static void applyPowerDown(LivingEntity entity) {
        if(entity.getDeltaMovement().y > 0 && !EntityFluidHelper.isInWaterOrBubble(entity)){
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0, 1));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            entity.playSound(AMSoundRegistry.APRIL_FOOLS_POWER_OUTAGE.get(), 1.5F, 1);
            entity.gameEvent(GameEvent.ENTITY_ACTION);
        }
    }

    public String getDescriptionId() {
        return "alexsmobs.potion.power_down";
    }
}
