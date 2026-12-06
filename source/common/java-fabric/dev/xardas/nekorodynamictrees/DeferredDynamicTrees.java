package dev.xardas.nekorodynamictrees;

import com.dtteam.dynamictrees.DynamicTreesFabric;

/**
 * Dynamic Trees for Fabric reads every tree pack in its own "main" initializer, while mods it names (Biomes O' Plenty,
 * Ecologics, Vinery...) may register their blocks after it, so their trees would fail. A mixin holds that
 * initializer back; it runs here once every "main" initializer is done: from the "server" entrypoint on a server,
 * before the "client" ones on a client (whichever of them comes first).
 */
public final class DeferredDynamicTrees {
    private static DynamicTreesFabric initializer;
    private static boolean running;
    private static boolean done;

    private DeferredDynamicTrees() { }

    /** True while the held-back initializer runs, so the mixin lets it through. */
    public static boolean running() {
        return running;
    }

    public static void hold(DynamicTreesFabric dynamicTrees) {
        initializer = dynamicTrees;
    }

    public static synchronized void run() {
        if (done || initializer == null) {
            return;
        }
        done = true;
        running = true;
        try {
            initializer.onInitialize();
        } finally {
            running = false;
        }
    }
}
