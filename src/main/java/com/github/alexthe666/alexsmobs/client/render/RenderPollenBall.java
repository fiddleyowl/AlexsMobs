package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelPollenBall;
import com.github.alexthe666.alexsmobs.entity.EntityPollenBall;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderPollenBall extends CitadelEntityRenderer<EntityPollenBall> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/pollen_ball.png");
    private static final ModelPollenBall MODEL_POLLEN_BALL = new ModelPollenBall();

    public RenderPollenBall(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public Identifier getTextureLocation(EntityPollenBall entity) {
        return TEXTURE;
    }

    @Override
    public void submit(CitadelEntityRenderer.State<EntityPollenBall> state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityPollenBall entityIn = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        matrixStackIn.pushPose();
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0D, (double) -0.25F, 0.0D);
        matrixStackIn
                .rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 180F));
        matrixStackIn.pushPose();
        matrixStackIn.translate(0, 0.5F, 0);
        matrixStackIn.scale(1F, 1F, 1F);
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, AMRenderTypes.getFullBright(getTextureLocation(entityIn)));
        MODEL_POLLEN_BALL.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();
        matrixStackIn.popPose();
    }

}
