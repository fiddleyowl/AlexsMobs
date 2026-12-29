package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelTusklin;
import com.github.alexthe666.alexsmobs.client.render.RenderTusklin;
import com.github.alexthe666.alexsmobs.entity.EntityTusklin;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class LayerTusklinGear extends RenderLayer<CitadelMobRenderer.State<EntityTusklin>, ModelTusklin> {
    private static final Identifier TEXTURE_SADDLE = Identifier.parse("alexsmobs:textures/entity/tusklin_saddle.png");
    private static final Identifier TEXTURE_SHOES = Identifier.parse("alexsmobs:textures/entity/tusklin_hooves.png");

    public LayerTusklinGear(RenderTusklin render) {
        super(render);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityTusklin> state, float netHeadYaw, float headPitch) {
        EntityTusklin entitylivingbaseIn = state.entity();
        if(entitylivingbaseIn.isSaddled()){
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutoutCull(TEXTURE_SADDLE));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        }
        if(!entitylivingbaseIn.getShoeStack().isEmpty()){
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, entitylivingbaseIn.getShoeStack().hasFoil() ? RenderTypes.armorCutoutNoCullGlint(TEXTURE_SHOES) : RenderTypes.armorCutoutNoCull(TEXTURE_SHOES));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        }
    }
}
