package dev.xardas.nekorodynamictrees.mixin.fabric;

import com.dtteam.dynamictrees.event.handler.ModEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorodynamictrees.NekoroDynamicTreesFabric;

/** Dynamic Trees for Fabric reads the tree packs at the end of RegisterEvents. */
@Mixin(value = ModEventHandler.class, remap = false)
public abstract class ModEventHandlerMixin {
    @Inject(method = "RegisterEvents", at = @At("TAIL"))
    private static void nekorodynamictrees$afterTrees(CallbackInfo ci) {
        NekoroDynamicTreesFabric.afterTrees();
    }
}
