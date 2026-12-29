package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelTusklin;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerTusklinGear;
import com.github.alexthe666.alexsmobs.entity.EntityTusklin;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderTusklin extends CitadelMobRenderer<EntityTusklin, ModelTusklin> {

    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/tusklin.png");

    public RenderTusklin(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelTusklin(), 1.0F);
        this.addLayer(new LayerTusklinGear(this));
    }

    protected boolean isShaking(CitadelMobRenderer.State<EntityTusklin> state) {
        EntityTusklin entity = state.entity();
        return entity.isInNether();
    }

    @Override
    public Identifier getTextureLocation(EntityTusklin tusklin) {
        return TEXTURE;
    }
}
