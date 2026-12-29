package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.client.render.LavaVisionFluidRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(FluidStateModelSet.class)
public class FluidStateModelSetMixin {
    @Unique
    private final Map<FluidModel, FluidModel> alexsmobs$lavaModels = new ConcurrentHashMap<>();

    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private FluidModel alexsmobs$lavaVision(FluidModel model, FluidState state) {
        if (LavaVisionFluidRenderer.enabled && state.is(FluidTags.LAVA)) {
            return alexsmobs$lavaModels.computeIfAbsent(model, LavaVisionFluidRenderer::translucent);
        }
        // For non-lava fluids, use the default rendering.
        return model;
    }
}
