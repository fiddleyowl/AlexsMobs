package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelSunbird;
import com.github.alexthe666.alexsmobs.entity.EntitySunbird;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RenderSunbird extends CitadelMobRenderer<EntitySunbird, ModelSunbird> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/sunbird.png");
    private static final Identifier TEXTURE_GLOW = Identifier
            .parse("alexsmobs:textures/entity/sunbird_glow.png");

    public RenderSunbird(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSunbird(), 0.5F);
        this.addLayer(new LayerScorch(this));
    }

    private static void vertex(VertexConsumer p_114090_, Matrix4f p_114091_, Matrix3f p_114092_, int p_114093_,
            float p_114094_, float p_114095_, int p_114096_, int p_114097_) {
        org.joml.Vector3f normal = new org.joml.Vector3f(0.0F, 1.0F, 0.0F);
        normal.mul(p_114092_);
        org.joml.Vector4f pos = new org.joml.Vector4f(p_114094_, p_114095_, 0.0F, 1.0F);
        pos.mul(p_114091_);
        p_114090_.addVertex(pos.x, pos.y, pos.z).setColor(255, 255, 255, 100)
                .setUv((float) p_114096_, (float) p_114097_).setOverlay(OverlayTexture.NO_OVERLAY).setLight(p_114093_)
                .setNormal(normal.x, normal.y, normal.z);
    }

    @Override
    public void submit(CitadelMobRenderer.State<EntitySunbird> state, PoseStack poseStack, SubmitNodeCollector buffer, CameraRenderState cameraState) {
        EntitySunbird entity = state.entity();
        float partialTicks = state.partialTick;
        int light = state.lightCoords;
        super.submit(state, poseStack, buffer, cameraState);
        final float ageInTicks = entity.tickCount + partialTicks;
        final float scale = (12.0F + (float) Math.sin(ageInTicks * 0.3F)) * entity.getScorchProgress(partialTicks);
        if (scale > 0.0F) {
            poseStack.pushPose();
            poseStack.translate(0, entity.getBbHeight() * 0.5F, 0);
            poseStack.rotate(cameraState.orientation);
            poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
            poseStack.pushPose();
            poseStack.rotate(Axis.ZP.rotationDegrees(ageInTicks * 8F));
            poseStack.translate(-scale * 0.5F, -scale * 0.5F, 0);
            PoseStack.Pose posestack$pose = poseStack.last();
            Matrix4f matrix4f = posestack$pose.pose();
            Matrix3f matrix3f = posestack$pose.normal();
            VertexConsumer vertexconsumer = GeometryBuffer.submit(buffer, AMRenderTypes.getSunbirdShine());
            vertex(vertexconsumer, matrix4f, matrix3f, light, 0.0F, 0, 0, 1);
            vertex(vertexconsumer, matrix4f, matrix3f, light, scale, 0, 1, 1);
            vertex(vertexconsumer, matrix4f, matrix3f, light, scale, scale, 1, 0);
            vertex(vertexconsumer, matrix4f, matrix3f, light, 0.0F, scale, 0, 0);
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    protected void scale(EntitySunbird entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }

    protected int getBlockLightLevel(EntitySunbird entityIn, BlockPos partialTicks) {
        return 15;
    }

    public Identifier getTextureLocation(EntitySunbird entity) {
        return TEXTURE;
    }

    static class LayerScorch extends RenderLayer<CitadelMobRenderer.State<EntitySunbird>, ModelSunbird> {

        public LayerScorch(RenderSunbird p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntitySunbird> state, float netHeadYaw, float headPitch) {
            EntitySunbird entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            VertexConsumer scorch = GeometryBuffer.submit(bufferIn, AMRenderTypes.getEyesAlphaEnabled(TEXTURE_GLOW));
            float alpha = entitylivingbaseIn.getScorchProgress(partialTicks);
            this.getParentModel().renderToBuffer(matrixStackIn, scorch, 240,
                    LivingEntityRenderer.getOverlayCoords(state, 0), AMColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
        }
    }
}
