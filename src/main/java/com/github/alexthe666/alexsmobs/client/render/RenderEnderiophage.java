package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelEnderiophage;
import com.github.alexthe666.alexsmobs.entity.EntityEnderiophage;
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

public class RenderEnderiophage extends CitadelMobRenderer<EntityEnderiophage, ModelEnderiophage> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/enderiophage.png");
    private static final Identifier TEXTURE_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_glow.png");
    private static final Identifier TEXTURE_OVERWORLD = Identifier.parse("alexsmobs:textures/entity/enderiophage_overworld.png");
    private static final Identifier TEXTURE_OVERWORLD_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_overworld_glow.png");
    private static final Identifier TEXTURE_NETHER = Identifier.parse("alexsmobs:textures/entity/enderiophage_nether.png");
    private static final Identifier TEXTURE_NETHER_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_nether_glow.png");

    public RenderEnderiophage(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelEnderiophage(), 0.5F);
        this.addLayer(new EnderiophageEyesLayer(this));
    }

    @Nullable
    @Override
    protected RenderType getRenderType(CitadelMobRenderer.State<EntityEnderiophage> state, boolean p_230496_2_, boolean p_230496_3_, boolean p_230496_4_) {
        EntityEnderiophage p_230496_1_ = state.entity();
        Identifier resourcelocation = this.getTextureLocation(p_230496_1_);
        if (p_230496_3_) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (p_230496_2_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return p_230496_4_ ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    protected void scale(EntityEnderiophage entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float scale = entitylivingbaseIn.prevEnderiophageScale + (entitylivingbaseIn.getPhageScale() - entitylivingbaseIn.prevEnderiophageScale) * partialTickTime;
        matrixStackIn.scale(0.8F * scale, 0.8F * scale, 0.8F * scale);
    }


    public Identifier getTextureLocation(EntityEnderiophage entity) {
        return entity.getVariant() == 2 ? TEXTURE_NETHER : entity.getVariant() == 1 ? TEXTURE_OVERWORLD : TEXTURE;
    }

    static class EnderiophageEyesLayer extends RenderLayer<CitadelMobRenderer.State<EntityEnderiophage>, ModelEnderiophage> {

        public EnderiophageEyesLayer(RenderEnderiophage p_i50928_1_) {
            super(p_i50928_1_);
        }


        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityEnderiophage> state, float netHeadYaw, float headPitch) {
            EntityEnderiophage entitylivingbaseIn = state.entity();
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, this.getRenderType(entitylivingbaseIn));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 15728640, OverlayTexture.NO_OVERLAY, -1);
        }

        public RenderType renderType() {
            return AMRenderTypes.getGhost(TEXTURE_GLOW);
        }

        public RenderType getRenderType(EntityEnderiophage entity) {
            return AMRenderTypes.getGhost(entity.getVariant() == 2 ? TEXTURE_NETHER_GLOW : entity.getVariant() == 1 ? TEXTURE_OVERWORLD_GLOW : TEXTURE_GLOW);
        }
    }

}
