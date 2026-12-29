package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class AMRenderTypes {

    public static final Identifier STATIC_TEXTURE = Identifier.parse("alexsmobs:textures/static.png");
    private static final List<RenderPipeline> PIPELINES = new ArrayList<>();
    private static final BlendFunction WORM_TRANSPARANCY = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE,
            BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA);
    private static final DepthStencilState EQUAL_DEPTH_TEST = new DepthStencilState(CompareOp.EQUAL, true);
    private static final DepthStencilState COLOR_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        for (RenderPipeline pipeline : PIPELINES) {
            event.registerStaticPipeline(pipeline, RenderPassLayouts.COLOR_DEPTH);
        }
    }

    private static RenderPipeline pipeline(String name, RenderPipeline base, ColorTargetState color, DepthStencilState depth, boolean cull) {
        RenderPipeline pipeline = base.toBuilder().withLocation(Identifier.fromNamespaceAndPath("alexsmobs", "pipeline/" + name))
                .withColorTargetState(color).withDepthStencilState(depth).withCull(cull).build();
        PIPELINES.add(pipeline);
        return pipeline;
    }

    private static RenderPipeline entity(EntityRenderPipelineVariant variant) {
        return RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, null));
    }

    protected static final TextureTransform RAINBOW_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupRainbowTexturing(1.2F, 4L));
    protected static final TextureTransform COMB_JELLY_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupRainbowTexturing(2F, 16L));
    protected static final TextureTransform RAINBOW_TEXTURING_LARGE = new TextureTransform("entity_glint_texturing", () -> setupRainbowTexturing2(5F, 14L));
    protected static final TextureTransform WEEZER_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupRainbowTexturing2(7F, 16L));
    protected static final TextureTransform STATIC_PORTAL_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupStaticTexturing(1.1F, 12L));
    protected static final TextureTransform STATIC_PARTICLE_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupStaticTexturing(0.1F, 12L));
    protected static final TextureTransform STATIC_ENTITY_TEXTURING = new TextureTransform("entity_glint_texturing", () -> setupStaticTexturing(3F, 12L));

    private static final RenderPipeline RAINBOW_PIPELINE = pipeline("rainbow_glint", RenderPipelines.GLINT, new ColorTargetState(BlendFunction.GLINT), EQUAL_DEPTH_TEST, false);
    private static final RenderPipeline COMB_JELLY_PIPELINE = pipeline("cj_rainbow_glint", RenderPipelines.GLINT, ColorTargetState.DEFAULT, EQUAL_DEPTH_TEST, false);
    private static final RenderPipeline STATIC_PIPELINE = pipeline("static", RenderPipelines.GLINT, new ColorTargetState(BlendFunction.TRANSLUCENT), EQUAL_DEPTH_TEST, false);

    public static final RenderType COMBJELLY_RAINBOW_GLINT = RenderType.create("cj_rainbow_glint", RenderSetup.nonOitBuilder(COMB_JELLY_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_rainbow.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(COMB_JELLY_TEXTURING)
            .createRenderSetup());

    public static final RenderType RAINBOW_GLINT = RenderType.create("rainbow_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_rainbow.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING)
            .affectsCrumbling()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType TRANS_GLINT = RenderType.create("trans_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_trans.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType NONBI_GLINT = RenderType.create("nonbi_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_nonbi.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType BI_GLINT = RenderType.create("bi_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_bi.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType ACE_GLINT = RenderType.create("ace_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_ace.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType BRAZIL_GLINT = RenderType.create("brazil_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_brazil.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, false))
            .setTextureTransform(RAINBOW_TEXTURING_LARGE)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType WEEZER_GLINT = RenderType.create("weezer_glint", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_weezer.png"))
            .setTextureTransform(WEEZER_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType STATIC_PORTAL = RenderType.create("static_portal", RenderSetup.nonOitBuilder(STATIC_PIPELINE)
            .withTexture("Sampler0", STATIC_TEXTURE)
            .setTextureTransform(STATIC_PORTAL_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType STATIC_PARTICLE = RenderType.create("static_particle", RenderSetup.nonOitBuilder(STATIC_PIPELINE)
            .withTexture("Sampler0", STATIC_TEXTURE)
            .setTextureTransform(STATIC_PARTICLE_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static final RenderType STATIC_ENTITY = RenderType.create("static_entity", RenderSetup.nonOitBuilder(STATIC_PIPELINE)
            .withTexture("Sampler0", STATIC_TEXTURE)
            .setTextureTransform(STATIC_ENTITY_TEXTURING)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    private static final RenderPipeline PORTAL_PIPELINE = pipeline("void_worm_portal_overlay",
            RenderPipelines.endPortal(new RenderPipelines.EndPortalParameters(false, false)), ColorTargetState.DEFAULT, EQUAL_DEPTH_TEST, false);
    public static final RenderType VOID_WORM_PORTAL_OVERLAY = RenderType.create("void_worm_portal_overlay",
            RenderSetup.nonOitBuilder(PORTAL_PIPELINE)
                    .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                    .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
                    .createRenderSetup());

    private static final RenderPipeline MIMICUBE_PIPELINE = pipeline("mimicube", entity(EntityRenderPipelineVariant.TRANSLUCENT_CULL),
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, true);
    private static final Function<Identifier, RenderType> MIMICUBE = Util.memoize(texture ->
            RenderType.create("mimicube", RenderSetup.nonOitBuilder(MIMICUBE_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getTransparentMimicube(Identifier texture) {
        return MIMICUBE.apply(texture);
    }

    private static final RenderPipeline EYE_FLICKERING_PIPELINE = pipeline("eye_flickering", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> EYE_FLICKERING = Util.memoize(texture ->
            RenderType.create("eye_flickering", RenderSetup.nonOitBuilder(EYE_FLICKERING_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getEyesFlickering(Identifier p_228652_0_, float lightLevel) {
        return EYE_FLICKERING.apply(p_228652_0_);
    }

    private static final RenderPipeline FULL_BRIGHT_PIPELINE = pipeline("full_bright", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> FULL_BRIGHT = Util.memoize(texture ->
            RenderType.create("full_bright", RenderSetup.nonOitBuilder(FULL_BRIGHT_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getFullBright(Identifier p_228652_0_) {
        return FULL_BRIGHT.apply(p_228652_0_);
    }

    private static final RenderPipeline FREDDY_PIPELINE = pipeline("freddy", entity(EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE),
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> FREDDY = Util.memoize(texture ->
            RenderType.create("freddy", RenderSetup.nonOitBuilder(FREDDY_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getFreddy(Identifier p_228652_0_) {
        return FREDDY.apply(p_228652_0_);
    }

    private static final RenderPipeline SHARKTEETH_PIPELINE = pipeline("sharkteeth", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> SHARKTEETH = Util.memoize(texture ->
            RenderType.create("sharkteeth", RenderSetup.nonOitBuilder(SHARKTEETH_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getFrilledSharkTeeth(Identifier p_228652_0_) {
        return SHARKTEETH.apply(p_228652_0_);
    }

    private static final RenderPipeline EYES_NO_CULL_PIPELINE = pipeline("eyes_no_cull", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            new ColorTargetState(BlendFunction.ADDITIVE), COLOR_WRITE, false);
    private static final Function<Identifier, RenderType> EYES_NO_CULL = Util.memoize(texture ->
            RenderType.create("eyes_no_cull", RenderSetup.nonOitBuilder(EYES_NO_CULL_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getEyesNoCull(Identifier p_228652_0_) {
        return EYES_NO_CULL.apply(p_228652_0_);
    }

    private static final RenderPipeline SPECTRE_BONES_PIPELINE = pipeline("spectre_bones", entity(EntityRenderPipelineVariant.EYES),
            new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> SPECTRE_BONES = Util.memoize(texture ->
            RenderType.create("spectre_bones", RenderSetup.nonOitBuilder(SPECTRE_BONES_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getSpectreBones(Identifier p_228652_0_) {
        return SPECTRE_BONES.apply(p_228652_0_);
    }

    private static final RenderPipeline GHOST_AM_PIPELINE = pipeline("ghost_am", entity(EntityRenderPipelineVariant.EYES),
            new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), EQUAL_DEPTH_TEST, false);
    private static final Function<Identifier, RenderType> GHOST_AM = Util.memoize(texture ->
            RenderType.create("ghost_am", RenderSetup.nonOitBuilder(GHOST_AM_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getGhost(Identifier p_228652_0_) {
        return GHOST_AM.apply(p_228652_0_);
    }

    private static final RenderPipeline EYE_ALPHA_PIPELINE = pipeline("eye_alpha", entity(EntityRenderPipelineVariant.EYES),
            new ColorTargetState(WORM_TRANSPARANCY), EQUAL_DEPTH_TEST, false);
    private static final Function<Identifier, RenderType> EYE_ALPHA = Util.memoize(texture ->
            RenderType.create("eye_alpha", RenderSetup.nonOitBuilder(EYE_ALPHA_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getEyesAlphaEnabled(Identifier locationIn) {
        return EYE_ALPHA.apply(locationIn);
    }

    private static final RenderPipeline EYES_NOFOG_PIPELINE = pipeline("eyes_nofog", RenderPipelines.OUTLINE_NO_CULL,
            new ColorTargetState(BlendFunction.LIGHTNING), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> EYES_NOFOG = Util.memoize(texture ->
            RenderType.create("eyes_nofog", RenderSetup.nonOitBuilder(EYES_NOFOG_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getEyesNoFog(Identifier locationIn) {
        return EYES_NOFOG.apply(locationIn);
    }

    private static final RenderPipeline SUNBIRD_SHINE_PIPELINE = pipeline("sunbird_shine", RenderPipelines.GLINT,
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, false);
    private static final RenderType SUNBIRD_SHINE = RenderType.create("sunbird_shine", RenderSetup.nonOitBuilder(SUNBIRD_SHINE_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/entity/sunbird_shine.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, true))
            .affectsCrumbling()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup());

    public static RenderType getSunbirdShine() {
        return SUNBIRD_SHINE;
    }

    private static final RenderPipeline SKULK_BOOM_PIPELINE = pipeline("skulk_boom", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            new ColorTargetState(BlendFunction.TRANSLUCENT), COLOR_WRITE, false);
    private static final RenderType SKULK_BOOM = RenderType.create("skulk_boom", RenderSetup.nonOitBuilder(SKULK_BOOM_PIPELINE)
            .withTexture("Sampler0", Identifier.parse("alexsmobs:textures/particle/skulk_boom.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, true))
            .useLightmap()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getSkulkBoom() {
        return SKULK_BOOM;
    }

    private static final RenderPipeline UNDERMINER_PIPELINE = pipeline("underminer", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> UNDERMINER = Util.memoize(texture ->
            RenderType.create("underminer", RenderSetup.nonOitBuilder(UNDERMINER_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getUnderminer(Identifier texture) {
        return UNDERMINER.apply(texture);
    }

    private static final RenderPipeline GHOST_PICKAXE_PIPELINE = pipeline("ghost_pickaxe", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            new ColorTargetState(BlendFunction.LIGHTNING), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> GHOST_PICKAXE = Util.memoize(texture ->
            RenderType.create("ghost_pickaxe", RenderSetup.nonOitBuilder(GHOST_PICKAXE_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getGhostPickaxe(Identifier texture) {
        return GHOST_PICKAXE.apply(texture);
    }

    private static final RenderPipeline GHOST_CRUMBLING_AM_PIPELINE = pipeline("ghost_crumbling_am", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            new ColorTargetState(BlendFunction.LIGHTNING), DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> GHOST_CRUMBLING_AM = Util.memoize(texture ->
            RenderType.create("ghost_crumbling_am", RenderSetup.nonOitBuilder(GHOST_CRUMBLING_AM_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getGhostCrumbling(Identifier texture) {
        return GHOST_CRUMBLING_AM.apply(texture);
    }

    private static final RenderPipeline FARSEER_BEAM_PIPELINE = pipeline("farseer_beam", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            new ColorTargetState(BlendFunction.TRANSLUCENT), COLOR_WRITE, true);
    private static final RenderType FARSEER_BEAM = RenderType.create("farseer_beam", RenderSetup.nonOitBuilder(FARSEER_BEAM_PIPELINE)
            .withTexture("Sampler0", STATIC_TEXTURE)
            .useLightmap()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getFarseerBeam() {
        return FARSEER_BEAM;
    }

    private static Matrix4f setupRainbowTexturing(float in, long time) {
        long i = Util.getMillis() * time;
        float f = (float) (i % 110000L) / 110000.0F;
        float f1 = (float) (i % 30000L) / 30000.0F;
        Matrix4f matrix4f = (new Matrix4f()).translation(0, f1, 0.0F);
        matrix4f.scale(in);
        return matrix4f;
    }

    private static Matrix4f setupRainbowTexturing2(float in, long time) {
        long i = Util.getMillis() * time;
        float f = (float) (i % 110000L) / 110000.0F;
        float f1 = (float) (i % 30000L) / 30000.0F;
        float f2 = (float) Math.sin(i / 30000F);
        Matrix4f matrix4f = (new Matrix4f()).translation(f1, f2, 0.0F);
        matrix4f.scale(in);
        return matrix4f;
    }

    private static Matrix4f setupStaticTexturing(float in, long time) {
        long i = Util.getMillis() * time;
        float f = (float) (i % 110000L) / 110000.0F;
        float f1 = (float) (i % 30000L) / 30000.0F;
        float f2 = (float) Math.floor((i % 3000L) / 3000.0F * 4.0F);
        float f3 = (float) Math.sin(i / 30000F) * 0.05F;
        Matrix4f matrix4f = (new Matrix4f()).translation(f1, f2 * 0.25F + f3, 0.0F);
        matrix4f.scale(in * 1.5F, in * 0.25F, in);
        return matrix4f;
    }

    public static VertexConsumer createMergedVertexConsumer(SubmitNodeCollector collector, RenderType overlay, RenderType base) {
        // Both passes must use the same extracted pose. Draw the base before the depth-equal overlay.
        GeometryBuffer geometry = new GeometryBuffer();
        PoseStack poseStack = new PoseStack();
        collector.submitCustomGeometry(poseStack, base, geometry);
        collector.order(1).submitCustomGeometry(poseStack, overlay, geometry);
        return geometry;
    }
}
