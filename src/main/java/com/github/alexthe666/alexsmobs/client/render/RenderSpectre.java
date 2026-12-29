package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelSpectre;
import com.github.alexthe666.alexsmobs.entity.EntitySpectre;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class RenderSpectre extends CitadelMobRenderer<EntitySpectre, ModelSpectre> {
    private static final Identifier TEXTURE_BONE = Identifier
            .parse("alexsmobs:textures/entity/spectre_bone.png");
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/spectre.png");
    private static final Identifier TEXTURE_EYES = Identifier
            .parse("alexsmobs:textures/entity/spectre_glow.png");
    private static final Identifier TEXTURE_LEAD = Identifier
            .parse("alexsmobs:textures/entity/spectre_lead.png");

    public RenderSpectre(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSpectre(), 0.5F);
        this.addLayer(new SpectreEyesLayer(this));
        this.addLayer(new SpectreMembraneLayer(this));
    }

    protected void scale(EntitySpectre entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(1.3F, 1.3F, 1.3F);
    }

    protected int getBlockLightLevel(EntitySpectre entityIn, BlockPos partialTicks) {
        return 15;
    }

    public Identifier getTextureLocation(EntitySpectre entity) {
        return TEXTURE_BONE;
    }

    public float getAlphaForRender(EntitySpectre entityIn, float partialTicks) {
        return ((float) Math.sin((entityIn.tickCount + partialTicks) * 0.1F) + 1.5F) * 0.1F + 0.5F;
    }

    static class SpectreEyesLayer extends RenderLayer<CitadelMobRenderer.State<EntitySpectre>, ModelSpectre> {

        public SpectreEyesLayer(RenderSpectre p_i50928_1_) {
            super(p_i50928_1_);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CitadelMobRenderer.State<EntitySpectre> state, float yRot, float xRot) {
            collector.order(1).submitModel(getParentModel(), state, poseStack, renderType(), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }

        public RenderType renderType() {
            return RenderTypes.eyes(TEXTURE_EYES);
        }
    }

    class SpectreMembraneLayer extends RenderLayer<CitadelMobRenderer.State<EntitySpectre>, ModelSpectre> {

        public SpectreMembraneLayer(RenderSpectre p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntitySpectre> state, float netHeadYaw, float headPitch) {
            EntitySpectre entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            VertexConsumer lvt_11_1_ = GeometryBuffer.submit(bufferIn, this.getRenderType());
            this.getParentModel().renderToBuffer(matrixStackIn, lvt_11_1_, 15728640,
                    LivingEntityRenderer.getOverlayCoords(state, 0),
                    AMColorUtil.packColor(1.0F, 1.0F, 1.0F, getAlphaForRender(entitylivingbaseIn, partialTicks)));
            if (entitylivingbaseIn.isLeashed()) {
                VertexConsumer lead = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_LEAD));
                this.getParentModel().renderToBuffer(matrixStackIn, lead, 15728640,
                        LivingEntityRenderer.getOverlayCoords(state, 0), -1);
            }
        }

        public RenderType getRenderType() {
            return AMRenderTypes.getSpectreBones(TEXTURE);
        }
    }
}
