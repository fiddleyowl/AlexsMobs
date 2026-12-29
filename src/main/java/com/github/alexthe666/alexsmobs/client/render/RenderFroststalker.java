package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelFroststalker;
import com.github.alexthe666.alexsmobs.entity.EntityFroststalker;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderFroststalker extends CitadelMobRenderer<EntityFroststalker, ModelFroststalker> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/froststalker.png");
    private static final Identifier TEXTURE_NOSPIKES = Identifier.parse("alexsmobs:textures/entity/froststalker_nospikes.png");

    public RenderFroststalker(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelFroststalker(), 0.4F);
    }

    protected void scale(EntityFroststalker entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }

    public Identifier getTextureLocation(EntityFroststalker entity) {
        return entity.hasSpikes() ? TEXTURE : TEXTURE_NOSPIKES;
    }

    protected boolean isShaking(CitadelMobRenderer.State<EntityFroststalker> state) {
        EntityFroststalker entity = state.entity();
        return entity.isInWaterOrRain() && !entity.hasSpikes();
    }

}
