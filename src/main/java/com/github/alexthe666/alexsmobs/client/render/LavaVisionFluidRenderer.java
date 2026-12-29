package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.FluidTintSource;

/**
 * Applies transparency to lava when the player has the LAVA_VISION effect.
 */
public class LavaVisionFluidRenderer implements FluidTintSource {
    public static volatile boolean enabled;

    public static FluidModel translucent(FluidModel original) {
        // Set lava to the translucent layer while retaining the baked materials.
        return new FluidModel(ChunkSectionLayer.TRANSLUCENT, original.stillMaterial(), original.flowingMaterial(),
                original.overlayMaterial(), new LavaVisionFluidRenderer(), original.customRenderer());
    }

    @Override
    public int color(FluidState state) {
        // Apply custom alpha from config
        return ARGB.color((int) ((float) AMConfig.lavaOpacity * 255), 255, 255, 255);
    }
}
