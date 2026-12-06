package dev.xardas.nekorodynamictrees.bwg;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the BWG trees: the witch hazel side branch is drawn with holes. */
final class BWGClient {
    private BWGClient() { }

    static void register(IEventBus bus) {
        bus.addListener(FMLClientSetupEvent.class, event ->
                ItemBlockRenderTypes.setRenderLayer(BWG.WITCH_HAZEL_BRANCH.get(), RenderType.cutoutMipped()));
    }
}
