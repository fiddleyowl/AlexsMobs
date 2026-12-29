package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class RenderNothing extends CitadelEntityRenderer<LivingEntity> {

    public RenderNothing(EntityRendererProvider.Context context) {
        super(context);
    }


    @Override
    public void submit(CitadelEntityRenderer.State<LivingEntity> state, PoseStack stack, SubmitNodeCollector buf, CameraRenderState cameraState) {

    }

    protected boolean shouldShowName(LivingEntity entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }
    @Override
    public Identifier getTextureLocation(LivingEntity entity) {
        return null;
    }
}
