package com.github.alexthe666.alexsmobs.entity.ai;

import com.github.alexthe666.alexsmobs.entity.EntitySeal;
import com.github.alexthe666.citadel.server.entity.EntityFluidHelper;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class SealAIBask extends Goal {
    private final EntitySeal seal;

    public SealAIBask(EntitySeal seal) {
        this.seal = seal;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }

    public boolean canContinueToUse() {
        return this.seal.isBasking() && !EntityFluidHelper.isInWaterOrBubble(this.seal);
    }

    public boolean canUse() {
        if (EntityFluidHelper.isInWaterOrBubble(this.seal)) {
            return false;
        } else {
            return seal.getLastHurtByMob() == null && seal.getTarget() == null && seal.isBasking();
        }
    }

    public void tick() {
        this.seal.getNavigation().stop();
    }

    public void stop() {
        this.seal.setBasking(false);
    }
}
