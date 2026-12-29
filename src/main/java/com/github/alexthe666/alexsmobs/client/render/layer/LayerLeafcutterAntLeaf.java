package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelLeafcutterAnt;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.OctopusColorRegistry;
import com.github.alexthe666.alexsmobs.client.render.RenderLeafcutterAnt;
import com.github.alexthe666.alexsmobs.entity.EntityLeafcutterAnt;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.FoliageColor;

public class LayerLeafcutterAntLeaf extends RenderLayer<CitadelMobRenderer.State<EntityLeafcutterAnt>, AdvancedEntityModel<EntityLeafcutterAnt>> {

    private static final Identifier TEXTURE_0 = Identifier
            .parse("alexsmobs:textures/entity/leafcutter_ant_leaf_0.png");
    private static final Identifier TEXTURE_1 = Identifier
            .parse("alexsmobs:textures/entity/leafcutter_ant_leaf_1.png");
    private static final Identifier TEXTURE_2 = Identifier
            .parse("alexsmobs:textures/entity/leafcutter_ant_leaf_2.png");

    public LayerLeafcutterAntLeaf(RenderLeafcutterAnt render) {
        super(render);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityLeafcutterAnt> state, float netHeadYaw, float headPitch) {
        EntityLeafcutterAnt entitylivingbaseIn = state.entity();
        if (entitylivingbaseIn.hasLeaf() && !entitylivingbaseIn.isQueen()
                && this.getParentModel() instanceof ModelLeafcutterAnt) {
            final int leafType = entitylivingbaseIn.getId() % 3;
            final Identifier res = switch (leafType) {
                case 2 -> TEXTURE_2;
                case 1 -> TEXTURE_1;
                default -> TEXTURE_0;
            };
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(res));
            int leafColor = FoliageColor.FOLIAGE_DEFAULT;
            if (entitylivingbaseIn.getHarvestedPos() != null && entitylivingbaseIn.getHarvestedState() != null) {
                leafColor = OctopusColorRegistry.getBlockColor(entitylivingbaseIn.getHarvestedState());
            }
            final float f = (float) (leafColor >> 16 & 255) / 255.0F;
            final float f1 = (float) (leafColor >> 8 & 255) / 255.0F;
            final float f2 = (float) (leafColor & 255) / 255.0F;
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                    AMColorUtil.packColor(f, f1, f2, 1.0F));

        }
    }
}
