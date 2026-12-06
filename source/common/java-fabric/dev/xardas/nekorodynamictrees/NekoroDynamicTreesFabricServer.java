package dev.xardas.nekorodynamictrees;

import net.fabricmc.api.DedicatedServerModInitializer;

/** Dedicated server: runs Dynamic Trees' held-back initializer once every mod has registered its blocks. */
public final class NekoroDynamicTreesFabricServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        DeferredDynamicTrees.run();
    }
}
