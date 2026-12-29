package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelWarpedMosco;
import com.github.alexthe666.alexsmobs.entity.EntityWarpedMosco;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderWarpedMosco extends CitadelMobRenderer<EntityWarpedMosco, ModelWarpedMosco> {
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/warped_mosco.png");
    private static final Identifier TEXTURE_EYES = Identifier
            .parse("alexsmobs:textures/entity/warped_mosco_glow.png");

    public RenderWarpedMosco(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelWarpedMosco(), 1F);
        this.addLayer(new WarpedMoscoGlowLayer(this));
    }

    public Identifier getTextureLocation(EntityWarpedMosco entity) {
        return TEXTURE;
    }

    static class WarpedMoscoGlowLayer extends RenderLayer<CitadelMobRenderer.State<EntityWarpedMosco>, ModelWarpedMosco> {

        public WarpedMoscoGlowLayer(RenderWarpedMosco p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityWarpedMosco> state, float netHeadYaw, float headPitch) {
            float ageInTicks = state.ageInTicks;
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, AMRenderTypes.getEyesFlickering(TEXTURE_EYES, 0));
            float alpha = 0.5F + (Mth.cos(ageInTicks * 0.2F) + 1F) * 0.2F;
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 240,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                    AMColorUtil.packColor(0.5F, 1.0F, 1.0F, alpha));

        }
    }
}
