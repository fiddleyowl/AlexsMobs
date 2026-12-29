package com.github.alexthe666.alexsmobs.client.render.item;

import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;

import java.util.List;

public record GhostlyPickaxeBakedModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<GhostlyPickaxeBakedModel> CODEC = Identifier.CODEC.fieldOf("base").xmap(GhostlyPickaxeBakedModel::new, GhostlyPickaxeBakedModel::base);

    @Override
    public MapCodec<GhostlyPickaxeBakedModel> type() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        ModelBaker baker = context.blockModelBaker();
        ResolvedModel model = baker.getModel(base);
        TextureSlots textures = model.getTopTextureSlots();
        QuadCollection.Builder quads = new QuadCollection.Builder();
        for (BakedQuad quad : model.bakeTopGeometry(textures, baker, BlockModelRotation.IDENTITY).getAll()) {
            quads.addUnculledFace(setFullbright(quad));
        }
        return new CuboidItemModelWrapper(List.of(), quads.build(), ModelRenderProperties.fromResolvedModel(baker, model, textures), transformation);
    }

    private static BakedQuad setFullbright(BakedQuad quad) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        RenderType ghost = AMRenderTypes.getGhostPickaxe(material.sprite().atlasLocation());
        BakedQuad.MaterialInfo fullbright = new BakedQuad.MaterialInfo(material.sprite(), material.layer(),
                ghost, material.itemGlintRenderType(), material.itemGlintSpecialRenderType(), material.tintIndex(),
                material.shadeDirectionOverride(), 15, material.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(),
                fullbright, quad.bakedNormals(), quad.bakedColors());
    }
}
