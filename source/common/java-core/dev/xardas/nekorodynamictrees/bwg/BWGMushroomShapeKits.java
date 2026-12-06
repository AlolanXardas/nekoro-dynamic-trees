// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.Registry;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;

public class BWGMushroomShapeKits {
   public static final MushroomShapeKit LINEAR_MUSHROOM_SHAPE = new LinearShape(BWG.id("linear"));

   public static void register(Registry<MushroomShapeKit> registry) {
      registry.register(LINEAR_MUSHROOM_SHAPE);
   }
}
