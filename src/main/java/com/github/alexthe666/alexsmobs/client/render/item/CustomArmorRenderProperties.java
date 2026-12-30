package com.github.alexthe666.alexsmobs.client.render.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.client.model.layered.*;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.citadel.client.model.CitadelArmorStandModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.IdentityHashMap;
import java.util.Map;

public class CustomArmorRenderProperties implements IClientItemExtensions {

    private static EntityModelSet models;
    private static final Map<Model<?>, CitadelArmorStandModel> standModels = new IdentityHashMap<>();

    public static ModelAMElytra ELYTRA_MODEL;
    public static ModelRoadrunnerBoots ROADRUNNER_BOOTS_MODEL;
    public static ModelMooseHeadgear MOOSE_HEADGEAR_MODEL;
    public static ModelFrontierCap FRONTIER_CAP_MODEL;
    public static ModelSpikedTurtleShell SPIKED_TURTLE_SHELL_MODEL;
    public static ModelFedora FEDORA_MODEL;
    public static ModelSombrero SOMBRERO_MODEL;
    public static ModelSombrero SOMBRERO_GOOFY_FASHION_MODEL;
    public static ModelFroststalkerHelmet FROSTSTALKER_HELMET_MODEL;
    public static ModelRockyChestplate ROCKY_CHESTPLATE_MODEL;
    public static ModelFlyingFishBoots FLYING_FISH_BOOTS_MODEL;
    public static ModelNoveltyHat NOVELTY_HAT_MODEL;
    public static ModelUnsettlingKimono UNSETTLING_KIMONO_MODEL;

    public static void initializeModels() {
        models = Minecraft.getInstance().getEntityModels();
        standModels.clear();
        ROADRUNNER_BOOTS_MODEL = new ModelRoadrunnerBoots(models.bakeLayer(AMModelLayers.ROADRUNNER_BOOTS));
        setPartVisibility(ROADRUNNER_BOOTS_MODEL, EquipmentSlot.FEET);
        MOOSE_HEADGEAR_MODEL = new ModelMooseHeadgear(models.bakeLayer(AMModelLayers.MOOSE_HEADGEAR));
        setPartVisibility(MOOSE_HEADGEAR_MODEL, EquipmentSlot.HEAD);
        FRONTIER_CAP_MODEL = new ModelFrontierCap(models.bakeLayer(AMModelLayers.FRONTIER_CAP));
        setPartVisibility(FRONTIER_CAP_MODEL, EquipmentSlot.HEAD);
        FEDORA_MODEL = new ModelFedora(models.bakeLayer(AMModelLayers.FEDORA));
        setPartVisibility(FEDORA_MODEL, EquipmentSlot.HEAD);
        SPIKED_TURTLE_SHELL_MODEL = new ModelSpikedTurtleShell(models.bakeLayer(AMModelLayers.SPIKED_TURTLE_SHELL));
        setPartVisibility(SPIKED_TURTLE_SHELL_MODEL, EquipmentSlot.HEAD);
        SOMBRERO_MODEL = new ModelSombrero(models.bakeLayer(AMModelLayers.SOMBRERO));
        setPartVisibility(SOMBRERO_MODEL, EquipmentSlot.HEAD);
        SOMBRERO_GOOFY_FASHION_MODEL = new ModelSombrero(models.bakeLayer(AMModelLayers.SOMBRERO_GOOFY_FASHION));
        setPartVisibility(SOMBRERO_GOOFY_FASHION_MODEL, EquipmentSlot.HEAD);
        FROSTSTALKER_HELMET_MODEL = new ModelFroststalkerHelmet(models.bakeLayer(AMModelLayers.FROSTSTALKER_HELMET));
        setPartVisibility(FROSTSTALKER_HELMET_MODEL, EquipmentSlot.HEAD);
        ELYTRA_MODEL = new ModelAMElytra(models.bakeLayer(AMModelLayers.AM_ELYTRA));
        setPartVisibility(ELYTRA_MODEL, EquipmentSlot.CHEST);
        ROCKY_CHESTPLATE_MODEL = new ModelRockyChestplate(models.bakeLayer(AMModelLayers.ROCKY_CHESTPLATE));
        setPartVisibility(ROCKY_CHESTPLATE_MODEL, EquipmentSlot.CHEST);
        FLYING_FISH_BOOTS_MODEL = new ModelFlyingFishBoots(models.bakeLayer(AMModelLayers.FLYING_FISH_BOOTS));
        setPartVisibility(FLYING_FISH_BOOTS_MODEL, EquipmentSlot.FEET);
        NOVELTY_HAT_MODEL = new ModelNoveltyHat(models.bakeLayer(AMModelLayers.NOVELTY_HAT));
        setPartVisibility(NOVELTY_HAT_MODEL, EquipmentSlot.HEAD);
        UNSETTLING_KIMONO_MODEL = new ModelUnsettlingKimono(models.bakeLayer(AMModelLayers.UNSETTLING_KIMONO));
        setPartVisibility(UNSETTLING_KIMONO_MODEL, EquipmentSlot.CHEST);
    }

    private static void setPartVisibility(HumanoidModel<?> model, EquipmentSlot slot) {
        model.head.visible = model.hat.visible = slot == EquipmentSlot.HEAD;
        model.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
        model.leftArm.visible = model.rightArm.visible = slot == EquipmentSlot.CHEST;
        model.leftLeg.visible = model.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        standModels.put(model, new CitadelArmorStandModel(model));
    }

    @Override
    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier _default) {
        return layer.textureId().withPath(path -> "textures/armor/" + path + ".png");
    }

    @Override
    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model _default) {
        Model model = getArmorModel(itemStack, _default);
        return _default instanceof ArmorStandArmorModel && model != _default ? standModels.get(model) : model;
    }

    private Model getArmorModel(ItemStack itemStack, Model _default) {
        if(models != Minecraft.getInstance().getEntityModels()){
            initializeModels();
        }
        final var item = itemStack.getItem();
        if(item == AMItemRegistry.TARANTULA_HAWK_ELYTRA.get()){
            return ELYTRA_MODEL;
        }
        if(item == AMItemRegistry.ROADDRUNNER_BOOTS.get()){
            return ROADRUNNER_BOOTS_MODEL;
        }
        if(item == AMItemRegistry.MOOSE_HEADGEAR.get()){
            return MOOSE_HEADGEAR_MODEL;
        }
        if(item == AMItemRegistry.FRONTIER_CAP.get()){
            return FRONTIER_CAP_MODEL;
        }
        if(item == AMItemRegistry.FEDORA.get()){
            return FEDORA_MODEL;
        }
        if(item == AMItemRegistry.SPIKED_TURTLE_SHELL.get()){
            return SPIKED_TURTLE_SHELL_MODEL;
        }
        if(item == AMItemRegistry.SOMBRERO.get()){
            return AlexsMobs.isAprilFools() ? SOMBRERO_GOOFY_FASHION_MODEL : SOMBRERO_MODEL;
        }
        if(item == AMItemRegistry.FROSTSTALKER_HELMET.get()){
            return FROSTSTALKER_HELMET_MODEL;
        }
        if(item == AMItemRegistry.ROCKY_CHESTPLATE.get()){
            return ROCKY_CHESTPLATE_MODEL;
        }
        if(item == AMItemRegistry.FLYING_FISH_BOOTS.get()){
            return FLYING_FISH_BOOTS_MODEL;
        }
        if(item == AMItemRegistry.NOVELTY_HAT.get()){
            return NOVELTY_HAT_MODEL;
        }
        if(item == AMItemRegistry.UNSETTLING_KIMONO.get()){
            return UNSETTLING_KIMONO_MODEL;
        }
        return _default;
    }
}
