package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public class LayerBasicGlow<T extends LivingEntity> extends RenderLayer<CitadelMobRenderer.State<T>, EntityModel<EntityRenderState>> {
    private final Identifier texture;
    private final RenderType renderType;

    public LayerBasicGlow(RenderLayerParent<CitadelMobRenderer.State<T>, EntityModel<EntityRenderState>> renderer, Identifier texture) {
        super(renderer);
        this.texture = texture;
        this.renderType = RenderTypes.eyes(texture);
    }

    public boolean shouldCombineTextures() {
        return true;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<T> state, float netHeadYaw, float headPitch) {
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, renderType);
        this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);

    }

}
