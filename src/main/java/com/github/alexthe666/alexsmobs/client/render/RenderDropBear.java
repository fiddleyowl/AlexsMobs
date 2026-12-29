package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelDropBear;
import com.github.alexthe666.alexsmobs.entity.EntityDropBear;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class RenderDropBear extends CitadelMobRenderer<EntityDropBear, ModelDropBear> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/dropbear.png");
    private static final Identifier TEXTURE_EYES = Identifier.parse("alexsmobs:textures/entity/dropbear_eyes.png");

    public RenderDropBear(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelDropBear(), 0.7F);
        this.addLayer(new EyeLayer(this));
    }

    protected void scale(EntityDropBear entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }


    public Identifier getTextureLocation(EntityDropBear entity) {
        return TEXTURE;
    }

    static class EyeLayer extends RenderLayer<CitadelMobRenderer.State<EntityDropBear>, ModelDropBear> {

        public EyeLayer(RenderDropBear render) {
            super(render);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityDropBear> state, float netHeadYaw, float headPitch) {
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.eyes(TEXTURE_EYES));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);

        }
    }
}