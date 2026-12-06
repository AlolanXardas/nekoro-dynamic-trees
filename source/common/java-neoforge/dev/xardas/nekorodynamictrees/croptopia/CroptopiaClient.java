package dev.xardas.nekorodynamictrees.croptopia;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the Croptopia trees: the banana sucker is drawn with holes. */
final class CroptopiaClient {
    private CroptopiaClient() { }

    static void register(IEventBus bus) {
        bus.addListener(FMLClientSetupEvent.class, event ->
                ItemBlockRenderTypes.setRenderLayer(Croptopia.BANANA_SUCKER.get(), RenderType.cutout()));
    }
}
