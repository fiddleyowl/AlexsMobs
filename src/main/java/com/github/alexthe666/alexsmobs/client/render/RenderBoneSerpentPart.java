package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelBoneSerpentBody;
import com.github.alexthe666.alexsmobs.client.model.ModelBoneSerpentTail;
import com.github.alexthe666.alexsmobs.entity.EntityBoneSerpentPart;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;

public class RenderBoneSerpentPart extends LivingEntityRenderer<EntityBoneSerpentPart, CitadelMobRenderer.State<EntityBoneSerpentPart>, AdvancedEntityModel<EntityBoneSerpentPart>> {
    private static final Identifier TEXTURE_BODY = Identifier.parse("alexsmobs:textures/entity/bone_serpent_mid.png");
    private static final Identifier TEXTURE_TAIL = Identifier.parse("alexsmobs:textures/entity/bone_serpent_tail.png");
    private final ModelBoneSerpentBody bodyModel = new ModelBoneSerpentBody();
    private final ModelBoneSerpentTail tailModel = new ModelBoneSerpentTail();

    public RenderBoneSerpentPart(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelBoneSerpentBody(), 0.3F);
    }

    @Override
    public CitadelMobRenderer.State<EntityBoneSerpentPart> createRenderState() {
        return new CitadelMobRenderer.State<>();
    }


    protected boolean shouldShowName(EntityBoneSerpentPart entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    protected void scale(CitadelMobRenderer.State<EntityBoneSerpentPart> state, PoseStack matrixStackIn) {
        EntityBoneSerpentPart entitylivingbaseIn = state.entity();
        this.model = entitylivingbaseIn.isTail() ? tailModel : bodyModel;
      //  matrixStackIn.scale(1.2F, 1.2F, 1.2F);
    }


    public Identifier getTextureLocation(CitadelMobRenderer.State<EntityBoneSerpentPart> state) {
        EntityBoneSerpentPart entity = state.entity();
        return entity.isTail() ? TEXTURE_TAIL : TEXTURE_BODY;
    }
}
