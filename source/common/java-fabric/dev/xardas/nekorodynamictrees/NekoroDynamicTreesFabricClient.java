package dev.xardas.nekorodynamictrees;

import dev.xardas.nekorodynamictrees.plus.model.LoaderModelsPlugin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Fabric client: cutout blocks and the models Dynamic Trees for Fabric cannot read (LoaderModelsPlugin). */
public final class NekoroDynamicTreesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DeferredDynamicTrees.run();
        Setup.CUTOUT.forEach(cutout -> BlockRenderLayerMap.INSTANCE.putBlock(cutout.block().get(),
                cutout.mipped() ? RenderType.cutoutMipped() : RenderType.cutout()));
        LoaderModelsPlugin.register();
    }
}
