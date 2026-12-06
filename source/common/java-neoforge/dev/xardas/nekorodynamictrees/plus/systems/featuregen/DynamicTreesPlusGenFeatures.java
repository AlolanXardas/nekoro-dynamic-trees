package dev.xardas.nekorodynamictrees.plus.systems.featuregen;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;


public class DynamicTreesPlusGenFeatures {
   public static final GenFeature CACTUS_CLONES = new CactusClonesGenFeature(Plus.location("cactus_clones"));
   public static final GenFeature CACTUS_FRUIT = new CactusFruitGenFeature(Plus.location("cactus_fruit"));

   public static void registerGenFeatures(RegistryEvent<GenFeature> event) {
      event.getRegistry().registerAll(new GenFeature[]{CACTUS_CLONES, CACTUS_FRUIT});
   }
}
