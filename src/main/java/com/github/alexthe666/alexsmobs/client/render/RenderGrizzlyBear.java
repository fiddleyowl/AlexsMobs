package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelGrizzlyBear;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerGrizzlyHoney;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerGrizzlyItem;
import com.github.alexthe666.alexsmobs.entity.EntityGrizzlyBear;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class RenderGrizzlyBear extends CitadelMobRenderer<EntityGrizzlyBear, ModelGrizzlyBear> {
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/grizzly_bear.png");
    private static final Identifier TEXTURE_SNOWY = Identifier
            .parse("alexsmobs:textures/entity/grizzly_bear_snowy.png");
    public static final Identifier TEXTURE_FREDDY = Identifier
            .parse("alexsmobs:textures/entity/grizzly_bear_freddy.png");
    private static final Identifier TEXTURE_FREDDY_EYES = Identifier
            .parse("alexsmobs:textures/entity/grizzly_bear_freddy_eyes.png");

    public RenderGrizzlyBear(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelGrizzlyBear(), 0.8F);
        this.addLayer(new LayerFreddyEyes());
        this.addLayer(new LayerGrizzlyHoney(this));
        this.addLayer(new LayerSnow());
        this.addLayer(new LayerGrizzlyItem(this));
    }

    public boolean shouldRender(EntityGrizzlyBear livingEntityIn, Frustum camera, double camX, double camY,
            double camZ, float partialTicks) {
        if (livingEntityIn.getAprilFoolsFlag() == 5) {
            return false;
        }
        return super.shouldRender(livingEntityIn, camera, camX, camY, camZ, partialTicks);
    }

    public Identifier getTextureLocation(EntityGrizzlyBear entity) {
        return entity.isFreddy() ? TEXTURE_FREDDY : TEXTURE;
    }

    class LayerSnow extends RenderLayer<CitadelMobRenderer.State<EntityGrizzlyBear>, ModelGrizzlyBear> {

        public LayerSnow() {
            super(RenderGrizzlyBear.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityGrizzlyBear> state, float netHeadYaw, float headPitch) {
            EntityGrizzlyBear entitylivingbaseIn = state.entity();
            if (entitylivingbaseIn.isSnowy()) {
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_SNOWY));
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn,
                        LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            }
        }
    }

    class LayerFreddyEyes extends RenderLayer<CitadelMobRenderer.State<EntityGrizzlyBear>, ModelGrizzlyBear> {

        public LayerFreddyEyes() {
            super(RenderGrizzlyBear.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityGrizzlyBear> state, float netHeadYaw, float headPitch) {
            EntityGrizzlyBear entitylivingbaseIn = state.entity();
            if (entitylivingbaseIn.getAprilFoolsFlag() == 4 && entitylivingbaseIn.tickCount % 6 <= 2) {
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, AMRenderTypes.getEyesNoFog(TEXTURE_FREDDY_EYES));
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn,
                        LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                        AMColorUtil.packColor(1.0F, 1.0F, 1.0F, 0.1F));
            }
        }
    }
}
