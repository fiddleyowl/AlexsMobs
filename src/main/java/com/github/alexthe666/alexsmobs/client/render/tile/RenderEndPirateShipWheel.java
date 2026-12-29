package com.github.alexthe666.alexsmobs.client.render.tile;

import com.github.alexthe666.alexsmobs.block.BlockEndPirateShipWheel;
import com.github.alexthe666.alexsmobs.client.model.ModelEndPirateShipWheel;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityEndPirateShipWheel;
import com.github.alexthe666.citadel.client.render.CitadelBlockEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class RenderEndPirateShipWheel<T extends TileEntityEndPirateShipWheel> implements CitadelBlockEntityRenderer<T> {

    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/ship_wheel.png");
    private static final Identifier TEXTURE_GLOW = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/ship_wheel_glow.png");
    private static final ModelEndPirateShipWheel WHEEL_MODEL = new ModelEndPirateShipWheel();

    public RenderEndPirateShipWheel(Context rendererDispatcherIn) {
    }

    @Override
    public void render(T tileEntityIn, float partialTicks, PoseStack matrixStackIn, SubmitNodeCollector bufferIn,
            int combinedLightIn, int combinedOverlayIn) {
        matrixStackIn.pushPose();
        Direction dir = tileEntityIn.getBlockState().getValue(BlockEndPirateShipWheel.FACING);
        switch (dir) {
            case UP -> matrixStackIn.translate(0.5F, 1.5F, 0.5F);
            case DOWN -> matrixStackIn.translate(0.5F, -0.5F, 0.5F);
            case NORTH -> matrixStackIn.translate(0.5, 0.5F, -0.5F);
            case EAST -> matrixStackIn.translate(1.5F, 0.5F, 0.5F);
            case SOUTH -> matrixStackIn.translate(0.5, 0.5F, 1.5F);
            case WEST -> matrixStackIn.translate(-0.5F, 0.5F, 0.5F);
        }
        matrixStackIn.rotate(dir.getOpposite().getRotation());
        matrixStackIn.pushPose();
        WHEEL_MODEL.renderWheel(tileEntityIn, partialTicks);
        WHEEL_MODEL.renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE)),
                combinedLightIn, combinedOverlayIn, -1);
        WHEEL_MODEL.renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_GLOW)),
                240, combinedOverlayIn, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }
}
