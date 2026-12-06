package dev.xardas.nekorodynamictrees.vinery;

import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;

import dev.xardas.nekorodynamictrees.BuiltInPacks;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.IEventBus;

/**
 * Vinery apple and dark cherry trees (tree pack trees_vinery). Based on Dynamic Trees: Let's Do Compat (MIT). Only set
 * up when Vinery is loaded.
 */
public final class Vinery {
    private Vinery() { }

    public static ResourceLocation id(String path) {
        return NekoroDynamicTrees.id("vinery_" + path);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Vinery::registerTypes);
        // Vinery's own apple and dark cherry trees are off; world_gen/default.json places these in the same biomes
        BuiltInPacks.add(bus, PackType.SERVER_DATA, "vinery_trees", "Vinery");
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(LeavesProperties.class)) {
            TypeRegistryEvent<LeavesProperties> leaves = (TypeRegistryEvent<LeavesProperties>) event;
            leaves.registerType(id("apple_fruiting"), VineryFruitingLeavesProperties.APPLE);
            leaves.registerType(id("cherry_fruiting"), VineryFruitingLeavesProperties.CHERRY);
        }
    }
}
