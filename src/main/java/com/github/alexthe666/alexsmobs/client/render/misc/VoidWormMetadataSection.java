package com.github.alexthe666.alexsmobs.client.render.misc;

import com.mojang.serialization.Codec;
import net.minecraft.server.packs.metadata.MetadataSectionType;

public class VoidWormMetadataSection {
    public static final MetadataSectionType<VoidWormMetadataSection> SERIALIZER = new MetadataSectionType<>("void_worm",
            Codec.BOOL.fieldOf("end_portal_texture").xmap(VoidWormMetadataSection::new, VoidWormMetadataSection::isEndPortalTexture).codec());
    private final boolean hasEndPortalTexture;

    public VoidWormMetadataSection(){
        this.hasEndPortalTexture = false;
    }

    public VoidWormMetadataSection(boolean hasEndPortalTexture) {
        this.hasEndPortalTexture = hasEndPortalTexture;
    }

    public boolean isEndPortalTexture() {
        return this.hasEndPortalTexture;
    }
}
