package dev.xardas.nekorodynamictrees.cobblemon;

import com.dtteam.dynamictrees.block.fruit.Fruit;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cobblemon apricorn trees in all seven colors (tree pack trees_cobblemon). Based on Dynamic Trees for Cobblemon by
 * nachorhsz (MIT). Only set up when Cobblemon is loaded.
 */
public final class CobblemonTrees {
    private CobblemonTrees() { }

    public static void register() {
        Setup.types(Fruit.REGISTRY, r -> r.registerType(NekoroDynamicTrees.id("cobblemon_apricorn"), ApricornFruit.TYPE));
        // Cobblemon's own apricorn trees are off; world_gen/default.json places these in the same biomes
        Setup.pack(PackType.SERVER_DATA, "cobblemon_trees", "Cobblemon");
    }

    /** An arrow, snowball or other projectile knocks an apricorn down; called by the loader code. */
    public static void projectileHit(Projectile projectile, HitResult result) {
        if (result instanceof BlockHitResult hit) {
            var level = projectile.level();
            BlockState state = level.getBlockState(hit.getBlockPos());
            if (state.getBlock() instanceof ApricornFruitBlock apricorn) {
                apricorn.knockDown(state, level, hit.getBlockPos());
            }
        }
    }
}
