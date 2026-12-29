package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelSeal;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerSealItem;
import com.github.alexthe666.alexsmobs.entity.EntitySeal;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.NeoForge;

public class RenderSeal extends CitadelMobRenderer<EntitySeal, ModelSeal> {
    private static final Identifier TEXTURE_BROWN_0 = Identifier.parse("alexsmobs:textures/entity/seal/seal_brown_0.png");
    private static final Identifier TEXTURE_BROWN_1 = Identifier.parse("alexsmobs:textures/entity/seal/seal_brown_1.png");
    private static final Identifier TEXTURE_ARCTIC_0 = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_0.png");
    private static final Identifier TEXTURE_ARCTIC_1 = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_1.png");
    private static final Identifier TEXTURE_ARCTIC_BABY = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_baby.png");
    private static final Identifier TEXTURE_TEARS = Identifier.parse("alexsmobs:textures/entity/seal/seal_crying.png");
    private static final Identifier TEXTURE_TONGUE = Identifier.parse("alexsmobs:textures/entity/seal/seal_tongue.png");

    public RenderSeal(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSeal(), 0.45F);
        this.addLayer(new LayerSealItem(this));
        this.addLayer(new SealTearsLayer(this));
    }

    protected boolean shouldShowName(EntitySeal seal, double distanceToCameraSq) {
        return super.shouldShowName(seal, distanceToCameraSq) || seal.isTearsEasterEgg();
    }

    public Identifier getTextureLocation(EntitySeal entity) {
        if(entity.isArctic()){
            return entity.isBaby() ? TEXTURE_ARCTIC_BABY : entity.getVariant() == 1 ? TEXTURE_ARCTIC_1 : TEXTURE_ARCTIC_0;
        }
        return entity.getVariant() == 1 ? TEXTURE_BROWN_1 : TEXTURE_BROWN_0;
    }

    @Override
    protected void submitNameDisplay(CitadelMobRenderer.State<EntitySeal> state, PoseStack poseStack, SubmitNodeCollector bufferSrc, CameraRenderState camera) {
        EntitySeal seal = state.entity();
        Component text = state.nameTag;
        if(seal.isTearsEasterEgg()){
            double d0 = this.entityRenderDispatcher.distanceToSqr(seal);
            if (d0 < 4096 && text != null) { // 64 blocks squared
                if (NeoForge.EVENT_BUS.post(new RenderNameTagEvent.DoRender(state, text, this, poseStack, bufferSrc, camera, state.partialTick)).isCanceled()) {
                    return;
                }
                boolean flag = !seal.isDiscrete();
                float f = seal.getBbHeight() + 0.5F;
                String[] split = text.getString(512).split(" ");
                StringBuilder recombined = new StringBuilder();
                List<String> strings = new ArrayList<>();
                for(int wordIndex = 0; wordIndex < split.length; wordIndex++){
                    recombined.append(split[wordIndex]).append(" ");
                    if(recombined.length() > 15 || wordIndex == split.length - 1){
                        strings.add(recombined.toString());
                        recombined = new StringBuilder();
                    }
                }
                int i = 10 - 10 * strings.size();

                poseStack.pushPose();
                poseStack.translate(0.0D, (double)f, 0.0D);
                poseStack.rotate(camera.orientation);
                poseStack.scale(-0.025F, -0.025F, 0.025F);
                float f1 = 1F;//Minecraft.getInstance().options.getBackgroundOpacity(1.25F);
                int j = 0XFFFFFFFF;
                Font font = this.getFont();
                String widest = "";
                for(String print : strings) {
                    if(font.width(widest) < font.width(print)){
                        widest = print;
                    }
                }
                float widestCenter = (float)(-font.width(widest) / 2);
                for(String print : strings){
                    float f2 = (float)(-font.width(print) / 2);
                    poseStack.translate(0.0D, 0.0D, 0.1D);
                    bufferSrc.submitText(poseStack, widestCenter, (float)i, Component.literal(widest).getVisualOrderText(), false, Font.DisplayMode.NORMAL, 240, j, j, 0);
                    poseStack.translate(0.0D, 0.0D, -0.1D);
                    bufferSrc.submitText(poseStack, f2, (float)i, Component.literal(print).getVisualOrderText(), false, Font.DisplayMode.NORMAL, 240, 1, j, 0);
                    bufferSrc.submitText(poseStack, f2, (float)i, Component.literal(print).getVisualOrderText(), false, Font.DisplayMode.NORMAL, 240, 0, j, 0);
                    i += 10;
                }

                poseStack.popPose();
            }
        }else{
            super.submitNameDisplay(state, poseStack, bufferSrc, camera);
        }
    }

    static class SealTearsLayer extends RenderLayer<CitadelMobRenderer.State<EntitySeal>, ModelSeal> {

        public SealTearsLayer(RenderSeal p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntitySeal> state, float netHeadYaw, float headPitch) {
            EntitySeal entitylivingbaseIn = state.entity();
            if(entitylivingbaseIn.isTearsEasterEgg()){
                VertexConsumer lead = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_TEARS));
                this.getParentModel().renderToBuffer(matrixStackIn, lead, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0), -1);
            }
        }
    }
}
