package dev.xardas.nekorodynamictrees.plus;


import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.plus.init.DTPRegistries;
import dev.xardas.nekorodynamictrees.plus.resources.JsonRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Cacti and huge mushrooms as dynamic trees: the code of Dynamic Trees Plus (MIT), registered under this mod's id so
 * it also runs next to the original. Its tree packs read nekoro_cap_properties and
 * nekoro_mushroom_shape_kits/configurations, so neither mod reads the other's files.
 */
public final class Plus {
    public static final ResourceLocation CACTUS = location("cactus");
    public static final ResourceLocation MUSHROOM = location("mushroom");

    private Plus() { }

    public static void register() {
        DTPRegistries.setup();
        DTPRegistries.register();
        JsonRegistries.register();
    }

    public static ResourceLocation location(String path) {
        return NekoroDynamicTrees.id(path);
    }
}
