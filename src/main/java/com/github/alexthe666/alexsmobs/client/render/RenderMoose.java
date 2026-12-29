package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelMoose;
import com.github.alexthe666.alexsmobs.entity.EntityMoose;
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

public class RenderMoose extends CitadelMobRenderer<EntityMoose, ModelMoose> {
    private static final Identifier TEXTURE_ANTLERED = Identifier.parse("alexsmobs:textures/entity/moose_antlered.png");
    private static final Identifier TEXTURE_SNOWY_ANTLERED = Identifier.parse("alexsmobs:textures/entity/moose_snowy_antlered.png");
    private static final Identifier TEXTURE_SNOWY = Identifier.parse("alexsmobs:textures/entity/moose_snowy.png");
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/moose.png");

    public RenderMoose(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelMoose(), 0.8F);
        this.addLayer(new LayerSnow());
    }

    protected void scale(EntityMoose entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }


    public Identifier getTextureLocation(EntityMoose entity) {
        return entity.isAntlered() && !entity.isBaby() ? TEXTURE_ANTLERED : TEXTURE;
    }


    class LayerSnow extends RenderLayer<CitadelMobRenderer.State<EntityMoose>, ModelMoose> {

        public LayerSnow() {
            super(RenderMoose.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityMoose> state, float netHeadYaw, float headPitch) {
            EntityMoose entitylivingbaseIn = state.entity();
            if (entitylivingbaseIn.isSnowy()) {
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(entitylivingbaseIn.isAntlered() && !entitylivingbaseIn.isBaby() ? TEXTURE_SNOWY_ANTLERED : TEXTURE_SNOWY));
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            }
        }
    }
}
