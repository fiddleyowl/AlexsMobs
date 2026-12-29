package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelCombJelly;
import com.github.alexthe666.alexsmobs.entity.EntityCombJelly;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class RenderCombJelly extends CitadelMobRenderer<EntityCombJelly, ModelCombJelly> {
    private static final Identifier TEXTURE_0 = Identifier.parse("alexsmobs:textures/entity/comb_jelly_blue.png");
    private static final Identifier TEXTURE_1 = Identifier.parse("alexsmobs:textures/entity/comb_jelly_green.png");
    private static final Identifier TEXTURE_2 = Identifier.parse("alexsmobs:textures/entity/comb_jelly_red.png");
    private static final Identifier TEXTURE_OVERLAY = Identifier.parse("alexsmobs:textures/entity/comb_jelly_overlay.png");
    private static final ModelCombJelly STRIPES_MODEL = new ModelCombJelly(0.05F);
    public RenderCombJelly(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelCombJelly(0.0F), 0.3F);
        this.addLayer(new RainbowLayer(this));
    }

    protected void scale(EntityCombJelly jelly, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(jelly.getJellyScale(), jelly.getJellyScale(), jelly.getJellyScale());
    }

    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<EntityCombJelly> state, boolean normal, boolean invis, boolean outline) {
        EntityCombJelly jelly = state.entity();
        Identifier resourcelocation = this.getTextureLocation(jelly);
        if (invis) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (normal) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return outline ? RenderTypes.outline(resourcelocation) : null;
        }
    }


    public Identifier getTextureLocation(EntityCombJelly entity) {
        return entity.getVariant() == 0 ? TEXTURE_0 : entity.getVariant() == 1 ? TEXTURE_1 : TEXTURE_2;
    }

    static class RainbowLayer extends RenderLayer<CitadelMobRenderer.State<EntityCombJelly>, ModelCombJelly> {

        public RainbowLayer(RenderCombJelly render) {
            super(render);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityCombJelly> state, float netHeadYaw, float headPitch) {
            EntityCombJelly entitylivingbaseIn = state.entity();
            float limbSwing = state.walkAnimationPos;
            float limbSwingAmount = state.walkAnimationSpeed;
            float ageInTicks = state.ageInTicks;
            VertexConsumer rainbow = AMRenderTypes.createMergedVertexConsumer(GeometryBuffer.submit(bufferIn, AMRenderTypes.COMBJELLY_RAINBOW_GLINT), GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_OVERLAY)));
            STRIPES_MODEL.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            STRIPES_MODEL.renderToBuffer(matrixStackIn, rainbow, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
