package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelKomodoDragon;
import com.github.alexthe666.alexsmobs.entity.EntityKomodoDragon;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class RenderKomodoDragon extends CitadelMobRenderer<EntityKomodoDragon, ModelKomodoDragon> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/komodo_dragon.png");
    private static final Identifier TEXTURE_SADDLE = Identifier.parse("alexsmobs:textures/entity/komodo_dragon_saddle.png");
    private static final Identifier TEXTURE_MAID = Identifier.parse("alexsmobs:textures/entity/komodo_dragon_maid.png");

    public RenderKomodoDragon(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelKomodoDragon(0.0F), 0.6F);
        this.addLayer(new LayerSaddle(this));
    }

    protected void scale(EntityKomodoDragon entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }

    public Identifier getTextureLocation(EntityKomodoDragon entity) {
        return TEXTURE;
    }

    static class LayerSaddle extends RenderLayer<CitadelMobRenderer.State<EntityKomodoDragon>, ModelKomodoDragon> {

        private static final ModelKomodoDragon MAID_MODEL = new ModelKomodoDragon(0.3F);
        private static final ModelKomodoDragon SADDLE_MODEL = new ModelKomodoDragon(0.5F);

        public LayerSaddle(RenderKomodoDragon render) {
            super(render);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityKomodoDragon> state, float netHeadYaw, float headPitch) {
            EntityKomodoDragon entitylivingbaseIn = state.entity();
            float limbSwing = state.walkAnimationPos;
            float limbSwingAmount = state.walkAnimationSpeed;
            float partialTicks = state.partialTick;
            float ageInTicks = state.ageInTicks;
            if(entitylivingbaseIn.isMaid()){
                VertexConsumer maid = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_MAID));
                this.getParentModel().copyPropertiesTo(MAID_MODEL);
                MAID_MODEL.prepareMobModel(entitylivingbaseIn, limbSwing, limbSwingAmount, partialTicks);
                MAID_MODEL.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                MAID_MODEL.renderToBuffer(matrixStackIn, maid, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0), -1);
            }
            if(entitylivingbaseIn.isSaddled()){
                VertexConsumer saddle = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_SADDLE));
                this.getParentModel().copyPropertiesTo(SADDLE_MODEL);
                SADDLE_MODEL.prepareMobModel(entitylivingbaseIn, limbSwing, limbSwingAmount, partialTicks);
                SADDLE_MODEL.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                SADDLE_MODEL.renderToBuffer(matrixStackIn, saddle, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0), -1);
            }
        }
    }
}