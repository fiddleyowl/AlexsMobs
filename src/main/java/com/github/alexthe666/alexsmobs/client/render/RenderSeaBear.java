package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelSeaBear;
import com.github.alexthe666.alexsmobs.entity.EntitySeaBear;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderSeaBear extends CitadelMobRenderer<EntitySeaBear, ModelSeaBear> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/sea_bear.png");

    public RenderSeaBear(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSeaBear(), 1.2F);
    }

    protected void scale(EntitySeaBear entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }

    public Identifier getTextureLocation(EntitySeaBear entity) {
        return TEXTURE;
    }
}
