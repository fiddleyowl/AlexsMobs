package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelTiger;
import com.github.alexthe666.alexsmobs.client.render.RenderTiger;
import com.github.alexthe666.alexsmobs.entity.EntityTiger;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;

public class LayerTigerEyes  extends RenderLayer<CitadelMobRenderer.State<EntityTiger>, ModelTiger> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/tiger/tiger_eyes.png");
    private static final Identifier TEXTURE_WHITE = Identifier.parse("alexsmobs:textures/entity/tiger/tiger_white_eyes.png");
    private static final Identifier TEXTURE_ANGRY = Identifier.parse("alexsmobs:textures/entity/tiger/tiger_angry_eyes.png");

    public LayerTigerEyes(RenderTiger render) {
        super(render);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityTiger> state, float netHeadYaw, float headPitch) {
        EntityTiger tiger = state.entity();
        if(!tiger.isSleeping()){
            long roundedTime = tiger.level().getOverworldClockTime() % 24000;
            boolean night = roundedTime >= 13000 && roundedTime <= 22000;
            BlockPos ratPos = tiger.getLightPosition();
            int i = tiger.level().getBrightness(LightLayer.SKY, ratPos);
            int j = tiger.level().getBrightness(LightLayer.BLOCK, ratPos);
            int brightness;
            if (night) {
                brightness = j;
            } else {
                brightness = Math.max(i, j);
            }
            if (brightness < 7 || tiger.getRemainingPersistentAngerTime() > 0) {
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.eyes(tiger.getRemainingPersistentAngerTime() > 0 ? TEXTURE_ANGRY : tiger.isWhite() ? TEXTURE_WHITE : TEXTURE));
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            }
        }
    }
}
