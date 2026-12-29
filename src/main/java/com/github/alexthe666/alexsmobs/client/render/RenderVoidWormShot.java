package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelVoidWormShot;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWormShot;
import com.github.alexthe666.alexsmobs.entity.util.Maths;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class RenderVoidWormShot extends CitadelEntityRenderer<EntityVoidWormShot> {
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/void_worm/void_worm_shot.png");
    private static final ModelVoidWormShot MODEL = new ModelVoidWormShot();

    public RenderVoidWormShot(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public Identifier getTextureLocation(EntityVoidWormShot entity) {
        return TEXTURE;
    }

    @Override
    public void submit(CitadelEntityRenderer.State<EntityVoidWormShot> state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityVoidWormShot entityIn = state.entity;
        float partialTicks = state.partialTick;
        matrixStackIn.pushPose();
        matrixStackIn.rotate((new Quaternionf()).rotateX(Maths.rad(180)));
        matrixStackIn.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot())));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
        matrixStackIn.pushPose();
        MODEL.animate(entityIn, entityIn.tickCount + partialTicks);
        float home = (entityIn.prevStopHomingProgress
                + (entityIn.getStopHomingProgress() - entityIn.prevStopHomingProgress) * partialTicks)
                / EntityVoidWormShot.HOME_FOR;
        float colorize = home;
        matrixStackIn.translate(0, -1.5F, 0);
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, AMRenderTypes.getFullBright(getTextureLocation(entityIn)));
        MODEL.renderToBuffer(matrixStackIn, ivertexbuilder, 210, NO_OVERLAY,
                AMColorUtil.packColor(Math.max(colorize, 0.2F), Math.max(colorize, 0.2F), 1.0F, 1.0F));
        matrixStackIn.popPose();
        matrixStackIn.popPose();

    }

}
