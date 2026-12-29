package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.entity.EntityMosquitoSpit;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.llama.LlamaSpitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderMosquitoSpit extends CitadelEntityRenderer<EntityMosquitoSpit> {
    private static final Identifier SPIT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/mosquito_spit.png");
    private final LlamaSpitModel model;

    public RenderMosquitoSpit(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
        this.model = new LlamaSpitModel(renderManagerIn.bakeLayer(ModelLayers.LLAMA_SPIT));
    }

    public void submit(CitadelEntityRenderer.State<EntityMosquitoSpit> state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityMosquitoSpit entityIn = state.entity;
        float partialTicks = state.partialTick;
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0D, (double) 0.15F, 0.0D);
        matrixStackIn
                .rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 90.0F));
        matrixStackIn.rotate(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, this.model.renderType(SPIT_TEXTURE));
        this.model.renderToBuffer(matrixStackIn, ivertexbuilder, 240, OverlayTexture.NO_OVERLAY, -1);
        matrixStackIn.popPose();
        super.submit(state, matrixStackIn, bufferIn, cameraState);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public Identifier getTextureLocation(EntityMosquitoSpit entity) {
        return SPIT_TEXTURE;
    }
}
