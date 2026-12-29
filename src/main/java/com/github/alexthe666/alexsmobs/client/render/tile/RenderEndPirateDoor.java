package com.github.alexthe666.alexsmobs.client.render.tile;

import com.github.alexthe666.alexsmobs.block.BlockEndPirateDoor;
import com.github.alexthe666.alexsmobs.client.model.ModelEndPirateDoor;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityEndPirateDoor;
import com.github.alexthe666.citadel.client.render.CitadelBlockEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.AABB;

public class RenderEndPirateDoor<T extends TileEntityEndPirateDoor> implements CitadelBlockEntityRenderer<T> {

    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/door.png");
    private static final ModelEndPirateDoor DOOR_MODEL = new ModelEndPirateDoor();

    public RenderEndPirateDoor(Context rendererDispatcherIn) {
    }

    @Override
    public void render(T tileEntityIn, float partialTicks, PoseStack matrixStackIn, SubmitNodeCollector bufferIn,
            int combinedLightIn, int combinedOverlayIn) {
        matrixStackIn.pushPose();
        Direction dir = tileEntityIn.getBlockState().getValue(BlockEndPirateDoor.HORIZONTAL_FACING);
        switch (dir) {
            case NORTH -> matrixStackIn.translate(0.5, 0.5F, -0.5F);
            case EAST -> matrixStackIn.translate(1.5F, 0.5F, 0.5F);
            case SOUTH -> matrixStackIn.translate(0.5, 0.5F, 1.5F);
            case WEST -> matrixStackIn.translate(-0.5F, 0.5F, 0.5F);
        }
        matrixStackIn.rotate(dir.getOpposite().getRotation());
        matrixStackIn.pushPose();
        matrixStackIn.translate(0, 1, -1);
        matrixStackIn.rotate(Axis.XP.rotationDegrees(90.0F));
        matrixStackIn.scale(0.999F, 0.999F, 0.999F);
        DOOR_MODEL.renderDoor(tileEntityIn, partialTicks,
                tileEntityIn.getBlockState().getValue(BlockEndPirateDoor.HINGE) == DoorHingeSide.LEFT);
        DOOR_MODEL.renderToBuffer(matrixStackIn, GeometryBuffer.submit(bufferIn, RenderTypes.entityTranslucent(TEXTURE)),
                combinedLightIn, combinedOverlayIn, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();
    }

    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }
}
