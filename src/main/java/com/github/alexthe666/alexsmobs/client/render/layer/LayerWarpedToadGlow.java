package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelWarpedToad;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.RenderWarpedToad;
import com.github.alexthe666.alexsmobs.entity.EntityWarpedToad;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class LayerWarpedToadGlow extends RenderLayer<CitadelMobRenderer.State<EntityWarpedToad>, ModelWarpedToad> {
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/warped_toad_glow.png");
    private static final Identifier TEXTURE_BLINKING = Identifier
            .parse("alexsmobs:textures/entity/warped_toad_glow_blink.png");

    public LayerWarpedToadGlow(RenderWarpedToad renderWarpedToad) {
        super(renderWarpedToad);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityWarpedToad> state, float netHeadYaw, float headPitch) {
        EntityWarpedToad entitylivingbaseIn = state.entity();
        float ageInTicks = state.ageInTicks;
        if (!entitylivingbaseIn.isBased()) {
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn,
                    AMRenderTypes.getEyesFlickering(entitylivingbaseIn.isBlinking() ? TEXTURE_BLINKING : TEXTURE, 0));
            final float alpha = 0.75F + (Mth.cos(ageInTicks * 0.2F) + 1F) * 0.125F;
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 240,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                    AMColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
        }
    }
}
