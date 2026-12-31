package com.github.alexthe666.alexsmobs.client.event;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.ClientProxy;
import com.github.alexthe666.alexsmobs.client.model.ModelRockyChestplateRolling;
import com.github.alexthe666.alexsmobs.client.model.ModelWanderingVillagerRider;
import com.github.alexthe666.alexsmobs.client.model.layered.AMModelLayers;
import com.github.alexthe666.alexsmobs.client.render.AMItemstackRenderer;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.LavaVisionFluidRenderer;
import com.github.alexthe666.alexsmobs.client.render.RenderVineLasso;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.effect.EffectClinging;
import com.github.alexthe666.alexsmobs.effect.EffectFear;
import com.github.alexthe666.alexsmobs.effect.EffectOiled;
import com.github.alexthe666.alexsmobs.effect.EffectPowerDown;
import com.github.alexthe666.alexsmobs.effect.EffectSunbird;
import com.github.alexthe666.alexsmobs.entity.EntityBaldEagle;
import com.github.alexthe666.alexsmobs.entity.EntityBlueJay;
import com.github.alexthe666.alexsmobs.entity.EntityElephant;
import com.github.alexthe666.alexsmobs.entity.IFalconry;
import com.github.alexthe666.alexsmobs.entity.util.Maths;
import com.github.alexthe666.alexsmobs.entity.util.RockyChestplateUtil;
import com.github.alexthe666.alexsmobs.entity.util.VineLassoUtil;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.message.MessageUpdateEagleControls;
import com.github.alexthe666.alexsmobs.misc.AMTagRegistry;
import com.github.alexthe666.citadel.client.event.EventGetOutlineColor;
import com.github.alexthe666.citadel.client.event.EventGetStarBrightness;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.github.alexthe666.citadel.client.event.EventPosePlayerHand;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;

public class ClientEvents {

    private static final Identifier ROCKY_CHESTPLATE_TEXTURE = Identifier.fromNamespaceAndPath("alexsmobs",
            "textures/armor/rocky_chestplate.png");
    private static final ModelRockyChestplateRolling ROCKY_CHESTPLATE_MODEL = new ModelRockyChestplateRolling();

    private boolean previousLavaVision = false;
    private static final ContextKey<Integer> POSE_DEPTH = new ContextKey<>(AlexsMobs.prefix("pose_depth"));
    public long lastStaticTick = -1;
    public static int renderStaticScreenFor = 0;

    @SubscribeEvent
    public void onOutlineEntityColor(EventGetOutlineColor event) {
        if (event.getEntityIn() instanceof Enemy && AlexsMobs.PROXY.getSingingBlueJayId() != -1) {
            Entity entity = event.getEntityIn().level().getEntity(AlexsMobs.PROXY.getSingingBlueJayId());
            if (entity instanceof EntityBlueJay jay && jay.isAlive() && jay.isMakingMonstersBlue()) {
                event.setColor(0X4B95FE);
                // Event allowed by default;
            }
        }
        if (event.getEntityIn() instanceof ItemEntity
                && ((ItemEntity) event.getEntityIn()).getItem().is(AMTagRegistry.VOID_WORM_DROPS)) {
            int fromColor = 0;
            int toColor = 0X21E5FF;
            float startR = (float) (fromColor >> 16 & 255) / 255.0F;
            float startG = (float) (fromColor >> 8 & 255) / 255.0F;
            float startB = (float) (fromColor & 255) / 255.0F;
            float endR = (float) (toColor >> 16 & 255) / 255.0F;
            float endG = (float) (toColor >> 8 & 255) / 255.0F;
            float endB = (float) (toColor & 255) / 255.0F;
            float f = (float) (Math.cos(0.4F * (event.getEntityIn().tickCount
                    + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false))) + 1.0F) * 0.5F;
            float r = (endR - startR) * f + startR;
            float g = (endG - startG) * f + startG;
            float b = (endB - startB) * f + startB;
            int j = ((((int) (r * 255)) & 0xFF) << 16) |
                    ((((int) (g * 255)) & 0xFF) << 8) |
                    ((((int) (b * 255)) & 0xFF) << 0);
            event.setColor(j);
            // Event allowed by default;
        }
    }

    @SubscribeEvent
    public void onGetStarBrightness(EventGetStarBrightness event) {
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.POWER_DOWN)) {
            event.setBrightness(0);
            // Event allowed by default;
        }
    }

    @SubscribeEvent
    public void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.POWER_DOWN)) {
            if (Minecraft.getInstance().player.getEffect(AMEffectRegistry.POWER_DOWN) != null) {
                event.setBlue(0);
                event.setRed(0);
                event.setGreen(0);
            }

        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onFogDensity(ViewportEvent.RenderFog event) {
        FogType fogType = event.getCamera().getFogType();
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.LAVA_VISION) && fogType == FogType.LAVA) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(50.0F);
            event.getFogData().skyEnd = 50.0F;
            event.getFogData().cloudEnd = 50.0F;
        }
        if (fogType == FogType.NONE) {
            MobEffectInstance instance = Minecraft.getInstance().player.getEffect(AMEffectRegistry.POWER_DOWN);
            if (instance != null) {
                float initEnd = Math.min(event.getFarPlaneDistance(), event.getFogData().renderDistanceEnd);
                float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                float f = instance.getBlendFactor(Minecraft.getInstance().player, partialTicks);
                if (!instance.isInfiniteDuration()) {
                    f = Math.min(f, (instance.getDuration() + partialTicks) * 0.05F);
                }
                event.setNearPlaneDistance(-8.0F);
                float f1 = 8.0F + (1 - f) * Math.max(0, initEnd - 8.0F);
                event.setFarPlaneDistance(f1);
                event.getFogData().skyEnd = f1;
                event.getFogData().cloudEnd = f1;
            }
        }
    }

    @SubscribeEvent
    public void onPreRenderEntity(RenderLivingEvent.Pre event) {
        LivingEntityRenderState state = event.getRenderState();
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity == null) {
            return;
        }
        if (RockyChestplateUtil.isRockyRolling(entity)) {
            event.setCanceled(true);
            event.getPoseStack().pushPose();
            float limbSwing = entity.walkAnimation.position()
                    - entity.walkAnimation.speed() * (1.0F - event.getPartialTick());
            float limbSwingAmount = entity.walkAnimation.speed(event.getPartialTick());
            float yRot = entity.yBodyRotO
                    + (entity.yBodyRot - entity.yBodyRotO) * event.getPartialTick();
            float roll = entity instanceof ClientAvatarEntity avatar
                    ? avatar.avatarState().getInterpolatedWalkDistance(event.getPartialTick()) : entity.moveDist;
            VertexConsumer vertexconsumer = GeometryBuffer.submit(event.getSubmitNodeCollector(),
                    entity.getItemBySlot(EquipmentSlot.CHEST).hasFoil() ? RenderTypes.armorCutoutNoCullGlint(ROCKY_CHESTPLATE_TEXTURE)
                            : RenderTypes.armorCutoutNoCull(ROCKY_CHESTPLATE_TEXTURE));
            event.getPoseStack().translate(0.0D,
                    entity.getBbHeight() - entity.getBbHeight() * 0.5F, 0.0D);
            event.getPoseStack().rotate(Axis.YN.rotationDegrees(180F + yRot));
            event.getPoseStack().rotate(Axis.ZP.rotationDegrees(180.0F));
            event.getPoseStack().rotate(Axis.XP.rotationDegrees(100F * roll));
            ROCKY_CHESTPLATE_MODEL.setupAnim(entity, limbSwing, limbSwingAmount,
                    entity.tickCount + event.getPartialTick(), 0, 0);
            ROCKY_CHESTPLATE_MODEL.renderToBuffer(event.getPoseStack(), vertexconsumer, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1);
            event.getPoseStack().popPose();
            NeoForge.EVENT_BUS
                    .post(new RenderLivingEvent.Post(state, event.getRenderer(), event.getPartialTick(),
                            event.getPoseStack(), event.getSubmitNodeCollector()));
            return;
        }
        if (entity instanceof WanderingTrader
                && entity.getType() == EntityTypes.WANDERING_TRADER) {
            if (entity.getVehicle() instanceof EntityElephant) {
                // Swap model to sitting villager when riding elephant
                // Uses Access Transformer to access protected 'model' field in LivingEntityRenderer
                LivingEntityRenderer livingRenderer = event.getRenderer();
                if (!(livingRenderer.model instanceof ModelWanderingVillagerRider)) {
                    livingRenderer.model = new ModelWanderingVillagerRider(
                            Minecraft.getInstance().getEntityModels().bakeLayer(AMModelLayers.SITTING_WANDERING_VILLAGER));
                }
            }
        }
        int poseDepth = 0;
        if (entity.hasEffect(AMEffectRegistry.CLINGING)
                && entity.getEyeHeight() < entity.getBbHeight() * 0.45F
                || entity.hasEffect(AMEffectRegistry.DEBILITATING_STING)
                        && entity.is(net.minecraft.tags.EntityTypeTags.ARTHROPOD)
                        && entity.getBbWidth() > entity.getBbHeight()) {
            event.getPoseStack().pushPose();
            poseDepth++;
            event.getPoseStack().translate(0.0D, entity.getBbHeight() + 0.1F, 0.0D);
            event.getPoseStack().rotate(Axis.ZP.rotationDegrees(180.0F));
            state.bodyRot = -state.bodyRot;
            state.yRot = -state.yRot;
        }
        if (entity.hasEffect(AMEffectRegistry.ENDER_FLU)) {
            event.getPoseStack().pushPose();
            poseDepth++;
            event.getPoseStack().rotate(Axis.YP.rotationDegrees(
                    (float) (Math.cos((double) entity.tickCount * 7F) * Math.PI * (double) 1.2F)));
            float vibrate = 0.05F;
            event.getPoseStack().translate((entity.getRandom().nextFloat() - 0.5F) * vibrate,
                    (entity.getRandom().nextFloat() - 0.5F) * vibrate,
                    (entity.getRandom().nextFloat() - 0.5F) * vibrate);
        }
        if (poseDepth != 0) {
            state.setRenderData(POSE_DEPTH, poseDepth);
        }
    }

    @SubscribeEvent
    public void onPostRenderEntity(RenderLivingEvent.Post event) {
        LivingEntityRenderState state = event.getRenderState();
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity == null) {
            return;
        }
        if (RockyChestplateUtil.isRockyRolling(entity)) {
            return;
        }
        Integer poseDepth = state.getRenderData(POSE_DEPTH);
        if (poseDepth != null) {
            for (int i = 0; i < poseDepth; i++) {
                event.getPoseStack().popPose();
            }
            state.setRenderData(POSE_DEPTH, null);
        }
        if (VineLassoUtil.hasLassoData(entity) && !(entity instanceof Player)) {
            Entity lassoedOwner = VineLassoUtil.getLassoedTo(entity);
            if (lassoedOwner instanceof LivingEntity && lassoedOwner != entity) {
                double d0 = Mth.lerp(event.getPartialTick(), entity.xOld, entity.getX());
                double d1 = Mth.lerp(event.getPartialTick(), entity.yOld, entity.getY());
                double d2 = Mth.lerp(event.getPartialTick(), entity.zOld, entity.getZ());
                event.getPoseStack().pushPose();
                event.getPoseStack().translate(-d0, -d1, -d2);
                RenderVineLasso.renderVine(entity, event.getPartialTick(), event.getPoseStack(),
                        event.getSubmitNodeCollector(), (LivingEntity) lassoedOwner,
                        ((LivingEntity) lassoedOwner).getMainArm() == HumanoidArm.LEFT, 0.1F);
                event.getPoseStack().popPose();
            }
        }
    }

    @SubscribeEvent
    public void onPoseHand(EventPosePlayerHand event) {
        LivingEntity player = (LivingEntity) event.getEntityIn();
        float f = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean leftHand = false;
        boolean usingLasso = player.isUsingItem() && player.getUseItem().is(AMItemRegistry.VINE_LASSO.get());
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == AMItemRegistry.VINE_LASSO.get()) {
            leftHand = player.getMainArm() == HumanoidArm.LEFT;
        } else if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() == AMItemRegistry.VINE_LASSO.get()) {
            leftHand = player.getMainArm() != HumanoidArm.LEFT;
        }
        if (leftHand && event.isLeftHand() && usingLasso) {
            // float swing = (float) Math.sin(player.tickCount + f) * 0.5F;
            // Event allowed by default;
            event.getModel().leftArm.xRot = Maths.rad(-120F) + Mth.sin(player.tickCount + f) * 0.5F;
            event.getModel().leftArm.yRot = Maths.rad(-20F) + Mth.cos(player.tickCount + f) * 0.5F;
        }
        if (!leftHand && !event.isLeftHand() && usingLasso) {
            // Event allowed by default;
            event.getModel().rightArm.xRot = Maths.rad(-120F) + Mth.sin(player.tickCount + f) * 0.5F;
            event.getModel().rightArm.yRot = Maths.rad(20F) - Mth.cos(player.tickCount + f) * 0.5F;
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof IFalconry) {
            event.setCanceled(true);
        }
        if (!Minecraft.getInstance().player.getPassengers().isEmpty() && event.getHand() == InteractionHand.MAIN_HAND) {
            Player player = Minecraft.getInstance().player;
            boolean leftHand = false;
            if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == AMItemRegistry.FALCONRY_GLOVE.get()) {
                leftHand = player.getMainArm() == HumanoidArm.LEFT;
            } else if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() == AMItemRegistry.FALCONRY_GLOVE
                    .get()) {
                leftHand = player.getMainArm() != HumanoidArm.LEFT;
            }
            for (Entity entity : player.getPassengers()) {
                if (entity instanceof IFalconry falconry) {
                    float yaw = player.yBodyRotO + (player.yBodyRot - player.yBodyRotO) * event.getPartialTick();
                    ClientProxy.currentUnrenderedEntities.remove(entity.getUUID());
                    PoseStack matrixStackIn = event.getPoseStack();
                    matrixStackIn.pushPose();
                    matrixStackIn.scale(0.5F, 0.5F, 0.5F);
                    matrixStackIn.translate(leftHand ? -falconry.getHandOffset() : falconry.getHandOffset(), -0.6F,
                            -1F);
                    matrixStackIn.rotate(Axis.YP.rotationDegrees(yaw));
                    if (leftHand) {
                        matrixStackIn.rotate(Axis.YP.rotationDegrees(90));
                    } else {
                        matrixStackIn.rotate(Axis.YN.rotationDegrees(90));
                    }
                    renderEntity(entity, 0, 0, 0, 0, event.getPartialTick(), matrixStackIn,
                            event.getSubmitNodeCollector(), event.getPackedLight());
                    matrixStackIn.popPose();
                    ClientProxy.currentUnrenderedEntities.add(entity.getUUID());
                }
            }
        }
    }

    public <E extends Entity> void renderEntity(E entityIn, double x, double y, double z, float yaw, float partialTicks,
            PoseStack matrixStack, SubmitNodeCollector bufferIn, int packedLight) {
        EntityRenderer<? super E, ?> render = null;
        EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            render = manager.getRenderer(entityIn);

            if (render != null) {
                try {
                    CitadelEntityRenderer.submitPassenger(render, entityIn, yaw, partialTicks, matrixStack, bufferIn, packedLight);
                } catch (Throwable throwable1) {
                    throw new ReportedException(CrashReport.forThrowable(throwable1, "Rendering entity in world"));
                }
            }
        } catch (Throwable throwable3) {
            CrashReport crashreport = CrashReport.forThrowable(throwable3, "Rendering entity in world");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
            entityIn.fillCrashReportCategory(crashreportcategory);
            CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
            crashreportcategory1.setDetail("Assigned renderer", render);
            crashreportcategory1.setDetail("Rotation", Float.valueOf(yaw));
            crashreportcategory1.setDetail("Delta", Float.valueOf(partialTicks));
            throw new ReportedException(crashreport);
        }
    }

    @SubscribeEvent
    public void onRenderNameplate(RenderNameTagEvent.CanRender event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof EntityBaldEagle
                && event.getEntity() == Minecraft.getInstance().player) {
            if (Minecraft.getInstance().hasSingleplayerServer()) {
                event.setCanRender(net.minecraft.util.TriState.FALSE);
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorldLastEvent(ExtractLevelRenderStateEvent event) {
        if (Minecraft.getInstance().player != null) {
            // Lava vision custom fluid rendering
            boolean lavaVision = !AMConfig.shadersCompat && Minecraft.getInstance().player.hasEffect(AMEffectRegistry.LAVA_VISION);
            if (lavaVision != previousLavaVision) {
                LavaVisionFluidRenderer.enabled = lavaVision;
                previousLavaVision = lavaVision;
                updateAllChunks();
            }
            if (!AMConfig.shadersCompat && AMConfig.clingingFlipEffect && Minecraft.getInstance().player.hasEffect(AMEffectRegistry.CLINGING)
                    && Minecraft.getInstance().player.getEyeHeight() < Minecraft.getInstance().player.getBbHeight() * 0.45F) {
                Minecraft.getInstance().gameRenderer.getRequestedPostEffects().add(AlexsMobs.prefix("flip"));
            }
            if (Minecraft.getInstance().getCameraEntity() instanceof EntityBaldEagle) {
                EntityBaldEagle eagle = (EntityBaldEagle) Minecraft.getInstance().getCameraEntity();
                LocalPlayer playerEntity = Minecraft.getInstance().player;

                if (((EntityBaldEagle) Minecraft.getInstance().getCameraEntity()).shouldHoodedReturn()
                        || eagle.isRemoved()) {
                    Minecraft.getInstance().setCameraEntity(playerEntity);
                    Minecraft.getInstance().options
                            .setCameraType(CameraType.values()[AlexsMobs.PROXY.getPreviousPOV()]);
                } else {
                    float rotX = Mth.wrapDegrees(playerEntity.getYRot() + playerEntity.yHeadRot);
                    float rotY = playerEntity.getXRot();
                    Entity over = null;
                    if (Minecraft.getInstance().hitResult instanceof EntityHitResult) {
                        over = ((EntityHitResult) Minecraft.getInstance().hitResult).getEntity();
                    } else {
                        Minecraft.getInstance().hitResult = null;
                    }
                    boolean loadChunks = playerEntity.level().getOverworldClockTime() % 10 == 0;
                    ((EntityBaldEagle) Minecraft.getInstance().getCameraEntity()).directFromPlayer(rotX, rotY, false,
                            over);
                    AlexsMobs.sendMSGToServer(
                            new MessageUpdateEagleControls(Minecraft.getInstance().getCameraEntity().getId(), rotX,
                                    rotY, loadChunks, over == null ? -1 : over.getId()));
                }
            }
        }
    }

    private void updateAllChunks() {
        Minecraft.getInstance().levelExtractor.allChanged();
    }

    @SubscribeEvent
    public void clientTick(ClientTickEvent.Pre event) {
        AMItemstackRenderer.incrementTick();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            if (player.hasEffect(AMEffectRegistry.OILED)) {
                EffectOiled.applyOiled(player);
            }
            if (player.hasEffect(AMEffectRegistry.CLINGING)) {
                EffectClinging.applyClinging(player);
            }
            if (player.hasEffect(AMEffectRegistry.FEAR)) {
                EffectFear.applyFear(player);
            }
            if (player.hasEffect(AMEffectRegistry.SUNBIRD_BLESSING)) {
                EffectSunbird.applySunbird(player, false);
            }
            if (player.hasEffect(AMEffectRegistry.SUNBIRD_CURSE)) {
                EffectSunbird.applySunbird(player, true);
            }
            if (player.hasEffect(AMEffectRegistry.POWER_DOWN)) {
                EffectPowerDown.applyPowerDown(player);
            }
        }
    }

    @SubscribeEvent
    public void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        if (Minecraft.getInstance().player.getEffect(AMEffectRegistry.EARTHQUAKE) != null
                && !Minecraft.getInstance().isPaused()) {
            int duration = Minecraft.getInstance().player.getEffect(AMEffectRegistry.EARTHQUAKE).getDuration();
            float f = (Math.min(10, duration) + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false))
                    * 0.1F;
            float intensity = (float) (f * Minecraft.getInstance().options.screenEffectScale().get());
            RandomSource rng = Minecraft.getInstance().player.getRandom();
            // Camera shake via rotation angles instead of protected move() method
            event.setYaw(event.getYaw() + (rng.nextFloat() - 0.5F) * 2.0F * intensity);
            event.setPitch(event.getPitch() + (rng.nextFloat() - 0.5F) * 4.0F * intensity);
            event.setRoll(event.getRoll() + (rng.nextFloat() - 0.5F) * 8.0F * intensity);
        }
    }

    @SubscribeEvent
    public void onPostGameOverlay(RenderHudLayerEvent.Post event) {
        if (renderStaticScreenFor > 0) {
            if (Minecraft.getInstance().player.isAlive()
                    && lastStaticTick != Minecraft.getInstance().level.getGameTime()) {
                renderStaticScreenFor--;
            }
            float staticLevel = (renderStaticScreenFor / 60F);
            if (event.getName().equals(VanillaHudLayers.CAMERA_OVERLAYS)) {
                int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
                int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();

                float ageInTicks = Minecraft.getInstance().level.getGameTime()
                        + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                float staticIndexX = (float) Math.sin(ageInTicks * 0.2F) * 2;
                float staticIndexY = (float) Math.cos(ageInTicks * 0.2F + 3F) * 2;
                float minU = 10 * staticIndexX * 0.125F;
                float minV = 10 * staticIndexY * 0.125F;
                event.getGuiGraphics().blit(GuiPipeline.TEXTURED, AMRenderTypes.STATIC_TEXTURE, 0, 0, minU, minV * 4,
                        screenWidth, screenHeight, 5, 5, 1, 4, ARGB.colorFromFloat(staticLevel, 1.0F, 1.0F, 1.0F));
            }
            lastStaticTick = Minecraft.getInstance().level.getGameTime();
        }
    }
}
