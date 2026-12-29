package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelVoidWormBody;
import com.github.alexthe666.alexsmobs.client.model.ModelVoidWormTail;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.misc.VoidWormMetadataSection;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWormPart;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;

public abstract class LayerVoidWormGlow<T extends LivingEntity> extends RenderLayer<CitadelMobRenderer.State<T>, EntityModel<EntityRenderState>> {

    private final ResourceManager resourceManager;
    private final Object2BooleanMap<Identifier> mcmetaData;
    private EntityModel<EntityRenderState> layerModel;
    private final EntityModel bodyModel = new ModelVoidWormBody(1.001F);
    private final EntityModel tailModel = new ModelVoidWormTail(1.001F);

    public LayerVoidWormGlow(RenderLayerParent<CitadelMobRenderer.State<T>, EntityModel<EntityRenderState>> renderer, ResourceManager resourceManager,
            EntityModel<EntityRenderState> layerModel) {
        super(renderer);
        this.resourceManager = resourceManager;
        this.mcmetaData = new Object2BooleanOpenHashMap<>();
        this.layerModel = layerModel;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<T> state, float netHeadYaw, float headPitch) {
        T worm = state.entity();
        Identifier texture = getGlowTexture(worm);
        boolean special = isSpecialRenderer(texture);

        if (isGlowing(worm) || special) {
            if (special) {
                if (worm instanceof EntityVoidWormPart body) {
                    this.layerModel = body.isTail() ? tailModel : bodyModel;
                }
                this.layerModel.setupAnim(state);
                VertexConsumer consumer = AMRenderTypes.createMergedVertexConsumer(GeometryBuffer.submit(bufferIn, AMRenderTypes.VOID_WORM_PORTAL_OVERLAY), GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(texture)));
                this.layerModel.renderToBuffer(matrixStackIn, consumer, 240, OverlayTexture.NO_OVERLAY, -1);
            } else {
                float f = getAlpha(worm);
                this.getParentModel().renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.eyes(texture)), 240,
                        LivingEntityRenderer.getOverlayCoords(state, 1.0F), AMColorUtil.packColor(1.0F, 1.0F, 1.0F, f));
            }
        }
    }

    public abstract Identifier getGlowTexture(LivingEntity worm);

    public abstract boolean isGlowing(LivingEntity livingEntity);

    public abstract float getAlpha(LivingEntity livingEntity);

    private boolean isSpecialRenderer(Identifier resourceLocation) {
        if (mcmetaData.containsKey(resourceLocation)) {
            return mcmetaData.getBoolean(resourceLocation);
        }
        if (this.resourceManager.getResource(resourceLocation).isPresent()) {
            Resource resource = this.resourceManager.getResource(resourceLocation).get();
            try {
                VoidWormMetadataSection section = resource.metadata().getSection(VoidWormMetadataSection.SERIALIZER)
                        .orElse(new VoidWormMetadataSection());
                mcmetaData.put(resourceLocation, section.isEndPortalTexture());
                return section.isEndPortalTexture();
            } catch (Exception e) {
                e.printStackTrace();
                mcmetaData.put(resourceLocation, false);
                return false;
            }
        }
        mcmetaData.put(resourceLocation, false);
        return false;
    }

}
