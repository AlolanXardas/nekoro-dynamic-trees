package dev.xardas.nekorodynamictrees.mixin.fabric;

import com.dtteam.dynamictrees.DynamicTreesFabricClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorodynamictrees.DeferredDynamicTrees;

/** Dynamic Trees' client setup needs its blocks: its held-back initializer runs first. */
@Mixin(value = DynamicTreesFabricClient.class, remap = false)
public abstract class DynamicTreesFabricClientMixin {
    @Inject(method = "onInitializeClient", at = @At("HEAD"))
    private void nekorodynamictrees$runDynamicTrees(CallbackInfo ci) {
        DeferredDynamicTrees.run();
    }
}
