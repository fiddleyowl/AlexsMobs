package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelStraddleboard;
import com.github.alexthe666.alexsmobs.entity.EntityStraddleboard;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class RenderStraddleboard extends CitadelEntityRenderer<EntityStraddleboard> {
    private static final Identifier TEXTURE_OVERLAY = Identifier
            .parse("alexsmobs:textures/entity/straddleboard_overlay.png");
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/straddleboard.png");
    private static final ModelStraddleboard BOARD_MODEL = new ModelStraddleboard();

    public RenderStraddleboard(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public Identifier getTextureLocation(EntityStraddleboard entity) {
        return TEXTURE;
    }

    @Override
    public void submit(CitadelEntityRenderer.State<EntityStraddleboard> state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityStraddleboard entityIn = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        matrixStackIn.pushPose();
        matrixStackIn.rotate(new Quaternionf().rotateY(180F * Mth.DEG_TO_RAD));
        matrixStackIn
                .rotate(Axis.YN.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) + 180));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
        matrixStackIn.pushPose();
        boolean lava = entityIn.isVehicle();
        float f2 = entityIn.getRockingAngle(partialTicks);
        if (!Mth.equal(f2, 0.0F)) {
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(entityIn.getRockingAngle(partialTicks)));
        }
        int k = entityIn.getColor();
        float r = (float) (k >> 16 & 255) / 255.0F;
        float g = (float) (k >> 8 & 255) / 255.0F;
        float b = (float) (k & 255) / 255.0F;
        float boardRot = entityIn.prevBoardRot + partialTicks * (entityIn.getBoardRot() - entityIn.prevBoardRot);
        matrixStackIn.rotate(Axis.ZP.rotationDegrees(boardRot));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(180));
        matrixStackIn.translate(0, -1.5F - Math.abs(boardRot * 0.007F) - (lava ? 0 : 0.25F), 0);
        BOARD_MODEL.animateBoard(entityIn, entityIn.tickCount + partialTicks);
        VertexConsumer ivertexbuilder2 = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_OVERLAY));
        BOARD_MODEL.renderToBuffer(matrixStackIn, ivertexbuilder2, packedLightIn, NO_OVERLAY,
                AMColorUtil.packColor(r, g, b, 1.0F));
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE));
        BOARD_MODEL.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, NO_OVERLAY, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();

    }

}
