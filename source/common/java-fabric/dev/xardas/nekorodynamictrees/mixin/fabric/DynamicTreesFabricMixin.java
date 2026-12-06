package dev.xardas.nekorodynamictrees.mixin.fabric;

import com.dtteam.dynamictrees.DynamicTreesFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorodynamictrees.DeferredDynamicTrees;

/** Holds Dynamic Trees' initializer back until every mod has registered its blocks (see DeferredDynamicTrees). */
@Mixin(value = DynamicTreesFabric.class, remap = false)
public abstract class DynamicTreesFabricMixin {
    @Inject(method = "onInitialize", at = @At("HEAD"), cancellable = true)
    private void nekorodynamictrees$hold(CallbackInfo ci) {
        if (!DeferredDynamicTrees.running()) {
            DeferredDynamicTrees.hold((DynamicTreesFabric) (Object) this);
            ci.cancel();
        }
    }
}
