package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelUnderminerDwarf;
import com.github.alexthe666.alexsmobs.client.model.layered.AMModelLayers;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerUnderminerItem;
import com.github.alexthe666.alexsmobs.entity.EntityUnderminer;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class RenderUnderminer extends MobRenderer<EntityUnderminer, HumanoidRenderState, EntityModel<? super HumanoidRenderState>> {
    private static final Identifier TEXTURE_DWARF = Identifier
            .parse("alexsmobs:textures/entity/underminer_dwarf.png");
    private static final Identifier TEXTURE_0 = Identifier
            .parse("alexsmobs:textures/entity/underminer_0.png");
    private static final Identifier TEXTURE_1 = Identifier
            .parse("alexsmobs:textures/entity/underminer_1.png");
    public static final List<Identifier> BREAKING_LOCATIONS = IntStream.range(0, 10)
            .mapToObj((destroyStage) -> Identifier
                    .parse("alexsmobs:textures/block/ghostly_pickaxe/destroy_stage_" + destroyStage + ".png"))
            .collect(Collectors.toList());
    private static final ModelUnderminerDwarf DWARF_MODEL = new ModelUnderminerDwarf();
    private static HumanoidModel<HumanoidRenderState> NORMAL_MODEL = null;
    private static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream()
            .map(AMRenderTypes::getGhostCrumbling).collect(Collectors.toList());
    public static boolean renderWithPickaxe = false;

    public RenderUnderminer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, DWARF_MODEL, 0.4F);
        NORMAL_MODEL = new HumanoidModel<>(
                Minecraft.getInstance().getEntityModels().bakeLayer(AMModelLayers.UNDERMINER));
        this.addLayer(new LayerUnderminerItem(this));
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public void extractRenderState(EntityUnderminer entity, HumanoidRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, itemModelResolver);
    }

    protected void scale(HumanoidRenderState state, PoseStack matrixStackIn) {
        matrixStackIn.scale(0.925F, 0.925F, 0.925F);
    }

    public boolean shouldRender(EntityUnderminer livingEntityIn, Frustum camera, double camX, double camY,
            double camZ, float partialTicks) {
        if (super.shouldRender(livingEntityIn, camera, camX, camY, camZ, partialTicks)) {
            return true;
        } else {
            if (livingEntityIn.getMiningPos() != null) {
                BlockPos pos = livingEntityIn.getMiningPos();
                if (pos != null) {
                    Vec3 vector3d = Vec3.atLowerCornerOf(pos);
                    Vec3 vector3dCorner = Vec3.atLowerCornerOf(pos).add(1, 1, 1);
                    return camera.isVisible(new AABB(vector3d.x, vector3d.y, vector3d.z, vector3dCorner.x,
                            vector3dCorner.y, vector3dCorner.z));
                }
            }
            return false;
        }
    }

    protected float getFlipDegrees() {
        return 0.0F;
    }

    public void submit(HumanoidRenderState state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        EntityUnderminer entityIn = (EntityUnderminer) state.getRenderData(EventLivingRenderer.ENTITY);
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<>(state, this, partialTicks, matrixStackIn, bufferIn)).isCanceled())
            return;
        matrixStackIn.pushPose();

        boolean shouldSit = entityIn.isPassenger()
                && (entityIn.getVehicle() != null && entityIn.getVehicle().shouldRiderSit());
        float f = Mth.rotLerp(partialTicks, entityIn.yBodyRotO, entityIn.yBodyRot);
        float f1 = Mth.rotLerp(partialTicks, entityIn.yHeadRotO, entityIn.yHeadRot);
        float f2 = f1 - f;
        if (shouldSit && entityIn.getVehicle() instanceof LivingEntity) {
            LivingEntity livingentity = (LivingEntity) entityIn.getVehicle();
            f = Mth.rotLerp(partialTicks, livingentity.yBodyRotO, livingentity.yBodyRot);
            f2 = f1 - f;
            float f3 = Mth.wrapDegrees(f2);
            if (f3 < -85.0F) {
                f3 = -85.0F;
            }

            if (f3 >= 85.0F) {
                f3 = 85.0F;
            }

            f = f1 - f3;
            if (f3 * f3 > 2500.0F) {
                f += f3 * 0.2F;
            }

            f2 = f1 - f;
        }

        float f6 = Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot());
        if (entityIn.getPose() == Pose.SLEEPING) {
            Direction direction = entityIn.getBedOrientation();
            if (direction != null) {
                float f4 = entityIn.getEyeHeight(Pose.STANDING) - 0.1F;
                matrixStackIn.translate((float) (-direction.getStepX()) * f4, 0.0D,
                        (float) (-direction.getStepZ()) * f4);
            }
        }

        float f7 = state.ageInTicks;
        this.setupRotations(state, matrixStackIn, f, 1.0F);
        matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
        this.scale(state, matrixStackIn);
        matrixStackIn.translate(0.0D, -1.501F, 0.0D);
        float f8 = 0.0F;
        float f5 = 0.0F;
        if (!shouldSit && entityIn.isAlive()) {
            f8 = entityIn.walkAnimation.speed(partialTicks);
            f5 = entityIn.walkAnimation.position(partialTicks);
            if (entityIn.isBaby()) {
                f5 *= 3.0F;
            }

            if (f8 > 1.0F) {
                f8 = 1.0F;
            }
        }
        if (entityIn.isDwarf()) {
            this.model = DWARF_MODEL;
        } else {
            this.model = NORMAL_MODEL;
        }
        state.walkAnimationPos = f5;
        state.walkAnimationSpeed = f8;
        state.xRot = f6;
        state.yRot = f2;
        this.model.setupAnim(state);
        Minecraft minecraft = Minecraft.getInstance();
        boolean flag = this.isBodyVisible(state);
        boolean flag1 = !flag && !entityIn.isInvisibleTo(minecraft.player);
        boolean flag2 = minecraft.shouldEntityAppearGlowing(entityIn);
        RenderType rendertype = this.getRenderType(state, flag, flag1, flag2);
        if (rendertype != null && !entityIn.isFullyHidden()) {
            float hide = (entityIn.prevHidingProgress
                    + (entityIn.hidingProgress - entityIn.prevHidingProgress) * partialTicks) * 0.1F;
            float alpha = (1F - hide) * 0.6F;
            this.shadowRadius = 0.9F * alpha;
            int i = getOverlayCoords(state, this.getWhiteOverlayProgress(state));
            this.renderUnderminerModel(matrixStackIn, bufferIn, rendertype, partialTicks, packedLightIn, i,
                    flag1 ? 0.15F : Math.clamp(alpha, 0, 1), entityIn);
        } else {
            this.shadowRadius = 0;
        }
        if (!entityIn.isSpectator()) {
            for (RenderLayer layerrenderer : this.layers) {
                layerrenderer.submit(matrixStackIn, bufferIn, packedLightIn, state, f2, f6);
            }
        }

        matrixStackIn.popPose();
        this.submitNameDisplay(state, matrixStackIn, bufferIn, cameraState);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new net.neoforged.neoforge.client.event.RenderLivingEvent.Post<>(state, this, partialTicks, matrixStackIn, bufferIn));

        BlockPos miningPos = entityIn.getMiningPos();
        if (miningPos != null) {
            matrixStackIn.pushPose();
            double d0 = Mth.lerp(partialTicks, entityIn.xo, entityIn.getX());
            double d1 = Mth.lerp(partialTicks, entityIn.yo, entityIn.getY());
            double d2 = Mth.lerp(partialTicks, entityIn.zo, entityIn.getZ());

            matrixStackIn.translate((double) miningPos.getX() - d0, (double) miningPos.getY() - d1,
                    (double) miningPos.getZ() - d2);
            int progress = (int) Math
                    .round((DESTROY_TYPES.size() - 1) * (float) Math.clamp(entityIn.getMiningProgress(), 0F, 1.0F));
            PoseStack.Pose posestack$pose = matrixStackIn.last();
            VertexConsumer vertexconsumer1 = new SheetedDecalTextureGenerator(
                    GeometryBuffer.submit(bufferIn, DESTROY_TYPES.get(progress)), posestack$pose,
                    1.0F);

            BlockState blockState = entityIn.level().getBlockState(miningPos);
            if (blockState.getRenderShape() == RenderShape.MODEL) {
                BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(blockState);
                List<BlockStateModelPart> parts = new ArrayList<>();
                model.collectParts(Minecraft.getInstance().level, miningPos, blockState, RandomSource.create(blockState.getSeed(miningPos)), parts);
                matrixStackIn.translate(blockState.getOffset(miningPos));
                QuadInstance instance = new QuadInstance();
                for (BlockStateModelPart part : parts) {
                    for (Direction side : Direction.values()) {
                        for (BakedQuad quad : part.getQuads(side)) {
                            vertexconsumer1.putBakedQuad(matrixStackIn.last(), quad, instance);
                        }
                    }
                    for (BakedQuad quad : part.getQuads(null)) {
                        vertexconsumer1.putBakedQuad(matrixStackIn.last(), quad, instance);
                    }
                }
            }
            matrixStackIn.popPose();
        }
    }

    private void renderUnderminerModel(PoseStack matrixStackIn, SubmitNodeCollector source, RenderType defRenderType,
            float partialTicks, int packedLightIn, int overlayColors, float alphaIn, EntityUnderminer entityIn) {
        boolean hurt = Math.max(entityIn.hurtTime, entityIn.deathTime) > 0;
        this.model.renderToBuffer(matrixStackIn, GeometryBuffer.submit(source, defRenderType), packedLightIn,
                OverlayTexture.pack(0.0F, hurt),
                AMColorUtil.packColor(hurt ? 0.4F : 1.0F, hurt ? 0.8F : 1.0F, hurt ? 0.7F : 1.0F, alphaIn));
    }

    @Nullable
    protected RenderType getRenderType(HumanoidRenderState state, boolean normal, boolean invis, boolean outline) {
        Identifier resourcelocation = this.getTextureLocation(state);
        return outline ? RenderTypes.outline(resourcelocation) : AMRenderTypes.getUnderminer(resourcelocation);
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return getTextureLocation((EntityUnderminer) state.getRenderData(EventLivingRenderer.ENTITY));
    }

    public Identifier getTextureLocation(EntityUnderminer entity) {
        return entity.isDwarf() ? TEXTURE_DWARF : entity.getVariant() == 0 ? TEXTURE_0 : TEXTURE_1;
    }

}
