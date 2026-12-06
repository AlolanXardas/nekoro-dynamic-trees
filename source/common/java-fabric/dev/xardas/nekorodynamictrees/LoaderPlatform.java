package dev.xardas.nekorodynamictrees;

import java.nio.file.Path;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/** What the shared code needs from the loader; java-neoforge has a class of the same name. */
public final class LoaderPlatform {
    private LoaderPlatform() { }

    public static boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    /** A folder or file inside this mod's jar; null when it is not there. */
    public static Path resource(String... path) {
        return FabricLoader.getInstance().getModContainer(NekoroDynamicTrees.MOD_ID).orElseThrow()
                .findPath(String.join("/", path)).orElse(null);
    }

    public static boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }
}
