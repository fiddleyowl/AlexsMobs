package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.entity.EntityMungus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MessageMungusBiomeChange implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MessageMungusBiomeChange> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "mungus_biome_change"));
    public static final StreamCodec<FriendlyByteBuf, MessageMungusBiomeChange> CODEC = StreamCodec.ofMember(MessageMungusBiomeChange::write, MessageMungusBiomeChange::read);

    public int mungusID;
    public int posX;
    public int posZ;
    public String biomeOption;

    public MessageMungusBiomeChange(int mungusID, int posX, int posY, String biomeOption) {
        this.mungusID = mungusID;
        this.posX = posX;
        this.posZ = posY;
        this.biomeOption = biomeOption;
    }

    public MessageMungusBiomeChange() {}

    public static MessageMungusBiomeChange read(FriendlyByteBuf buf) {
        return new MessageMungusBiomeChange(buf.readInt(), buf.readInt(), buf.readInt(), buf.readUtf());
    }

    public static void write(MessageMungusBiomeChange message, FriendlyByteBuf buf) {
        buf.writeInt(message.mungusID);
        buf.writeInt(message.posX);
        buf.writeInt(message.posZ);
        buf.writeUtf(message.biomeOption);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(MessageMungusBiomeChange message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level() != null) {
                Entity entity = player.level().getEntity(message.mungusID);
                Registry<Biome> registry = player.level().registryAccess().lookupOrThrow(Registries.BIOME);
                Holder<Biome> holder = registry.get(Identifier.parse(message.biomeOption)).orElse(null);
                if (AMConfig.mungusBiomeTransformationType == 2) {
                    if (entity instanceof EntityMungus && entity.distanceToSqr(message.posX, entity.getY(), message.posZ) < 1000 && holder != null) {
                        LevelChunk chunk = player.level().getChunkAt(new BlockPos(message.posX, 0, message.posZ));
                        int y = Math.clamp((int) entity.getY(), chunk.getMinY(), chunk.getMaxY());
                        int j = chunk.getSectionIndex(y);
                        LevelChunkSection section = chunk.getSection(j);
                        if (section != null) {
                            section.fillBiome((blockX, blockY, blockZ) -> holder, chunk.getPos().getMinBlockX(), chunk.getSectionYFromSectionIndex(j) << 4, chunk.getPos().getMinBlockZ());
                        }
                        AlexsMobs.PROXY.updateBiomeVisuals(message.posX, message.posZ);
                    }
                }
            }
        });
    }
}
