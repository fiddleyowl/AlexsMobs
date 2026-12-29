package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelMimicube;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.RenderMimicube;
import com.github.alexthe666.alexsmobs.entity.EntityMimicube;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.ClientHooks;


public class LayerMimicubeHelmet extends RenderLayer<CitadelMobRenderer.State<EntityMimicube>, ModelMimicube> {

    private final EquipmentAssetManager equipmentAssets;
    private final ArmorModelSet<HumanoidModel<HumanoidRenderState>> defaultBipedModels;
    private final RenderMimicube renderer;

    public LayerMimicubeHelmet(RenderMimicube render, EntityRendererProvider.Context renderManagerIn) {
        super(render);
        this.renderer = render;
        equipmentAssets = renderManagerIn.getEquipmentAssets();
        defaultBipedModels = ArmorModelSet.bake(ModelLayers.ARMOR_STAND_ARMOR, renderManagerIn.getModelSet(), HumanoidModel::new);
    }

    private Identifier getArmorResource(ItemStack stack, EquipmentSlot slot, int index) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot || equippable.assetId().isEmpty()) {
            return null;
        }
        EquipmentClientInfo.LayerType type = EquipmentClientInfo.LayerType.HUMANOID;
        List<EquipmentClientInfo.Layer> layers = equipmentAssets.get(equippable.assetId().get()).getLayers(type);
        if (index >= layers.size()) {
            return null;
        }
        EquipmentClientInfo.Layer layer = layers.get(index);
        return ClientHooks.getArmorTexture(stack, type, layer, layer.getTextureLocation(type));
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityMimicube> state, float netHeadYaw, float headPitch) {
        EntityMimicube cube = state.entity();
        float partialTicks = state.partialTick;
        matrixStackIn.pushPose();
        ItemStack itemstack = cube.getItemBySlot(EquipmentSlot.HEAD);
        float helmetSwap = Mth.lerp(partialTicks, cube.prevHelmetSwapProgress, cube.helmetSwapProgress) * 0.2F;
        Equippable equippable = itemstack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.assetId().isPresent()) {
            if (equippable.slot() == EquipmentSlot.HEAD) {
                HumanoidModel defaultBipedModel = defaultBipedModels.get(EquipmentSlot.HEAD);
                HumanoidModel a = getArmorModelHook(cube, itemstack, EquipmentSlot.HEAD, defaultBipedModel);
                boolean notAVanillaModel = a != defaultBipedModel;

                this.setModelSlotVisible(a, EquipmentSlot.HEAD);
                boolean flag = false;
                this.renderer.getModel().root.translateAndRotate(matrixStackIn);
                this.renderer.getModel().innerbody.translateAndRotate(matrixStackIn);
                matrixStackIn.translate(0, notAVanillaModel ? 0.25F : -0.75F, 0F);
                matrixStackIn.scale(1F + 0.3F * (1 - helmetSwap), 1F + 0.3F * (1 - helmetSwap),
                        1F + 0.3F * (1 - helmetSwap));
                boolean flag1 = itemstack.hasFoil();
                int clampedLight = helmetSwap > 0 ? (int) (-100 * helmetSwap) : packedLightIn;
                matrixStackIn.rotate(Axis.YP.rotationDegrees(360 * helmetSwap));
                DyedItemColor dyedColor = itemstack.get(DataComponents.DYED_COLOR);
                if (dyedColor != null) {
                    int i = dyedColor.rgb();
                    float f = (float) (i >> 16 & 255) / 255.0F;
                    float f1 = (float) (i >> 8 & 255) / 255.0F;
                    float f2 = (float) (i & 255) / 255.0F;
                    renderArmor(cube, matrixStackIn, bufferIn, clampedLight, flag1, a, f, f1, f2,
                            getArmorResource(itemstack, EquipmentSlot.HEAD, 0), notAVanillaModel);
                    renderArmor(cube, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                            getArmorResource(itemstack, EquipmentSlot.HEAD, 1), notAVanillaModel);
                } else {
                    renderArmor(cube, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                            getArmorResource(itemstack, EquipmentSlot.HEAD, 0), notAVanillaModel);
                }

            }
        }
        matrixStackIn.popPose();
    }

    private void renderArmor(EntityMimicube entity, PoseStack matrixStackIn, SubmitNodeCollector bufferIn,
            int packedLightIn, boolean glintIn, HumanoidModel modelIn, float red, float green, float blue,
            Identifier armorResource, boolean notAVanillaModel) {
        if (armorResource == null) {
            return;
        }
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, glintIn ? RenderTypes.armorCutoutNoCullGlint(armorResource) : RenderTypes.armorCutoutNoCull(armorResource));
        if (notAVanillaModel) {
            modelIn.body.y = 0;
            modelIn.head.setPos(0.0F, 1.0F, 0.0F);
            modelIn.hat.y = 0;
            modelIn.head.xRot = renderer.getModel().body.rotateAngleX;
            modelIn.head.yRot = renderer.getModel().body.rotateAngleY;
            modelIn.head.zRot = renderer.getModel().body.rotateAngleZ;
            modelIn.head.x = renderer.getModel().body.rotationPointX;
            modelIn.head.y = renderer.getModel().body.rotationPointY;
            modelIn.head.z = renderer.getModel().body.rotationPointZ;
            modelIn.hat.loadPose(modelIn.head.storePose());
            modelIn.body.loadPose(modelIn.head.storePose());
        }
        modelIn.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY,
                AMColorUtil.packColor(red, green, blue, 1.0F));
    }

    protected void setModelSlotVisible(HumanoidModel p_188359_1_, EquipmentSlot slotIn) {
        this.setModelVisible(p_188359_1_);
        switch (slotIn) {
            case HEAD:
                p_188359_1_.head.visible = true;
                p_188359_1_.hat.visible = true;
                break;
            case CHEST:
                p_188359_1_.body.visible = true;
                p_188359_1_.rightArm.visible = true;
                p_188359_1_.leftArm.visible = true;
                break;
            case LEGS:
                p_188359_1_.body.visible = true;
                p_188359_1_.rightLeg.visible = true;
                p_188359_1_.leftLeg.visible = true;
                break;
            case FEET:
                p_188359_1_.rightLeg.visible = true;
                p_188359_1_.leftLeg.visible = true;
        }
    }

    protected void setModelVisible(HumanoidModel model) {
        model.head.visible = model.hat.visible = model.body.visible = false;
        model.leftArm.visible = model.rightArm.visible = false;
        model.leftLeg.visible = model.rightLeg.visible = false;

    }

    protected HumanoidModel<?> getArmorModelHook(LivingEntity entity, ItemStack itemStack, EquipmentSlot slot,
            HumanoidModel model) {
        return model;
    }
}
