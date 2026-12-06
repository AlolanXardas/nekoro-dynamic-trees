package dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.registry.Registry;


public class MushroomShapeKits {
   public static final MushroomShapeKit BELL_MUSHROOM_SHAPE = new BellShape(Plus.location("bell"));

   public static void register(Registry<MushroomShapeKit> registry) {
      registry.register(BELL_MUSHROOM_SHAPE);
   }
}
