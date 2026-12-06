// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;

public class DTTGrowthLogicKits {
   public static final GrowthLogicKit TALL_DECIDUOUS = new TallDeciduousLogic(NekoroDynamicTrees.id("tall_deciduous"));
   public static final GrowthLogicKit TWISTING_TREE = new TwistingTreeLogic(NekoroDynamicTrees.id("twisting_tree"));
   public static final GrowthLogicKit VARIATE_HEIGHT = new VariateHeightLogic(NekoroDynamicTrees.id("variate_height"));
   public static final GrowthLogicKit POPLAR = new PoplarLogic(NekoroDynamicTrees.id("poplar"));
   public static final GrowthLogicKit BAOBAB = new BaobabLogic(NekoroDynamicTrees.id("baobab"));

   public static void register(Registry<GrowthLogicKit> registry) {
      registry.registerAll(new GrowthLogicKit[]{TALL_DECIDUOUS, TWISTING_TREE, VARIATE_HEIGHT, POPLAR, BAOBAB});
   }
}
