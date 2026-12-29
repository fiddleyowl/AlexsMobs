package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.model.ModelKangaroo;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.RenderKangaroo;
import com.github.alexthe666.alexsmobs.entity.EntityKangaroo;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Quaternionf;


public class LayerKangarooArmor extends RenderLayer<CitadelMobRenderer.State<EntityKangaroo>, ModelKangaroo> {

    private final EquipmentAssetManager equipmentAssets;
    private final ArmorModelSet<HumanoidModel<HumanoidRenderState>> defaultBipedModels;
    private final RenderKangaroo renderer;

    public LayerKangarooArmor(RenderKangaroo render, EntityRendererProvider.Context context) {
        super(render);
        equipmentAssets = context.getEquipmentAssets();
        defaultBipedModels = ArmorModelSet.bake(ModelLayers.ARMOR_STAND_ARMOR, context.getModelSet(), HumanoidModel::new);
        this.renderer = render;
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

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<EntityKangaroo> state, float netHeadYaw, float headPitch) {
        EntityKangaroo roo = state.entity();
        float partialTicks = state.partialTick;
        matrixStackIn.pushPose();
        if (roo.isRoger()) {
            ItemStack haloStack = new ItemStack(AMItemRegistry.HALO.get());
            matrixStackIn.pushPose();
            translateToHead(matrixStackIn);
            float f = 0.1F * (float) Math.sin((roo.tickCount + partialTicks) * 0.1F) + (roo.isBaby() ? 0.2F : 0F);
            matrixStackIn.translate(0.0F, -0.75F - f, -0.2F);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(90F));
            matrixStackIn.scale(1.3F, 1.3F, 1.3F);
            CitadelMobRenderer.submitItem(roo, haloStack, ItemDisplayContext.GROUND, matrixStackIn, bufferIn, packedLightIn);
            matrixStackIn.popPose();
        }
        if (!roo.isBaby()) {
            {
                matrixStackIn.pushPose();
                ItemStack itemstack = roo.getItemBySlot(EquipmentSlot.HEAD);
                Equippable equippable = itemstack.get(DataComponents.EQUIPPABLE);
                if (equippable != null && equippable.assetId().isPresent()) {
                    if (itemstack.canEquip(EquipmentSlot.HEAD, roo)) {
                        HumanoidModel defaultBipedModel = defaultBipedModels.get(EquipmentSlot.HEAD);
                        HumanoidModel a = getArmorModelHook(roo, itemstack, EquipmentSlot.HEAD, defaultBipedModel);
                        final boolean notAVanillaModel = a != defaultBipedModel;
                        this.setModelSlotVisible(a, EquipmentSlot.HEAD);
                        translateToHead(matrixStackIn);
                        matrixStackIn.translate(0, 0.015F, -0.05F);
                        if (itemstack.getItem() == AMItemRegistry.FEDORA.get()) {
                            matrixStackIn.translate(0, 0.05F, 0F);

                        }
                        matrixStackIn.scale(0.7F, 0.7F, 0.7F);
                        final boolean flag1 = itemstack.hasFoil();
                        int clampedLight = packedLightIn;
                        DyedItemColor dyedColor = itemstack.get(DataComponents.DYED_COLOR);
                        if (dyedColor != null) {
                            final int i = dyedColor.rgb();
                            final float f = (float) (i >> 16 & 255) / 255.0F;
                            final float f1 = (float) (i >> 8 & 255) / 255.0F;
                            final float f2 = (float) (i & 255) / 255.0F;
                            renderHelmet(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, f, f1, f2,
                                    getArmorResource(itemstack, EquipmentSlot.HEAD, 0), notAVanillaModel);
                            renderHelmet(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                                    getArmorResource(itemstack, EquipmentSlot.HEAD, 1), notAVanillaModel);
                        } else {
                            renderHelmet(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                                    getArmorResource(itemstack, EquipmentSlot.HEAD, 0), notAVanillaModel);
                        }
                    }
                } else {
                    translateToHead(matrixStackIn);
                    matrixStackIn.translate(0, -0.2, -0.1F);
                    matrixStackIn.rotate((new Quaternionf()).rotateX(Mth.PI));
                    matrixStackIn.rotate((new Quaternionf()).rotateY(Mth.PI));
                    matrixStackIn.scale(1.0F, 1.0F, 1.0F);
                    ItemStackRenderState item = new ItemStackRenderState();
                    Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, itemstack, ItemDisplayContext.FIXED, roo.level(), null, 0);
                    item.submit(matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                matrixStackIn.popPose();
            }
            {
                matrixStackIn.pushPose();
                ItemStack itemstack = roo.getItemBySlot(EquipmentSlot.CHEST);
                Equippable equippable = itemstack.get(DataComponents.EQUIPPABLE);
                if (equippable != null && equippable.assetId().isPresent()) {
                    if (equippable.slot() == EquipmentSlot.CHEST) {
                        HumanoidModel defaultBipedModel = defaultBipedModels.get(EquipmentSlot.CHEST);
                        HumanoidModel a = getArmorModelHook(roo, itemstack, EquipmentSlot.CHEST, defaultBipedModel);
                        boolean notAVanillaModel = a != defaultBipedModel;
                        this.setModelSlotVisible(a, EquipmentSlot.CHEST);
                        translateToChest(matrixStackIn);
                        matrixStackIn.translate(0, 0.25F, 0F);
                        matrixStackIn.scale(1F, 1F, 1F);
                        boolean flag1 = itemstack.hasFoil();
                        int clampedLight = packedLightIn;
                        DyedItemColor chestDyedColor = itemstack.get(DataComponents.DYED_COLOR);
                        if (chestDyedColor != null) {
                            int i = chestDyedColor.rgb();
                            float f = (float) (i >> 16 & 255) / 255.0F;
                            float f1 = (float) (i >> 8 & 255) / 255.0F;
                            float f2 = (float) (i & 255) / 255.0F;
                            renderChestplate(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, f, f1, f2,
                                    getArmorResource(itemstack, EquipmentSlot.CHEST, 0), notAVanillaModel);
                            renderChestplate(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                                    getArmorResource(itemstack, EquipmentSlot.CHEST, 1), notAVanillaModel);
                        } else {
                            renderChestplate(roo, matrixStackIn, bufferIn, clampedLight, flag1, a, 1.0F, 1.0F, 1.0F,
                                    getArmorResource(itemstack, EquipmentSlot.CHEST, 0), notAVanillaModel);
                        }

                    }
                }
                matrixStackIn.popPose();
            }
        }
        matrixStackIn.popPose();

    }

    private void translateToHead(PoseStack matrixStackIn) {
        translateToChest(matrixStackIn);
        this.renderer.getModel().neck.translateAndRotate(matrixStackIn);
        this.renderer.getModel().head.translateAndRotate(matrixStackIn);
    }

    private void translateToChest(PoseStack matrixStackIn) {
        this.renderer.getModel().root.translateAndRotate(matrixStackIn);
        this.renderer.getModel().body.translateAndRotate(matrixStackIn);
        this.renderer.getModel().chest.translateAndRotate(matrixStackIn);
    }

    private void renderChestplate(EntityKangaroo entity, PoseStack matrixStackIn, SubmitNodeCollector bufferIn,
            int packedLightIn, boolean glintIn, HumanoidModel modelIn, float red, float green, float blue,
            Identifier armorResource, boolean notAVanillaModel) {
        if (armorResource == null) {
            return;
        }
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, glintIn ? RenderTypes.armorCutoutNoCullGlint(armorResource) : RenderTypes.armorCutoutNoCull(armorResource));
        float sitProgress = entity.prevSitProgress + (entity.sitProgress - entity.prevSitProgress)
                * Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        modelIn.body.xRot = 90 * 0.017453292F;
        modelIn.body.yRot = 0;
        modelIn.body.zRot = 0;
        modelIn.body.x = 0;
        modelIn.body.y = 0.25F;
        modelIn.body.z = -7.6F;
        modelIn.rightArm.x = renderer.getModel().arm_right.rotationPointX;
        modelIn.rightArm.y = renderer.getModel().arm_right.rotationPointY;
        modelIn.rightArm.z = renderer.getModel().arm_right.rotationPointZ;
        modelIn.rightArm.xRot = renderer.getModel().arm_right.rotateAngleX;
        modelIn.rightArm.yRot = renderer.getModel().arm_right.rotateAngleY;
        modelIn.rightArm.zRot = renderer.getModel().arm_right.rotateAngleZ;
        modelIn.leftArm.x = renderer.getModel().arm_left.rotationPointX;
        modelIn.leftArm.y = renderer.getModel().arm_left.rotationPointY;
        modelIn.leftArm.z = renderer.getModel().arm_left.rotationPointZ;
        modelIn.leftArm.xRot = renderer.getModel().arm_left.rotateAngleX;
        modelIn.leftArm.yRot = renderer.getModel().arm_left.rotateAngleY;
        modelIn.leftArm.zRot = renderer.getModel().arm_left.rotateAngleZ;
        modelIn.leftArm.y = renderer.getModel().arm_left.rotationPointY - 4 + (sitProgress * 0.25F);
        modelIn.rightArm.y = renderer.getModel().arm_right.rotationPointY - 4 + (sitProgress * 0.25F);
        modelIn.leftArm.z = renderer.getModel().arm_left.rotationPointZ - 0.5F;
        modelIn.rightArm.z = renderer.getModel().arm_right.rotationPointZ - 0.5F;
        modelIn.body.visible = false;
        modelIn.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY,
                AMColorUtil.packColor(red, green, blue, 1.0F));
        modelIn.body.visible = true;
        modelIn.rightArm.visible = false;
        modelIn.leftArm.visible = false;
        matrixStackIn.pushPose();
        matrixStackIn.scale(1.1F, 1.65F, 1.1F);
        modelIn.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY,
                AMColorUtil.packColor(red, green, blue, 1.0F));
        matrixStackIn.popPose();
        modelIn.rightArm.visible = true;
        modelIn.leftArm.visible = true;

    }

    private void renderHelmet(EntityKangaroo entity, PoseStack matrixStackIn, SubmitNodeCollector bufferIn,
            int packedLightIn, boolean glintIn, HumanoidModel modelIn, float red, float green, float blue,
            Identifier armorResource, boolean notAVanillaModel) {
        if (armorResource == null) {
            return;
        }
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, glintIn ? RenderTypes.armorCutoutNoCullGlint(armorResource) : RenderTypes.armorCutoutNoCull(armorResource));
        modelIn.head.xRot = 0F;
        modelIn.head.yRot = 0F;
        modelIn.head.zRot = 0F;
        modelIn.hat.xRot = 0F;
        modelIn.hat.yRot = 0F;
        modelIn.hat.zRot = 0F;
        modelIn.head.x = 0F;
        modelIn.head.y = 0F;
        modelIn.head.z = 0F;
        modelIn.hat.x = 0F;
        modelIn.hat.y = 0F;
        modelIn.hat.z = 0F;
        modelIn.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY,
                AMColorUtil.packColor(red, green, blue, 1.0F));

    }

    protected void setModelSlotVisible(HumanoidModel p_188359_1_, EquipmentSlot slotIn) {
        this.setModelVisible(p_188359_1_);
        switch (slotIn) {
            case HEAD -> {
                p_188359_1_.head.visible = true;
                p_188359_1_.hat.visible = true;
            }
            case CHEST -> {
                p_188359_1_.body.visible = true;
                p_188359_1_.rightArm.visible = true;
                p_188359_1_.leftArm.visible = true;
            }
            case LEGS -> {
                p_188359_1_.body.visible = true;
                p_188359_1_.rightLeg.visible = true;
                p_188359_1_.leftLeg.visible = true;
            }
            case FEET -> {
                p_188359_1_.rightLeg.visible = true;
                p_188359_1_.leftLeg.visible = true;
            }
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
