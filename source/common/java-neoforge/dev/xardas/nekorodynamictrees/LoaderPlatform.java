package dev.xardas.nekorodynamictrees;

import java.nio.file.Path;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

/** What the shared code needs from the loader; java-fabric has a class of the same name. */
public final class LoaderPlatform {
    private LoaderPlatform() { }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    /** A folder or file inside this mod's jar (it may not exist). */
    public static Path resource(String... path) {
        return ModList.get().getModFileById(NekoroDynamicTrees.MOD_ID).getFile().findResource(path);
    }

    public static boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }
}
