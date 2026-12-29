package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelCrocodile;
import com.github.alexthe666.alexsmobs.entity.EntityCrocodile;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class RenderCrocodile extends CitadelMobRenderer<EntityCrocodile, ModelCrocodile> {
    private static final Identifier TEXTURE_0 = Identifier.parse("alexsmobs:textures/entity/crocodile_0.png");
    private static final Identifier TEXTURE_1 = Identifier.parse("alexsmobs:textures/entity/crocodile_1.png");
    private static final Identifier TEXTURE_CROWN = Identifier.parse("alexsmobs:textures/entity/crocodile_crown.png");

    public RenderCrocodile(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelCrocodile(), 0.8F);
        this.addLayer(new CrownLayer(this));
    }

    protected void scale(EntityCrocodile entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(0.9F, 0.9F, 0.9F);
    }


    public Identifier getTextureLocation(EntityCrocodile entity) {
        return entity.isDesert() ? TEXTURE_1 : TEXTURE_0;
    }

    static class CrownLayer extends RenderLayer<CitadelMobRenderer.State<EntityCrocodile>, ModelCrocodile> {

        public CrownLayer(RenderCrocodile p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityCrocodile> state, float netHeadYaw, float headPitch) {
            EntityCrocodile entitylivingbaseIn = state.entity();
            if (entitylivingbaseIn.isCrowned()) {
                VertexConsumer shoeBuffer = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_CROWN));
                matrixStackIn.pushPose();
                this.getParentModel().renderToBuffer(matrixStackIn, shoeBuffer, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
                matrixStackIn.popPose();
            }
        }
    }


}
