package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelUnderminerDwarf;
import com.github.alexthe666.alexsmobs.client.render.RenderUnderminer;
import com.github.alexthe666.alexsmobs.entity.EntityUnderminer;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.github.alexthe666.citadel.client.gui.GuiBasicBook;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LayerUnderminerItem extends RenderLayer<HumanoidRenderState, EntityModel<? super HumanoidRenderState>> {

    public LayerUnderminerItem(RenderUnderminer render) {
        super(render);
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, HumanoidRenderState state, float netHeadYaw, float headPitch) {
        EntityUnderminer entitylivingbaseIn = (EntityUnderminer) state.getRenderData(EventLivingRenderer.ENTITY);
        if(!entitylivingbaseIn.isFullyHidden()){
            ItemStack itemstack = entitylivingbaseIn.getItemBySlot(EquipmentSlot.MAINHAND);
            if(RenderUnderminer.renderWithPickaxe || Boolean.TRUE.equals(state.getRenderData(GuiBasicBook.BOOK_PREVIEW))){
                itemstack = new ItemStack(AMItemRegistry.GHOSTLY_PICKAXE.get());
            }
            matrixStackIn.pushPose();
            matrixStackIn.pushPose();
            float f = entitylivingbaseIn.getMainArm() == HumanoidArm.LEFT ? 0.1F : -0.1F;
            float f1 = entitylivingbaseIn.isDwarf() ? 0.5F : 0.45F;
            if(entitylivingbaseIn.isDwarf()){
                matrixStackIn.translate(0F,  1F, 0F);
                f *= 0.3F;
            }else{
                matrixStackIn.translate(0F,  0.2F, 0);
            }
            translateToHand(state, entitylivingbaseIn.getMainArm(), matrixStackIn);
            matrixStackIn.translate(f,  f1,  -0.15F);

            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90));
            matrixStackIn.rotate(Axis.YP.rotationDegrees(180));
            CitadelMobRenderer.submitItem(entitylivingbaseIn, itemstack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, matrixStackIn, bufferIn, packedLightIn);
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    protected void translateToHand(HumanoidRenderState state, HumanoidArm arm, PoseStack matrixStack) {
        if(getParentModel() instanceof ModelUnderminerDwarf){
            ((ModelUnderminerDwarf)getParentModel()).translateToHand(arm, matrixStack);
        }else if(getParentModel() instanceof ArmedModel){
            ((ArmedModel)getParentModel()).translateToHand(state, arm, matrixStack);
        }
    }
}
