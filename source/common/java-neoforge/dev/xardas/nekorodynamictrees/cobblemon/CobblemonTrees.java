package dev.xardas.nekorodynamictrees.cobblemon;

import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;

import dev.xardas.nekorodynamictrees.BuiltInPacks;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * Cobblemon apricorn trees in all seven colors (tree pack trees_cobblemon). Based on Dynamic Trees for Cobblemon by
 * nachorhsz (MIT). Only set up when Cobblemon is loaded.
 */
public final class CobblemonTrees {
    private CobblemonTrees() { }

    public static void register(IEventBus bus) {
        bus.addListener(CobblemonTrees::registerTypes);
        // Cobblemon's own apricorn trees are off; world_gen/default.json places these in the same biomes
        BuiltInPacks.add(bus, PackType.SERVER_DATA, "cobblemon_trees", "Cobblemon");
        NeoForge.EVENT_BUS.addListener(CobblemonTrees::projectileHit);
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Fruit.class)) {
            ((TypeRegistryEvent<Fruit>) event).registerType(NekoroDynamicTrees.id("cobblemon_apricorn"), ApricornFruit.TYPE);
        }
    }

    /** An arrow, snowball or other projectile knocks an apricorn down. */
    private static void projectileHit(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof BlockHitResult hit) {
            var level = event.getProjectile().level();
            BlockState state = level.getBlockState(hit.getBlockPos());
            if (state.getBlock() instanceof ApricornFruitBlock apricorn) {
                apricorn.knockDown(state, level, hit.getBlockPos());
            }
        }
    }
}
