package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelFly;
import com.github.alexthe666.alexsmobs.entity.EntityFly;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderFly extends CitadelMobRenderer<EntityFly, ModelFly> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/fly.png");

    public RenderFly(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelFly(), 0.2F);
    }

    protected void scale(EntityFly entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }

    protected boolean isShaking(CitadelMobRenderer.State<EntityFly> state) {
        EntityFly fly = state.entity();
        return fly.isInNether();
    }

    protected void setupRotations(CitadelMobRenderer.State<EntityFly> state, PoseStack matrixStackIn, float rotationYaw, float tickDelta) {
        EntityFly entityLiving = state.entity();
        if (this.isShaking(state)) {
            rotationYaw += (float)(Math.cos((double)entityLiving.tickCount * 7F) * Math.PI * (double)0.9F);
            float vibrate = 0.05F;
            matrixStackIn.translate((entityLiving.getRandom().nextFloat() - 0.5F)* vibrate, (entityLiving.getRandom().nextFloat() - 0.5F) * vibrate, (entityLiving.getRandom().nextFloat() - 0.5F)* vibrate);
        }
        super.setupRotations(state, matrixStackIn, rotationYaw, tickDelta);
    }

    public Identifier getTextureLocation(EntityFly entity) {
        return TEXTURE;
    }
}
