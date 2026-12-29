package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelMurmurBody;
import com.github.alexthe666.alexsmobs.client.model.ModelMurmurHead;
import com.github.alexthe666.alexsmobs.client.model.ModelMurmurNeck;
import com.github.alexthe666.alexsmobs.entity.EntityMurmur;
import com.github.alexthe666.citadel.client.gui.GuiBasicBook;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderMurmurBody extends CitadelMobRenderer<EntityMurmur, ModelMurmurBody> {
    public static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/murmur.png");
    public static final Identifier TEXTURE_ANGRY = Identifier.parse("alexsmobs:textures/entity/murmur_angry.png");
    public static boolean renderWithHead = false;
    private static final ModelMurmurNeck NECK_MODEL = new ModelMurmurNeck();
    private static final ModelMurmurHead HEAD_MODEL = new ModelMurmurHead();

    public RenderMurmurBody(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelMurmurBody(), 0.5F);
    }

    protected void scale(EntityMurmur entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(0.85F, 0.85F, 0.85F);
    }

    public void submit(CitadelMobRenderer.State<EntityMurmur> state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityMurmur body = state.entity();
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        super.submit(state, matrixStackIn, bufferIn, cameraState);
        if (renderWithHead || Boolean.TRUE.equals(state.getRenderData(GuiBasicBook.BOOK_PREVIEW)) || body.shouldRenderFakeHead()) {
            float f = Mth.rotLerp(partialTicks, body.yBodyRotO, body.yBodyRot);
            float f7 = state.ageInTicks;
            Identifier loc = this.getTextureLocation(body);
            int overlayCoords = getOverlayCoords(state, this.getWhiteOverlayProgress(state));
            matrixStackIn.pushPose();
            this.setupRotations(state, matrixStackIn, f, 1.0F);
            matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
            matrixStackIn.pushPose();
            matrixStackIn.translate(0, -2.9F, 0);
            scale(body, matrixStackIn, partialTicks);
            HEAD_MODEL.resetToDefaultPose();
            HEAD_MODEL.animateHair(f7);
            HEAD_MODEL.renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(loc)), packedLightIn, overlayCoords, -1);
            matrixStackIn.translate(0, 0.5F, 0);
            NECK_MODEL.resetToDefaultPose();
            NECK_MODEL.setAttributes(0.5F, 0, 0, 0);
            NECK_MODEL.renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(loc)), packedLightIn, overlayCoords, -1);
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    public Identifier getTextureLocation(EntityMurmur entity) {
        return entity.isAngry() ? TEXTURE_ANGRY : TEXTURE;
    }
}
