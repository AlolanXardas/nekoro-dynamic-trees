// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;

public class DTTerralithGenFeatures {
   public static final GenFeature RANDOM_STRIPPED_BRANCHES = new RandomStrippedBranches(NekoroDynamicTrees.id("random_stripped_branches"));

   public static void register(Registry<GenFeature> registry) {
      registry.registerAll(new GenFeature[]{RANDOM_STRIPPED_BRANCHES});
   }
}
