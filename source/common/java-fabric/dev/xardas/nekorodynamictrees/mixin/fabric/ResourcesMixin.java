package dev.xardas.nekorodynamictrees.mixin.fabric;

import com.dtteam.dynamictrees.treepack.Resources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorodynamictrees.TreePacks;

/** The tree packs of this mod come after the mod packs Dynamic Trees found (they override some of its files). */
@Mixin(value = Resources.class, remap = false)
public abstract class ResourcesMixin {
    @Inject(method = "setupTreesResourceManager", at = @At(value = "INVOKE",
            target = "Lcom/dtteam/dynamictrees/treepack/Resources;registerFlatTreePack()V"))
    private static void nekorodynamictrees$addTreePacks(CallbackInfo ci) {
        TreePacks.add();
    }
}
