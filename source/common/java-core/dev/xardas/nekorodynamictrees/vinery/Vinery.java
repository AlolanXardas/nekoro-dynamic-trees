package dev.xardas.nekorodynamictrees.vinery;

import com.dtteam.dynamictrees.block.leaves.LeavesProperties;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

/**
 * Vinery apple and dark cherry trees (tree pack trees_vinery). Based on Dynamic Trees: Let's Do Compat (MIT). Only set
 * up when Vinery is loaded.
 */
public final class Vinery {
    private Vinery() { }

    public static ResourceLocation id(String path) {
        return NekoroDynamicTrees.id("vinery_" + path);
    }

    public static void register() {
        Setup.types(LeavesProperties.REGISTRY, leaves -> {
            leaves.registerType(id("apple_fruiting"), VineryFruitingLeavesProperties.APPLE);
            leaves.registerType(id("cherry_fruiting"), VineryFruitingLeavesProperties.CHERRY);
        });
        // Vinery's own apple and dark cherry trees are off; world_gen/default.json places these in the same biomes
        Setup.pack(PackType.SERVER_DATA, "vinery_trees", "Vinery");
        Setup.removeFeatures("vinery:tree_apple", "vinery:tree_cherry");
    }
}
