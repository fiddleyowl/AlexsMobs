package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelSkunk;
import com.github.alexthe666.alexsmobs.entity.EntitySkunk;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderSkunk extends CitadelMobRenderer<EntitySkunk, ModelSkunk> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/skunk.png");

    public RenderSkunk(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSkunk(), 0.45F);
    }

    public Identifier getTextureLocation(EntitySkunk entity) {
        return TEXTURE;
    }
}
