// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import net.minecraft.resources.ResourceLocation;

public class DTBOPGrowthLogicKits {
   public static final GrowthLogicKit POPLAR = new PoplarLogic(BOP.id("poplar"));
   public static final GrowthLogicKit CYPRESS = new CypressLogic(BOP.id("cypress"));
   public static final GrowthLogicKit REDWOOD = new RedwoodLogic(BOP.id("redwood"));
   public static final GrowthLogicKit SMALL_REDWOOD = new SmallRedwoodLogic(BOP.id("small_redwood"));
   public static final GrowthLogicKit MAHOGANY = new MahoganyLogic(BOP.id("mahogany"));

   public static void register(Registry<GrowthLogicKit> registry) {
      registry.registerAll(new GrowthLogicKit[]{POPLAR, CYPRESS, REDWOOD, SMALL_REDWOOD, MAHOGANY});
   }
}
