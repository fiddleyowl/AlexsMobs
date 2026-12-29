package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelGuster;
import com.github.alexthe666.alexsmobs.entity.EntityGuster;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class RenderGuster extends CitadelMobRenderer<EntityGuster, ModelGuster> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/guster.png");
    private static final Identifier TEXTURE_GOOGLY = Identifier.parse("alexsmobs:textures/entity/guster_silly.png");
    private static final Identifier TEXTURE_EYES = Identifier.parse("alexsmobs:textures/entity/guster_eye.png");
    private static final Identifier TEXTURE_RED = Identifier.parse("alexsmobs:textures/entity/guster_red.png");
    private static final Identifier TEXTURE_SOUL = Identifier.parse("alexsmobs:textures/entity/guster_soul.png");
    private static final Identifier TEXTURE_SOUL_EYES = Identifier.parse("alexsmobs:textures/entity/guster_eye_soul.png");

    public RenderGuster(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelGuster(), 0.25F);
        this.addLayer(new GusterEyesLayer(this));
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<EntityGuster> state, boolean p_230496_2_, boolean p_230496_3_, boolean p_230496_4_) {
        EntityGuster p_230496_1_ = state.entity();
        Identifier resourcelocation = this.getTextureLocation(p_230496_1_);
        if (p_230496_3_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else if (p_230496_2_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return p_230496_4_ ? RenderTypes.outline(resourcelocation) : null;
        }
    }


    public Identifier getTextureLocation(EntityGuster entity) {
        return entity.isGooglyEyes() ? TEXTURE_GOOGLY : entity.getVariant() == 2 ? TEXTURE_SOUL : entity.getVariant() == 1 ? TEXTURE_RED : TEXTURE;
    }

    static class GusterEyesLayer extends RenderLayer<CitadelMobRenderer.State<EntityGuster>, ModelGuster> {

        public GusterEyesLayer(RenderGuster p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityGuster> state, float netHeadYaw, float headPitch) {
            EntityGuster entitylivingbaseIn = state.entity();
            if(!entitylivingbaseIn.isGooglyEyes()){
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, entitylivingbaseIn.getVariant() == 2 ? AMRenderTypes.getEyesNoCull(TEXTURE_SOUL_EYES) : AMRenderTypes.getEyesNoCull(TEXTURE_EYES));
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 15728640, OverlayTexture.NO_OVERLAY, -1);
            }
        }

        public RenderType renderType() {
            return AMRenderTypes.getEyesNoCull(TEXTURE_EYES);
        }
    }
}
