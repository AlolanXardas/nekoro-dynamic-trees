package dev.xardas.nekorodynamictrees.mixin.fabric;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorodynamictrees.Parts;
import dev.xardas.nekorodynamictrees.cobblemon.CobblemonTrees;

/** An arrow, snowball or other projectile knocks an apricorn down (Fabric API has no event for it). */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    @Inject(method = "onHit", at = @At("HEAD"))
    private void nekorodynamictrees$knockApricorn(HitResult result, CallbackInfo ci) {
        if (Parts.active("cobblemon")) {
            CobblemonTrees.projectileHit((Projectile) (Object) this, result);
        }
    }
}
