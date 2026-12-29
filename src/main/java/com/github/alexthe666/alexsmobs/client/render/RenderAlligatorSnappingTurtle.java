package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelAlligatorSnappingTurtle;
import com.github.alexthe666.alexsmobs.entity.EntityAlligatorSnappingTurtle;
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

public class RenderAlligatorSnappingTurtle
        extends CitadelMobRenderer<EntityAlligatorSnappingTurtle, ModelAlligatorSnappingTurtle> {
    private static final Identifier TEXTURE_MOSS = Identifier
            .parse("alexsmobs:textures/entity/alligator_snapping_turtle_moss.png");
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/alligator_snapping_turtle.png");

    public RenderAlligatorSnappingTurtle(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelAlligatorSnappingTurtle(), 0.75F);
        this.addLayer(new AlligatorSnappingTurtleMossLayer(this));
    }

    protected void scale(EntityAlligatorSnappingTurtle entitylivingbaseIn, PoseStack matrixStackIn,
            float partialTickTime) {
        float d = entitylivingbaseIn.getTurtleScale() < 0.01F ? 1F : entitylivingbaseIn.getTurtleScale();
        matrixStackIn.scale(d, d, d);
    }

    public Identifier getTextureLocation(EntityAlligatorSnappingTurtle entity) {
        return TEXTURE;
    }

    static class AlligatorSnappingTurtleMossLayer
            extends RenderLayer<CitadelMobRenderer.State<EntityAlligatorSnappingTurtle>, ModelAlligatorSnappingTurtle> {

        public AlligatorSnappingTurtleMossLayer(RenderAlligatorSnappingTurtle p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityAlligatorSnappingTurtle> state, float netHeadYaw, float headPitch) {
            EntityAlligatorSnappingTurtle entitylivingbaseIn = state.entity();
            if (entitylivingbaseIn.getMoss() > 0) {
                float mossAlpha = 0.15F * Math.clamp(entitylivingbaseIn.getMoss(), 0, 10);
                VertexConsumer mossbuffer = GeometryBuffer.submit(bufferIn, RenderTypes.entityTranslucent(TEXTURE_MOSS));
                this.getParentModel().renderToBuffer(matrixStackIn, mossbuffer, packedLightIn,
                        LivingEntityRenderer.getOverlayCoords(state, 0),
                        AMColorUtil.packColor(1.0F, 1.0F, 1.0F, Math.min(1.0F, mossAlpha)));
            }
        }
    }
}
