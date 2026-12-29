package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelSoulVulture;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.RenderSoulVulture;
import com.github.alexthe666.alexsmobs.entity.EntitySoulVulture;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class LayerSoulVultureGlow extends RenderLayer<CitadelMobRenderer.State<EntitySoulVulture>, ModelSoulVulture> {
    private static final Identifier TEXTURE_GLOW = Identifier.parse("alexsmobs:textures/entity/soul_vulture/soul_vulture_glow.png");
    private static final Identifier TEXTURE_0 = Identifier.parse("alexsmobs:textures/entity/soul_vulture/soul_vulture_flames_0.png");
    private static final Identifier TEXTURE_1 = Identifier.parse("alexsmobs:textures/entity/soul_vulture/soul_vulture_flames_1.png");
    private static final Identifier TEXTURE_2 = Identifier.parse("alexsmobs:textures/entity/soul_vulture/soul_vulture_flames_2.png");

    public LayerSoulVultureGlow(RenderSoulVulture renderSoulVulture) {
        super(renderSoulVulture);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntitySoulVulture> state, float netHeadYaw, float headPitch) {
        EntitySoulVulture entitylivingbaseIn = state.entity();
        this.getParentModel().renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, AMRenderTypes.getGhost(TEXTURE_GLOW)), 240, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        if(entitylivingbaseIn.hasSoulHeart()){
            this.getParentModel().renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, AMRenderTypes.getGhost(getFlames(entitylivingbaseIn.tickCount))), 240, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        }
    }

    private Identifier getFlames(int tickCount) {
        final int i = tickCount / 3 % 3;
        return switch (i) {
            case 2 -> TEXTURE_2;
            case 1 -> TEXTURE_1;
            default -> TEXTURE_0;
        };
    }
}
