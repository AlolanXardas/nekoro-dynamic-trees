package dev.xardas.nekorodynamictrees.mixin;

import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.HugeMushroomGenFeature;
import com.dtteam.dynamictrees.tree.species.Species;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dynamic Trees puts vanilla huge mushrooms next to dark oaks (huge_mushroom, huge_mushroom_undergrowth) only while
 * Dynamic Trees Plus is missing. This mod brings the dynamic huge mushrooms of Dynamic Trees Plus, so the vanilla
 * ones stay off, as with Dynamic Trees Plus.
 */
@Mixin(value = HugeMushroomGenFeature.class, remap = false)
public abstract class HugeMushroomGenFeatureMixin {
    @Inject(method = "shouldApply", at = @At("HEAD"), cancellable = true)
    private void nekorodynamictrees$noVanillaMushrooms(Species species, GenFeatureConfiguration configuration,
            CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
