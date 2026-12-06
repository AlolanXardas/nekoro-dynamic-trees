// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;

public class DTBWGGrowthLogicKits {
   public static final GrowthLogicKit POPLAR = new PoplarLogic(BWG.id("poplar"));
   public static final GrowthLogicKit MAPLE = new MapleLogic(BWG.id("maple"));
   public static final GrowthLogicKit ASPEN = new AspenLogic(BWG.id("aspen"));
   public static final GrowthLogicKit TAPERED = new TaperedOakLogic(BWG.id("tapered"));
   public static final GrowthLogicKit DIAGONAL_PALM = new DiagonalPalmLogic(BWG.id("diagonal_palm"));
   public static final GrowthLogicKit ZELKOVA = new ZelkovaLogic(BWG.id("zelkova"));
   public static final GrowthLogicKit THIN_CONIFER = new PineLogic(BWG.id("thin_conifer"));
   public static final GrowthLogicKit MEGA_PINE = new MegaPineLogic(BWG.id("mega_pine"));
   public static final GrowthLogicKit EBONY = new EbonyLogic(BWG.id("ebony"));
   public static final GrowthLogicKit REDWOOD = new RedwoodLogic(BWG.id("redwood"));
   public static final GrowthLogicKit SMALL_REDWOOD = new SmallRedwoodLogic(BWG.id("small_redwood"));
   public static final GrowthLogicKit BAOBAB = new BaobabLogic(BWG.id("baobab"));
   public static final GrowthLogicKit VARIATE_HEIGHT = new VariateHeightLogic(BWG.id("variate_height"));
   public static final GrowthLogicKit SYTHIAN_FUNGUS = new SythianLogic(BWG.id("sythian_fungus"));
   public static final GrowthLogicKit CYPRESS = new CypressLogic(BWG.id("cypress"));
   public static final GrowthLogicKit MANGROVE = new MangroveLogic(BWG.id("mangrove"));
   public static final GrowthLogicKit TAPERED_WITHERED = new TaperedWitheredOakLogic(BWG.id("tapered_withered"));
   public static final GrowthLogicKit ANCIENT_LOGIC = new AncientLogic(BWG.id("ancient"));
   public static final GrowthLogicKit MEGA_RAINBOW_EUCALYPTUS = new MegaRainbowEucalyptusLogic(BWG.id("mega_rainbow_eucalyptus"));
   public static final GrowthLogicKit WILLOW = new WillowLogic(BWG.id("willow"));
   public static final GrowthLogicKit ARAUCARIA = new AraucariaLogic(BWG.id("araucaria"));
   public static final GrowthLogicKit TWISTING = new TwistingTreeLogic(BWG.id("twisting"));
   public static final GrowthLogicKit ETHER = new EtherTreeLogic(BWG.id("ether"));
   public static final GrowthLogicKit ENCHANTED = new EnchantedTreeLogic(BWG.id("enchanted"));

   public static void register(Registry<GrowthLogicKit> registry) {
      registry.registerAll(
         new GrowthLogicKit[]{
            POPLAR,
            MAPLE,
            ASPEN,
            TAPERED,
            DIAGONAL_PALM,
            ZELKOVA,
            THIN_CONIFER,
            MEGA_PINE,
            EBONY,
            REDWOOD,
            SMALL_REDWOOD,
            BAOBAB,
            VARIATE_HEIGHT,
            SYTHIAN_FUNGUS,
            CYPRESS,
            MANGROVE,
            TAPERED_WITHERED,
            ANCIENT_LOGIC,
            MEGA_RAINBOW_EUCALYPTUS,
            WILLOW,
            ARAUCARIA,
            TWISTING,
            ETHER,
            ENCHANTED
         }
      );
   }
}
