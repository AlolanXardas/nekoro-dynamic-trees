package dev.xardas.nekorodynamictrees.plus.event;

import dev.xardas.nekorodynamictrees.plus.Plus;

import dev.xardas.nekorodynamictrees.plus.model.loader.CactusBlockModelLoader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterGeometryLoaders;

public final class BakedModelEventHandler {
   @SubscribeEvent
   public static void onModelRegistryEvent(RegisterGeometryLoaders event) {
      event.register(Plus.CACTUS, new CactusBlockModelLoader());
   }
}
