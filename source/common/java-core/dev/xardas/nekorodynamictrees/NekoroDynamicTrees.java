package dev.xardas.nekorodynamictrees;

import net.minecraft.resources.ResourceLocation;

public final class NekoroDynamicTrees {
    public static final String MOD_ID = "nekorodynamictrees";

    private NekoroDynamicTrees() { }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
