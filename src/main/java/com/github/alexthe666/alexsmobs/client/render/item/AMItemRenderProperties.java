package com.github.alexthe666.alexsmobs.client.render.item;

import com.github.alexthe666.alexsmobs.client.render.AMItemstackRenderer;
import com.github.alexthe666.citadel.client.CitadelItemRenderProperties;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Matrix4fc;

public record AMItemRenderProperties(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<AMItemRenderProperties> CODEC = Identifier.CODEC.fieldOf("base").xmap(AMItemRenderProperties::new, AMItemRenderProperties::base);

    public static void registerModels(RegisterEvent event) {
        event.register(ClientRegistries.ITEM_MODEL_TYPE, Identifier.parse("alexsmobs:custom_render"), () -> CODEC);
        event.register(ClientRegistries.ITEM_MODEL_TYPE, Identifier.parse("alexsmobs:ghostly_pickaxe"), () -> GhostlyPickaxeBakedModel.CODEC);
    }

    @Override
    public MapCodec<AMItemRenderProperties> type() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        return CitadelItemRenderProperties.bakeSpecial(context, transformation, base, AMItemstackRenderer::new);
    }
}
