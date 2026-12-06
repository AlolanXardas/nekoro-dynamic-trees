// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class MapleLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Boolean> FORCE_UP_AFTER_BRANCHING = ConfigurationProperty.bool("force_up_after_branching");
   public static final ConfigurationProperty<Integer> CANOPY_DEPTH = ConfigurationProperty.integer("canopy_depth");
   public static final ConfigurationProperty<Integer> BRANCHING_HEIGHT = ConfigurationProperty.integer("branching_height");
   public static final ConfigurationProperty<Integer> ZIGZAG_UP_CHANCE = ConfigurationProperty.integer("zigzag_up_chance");

   public MapleLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
                     .with(FORCE_UP_AFTER_BRANCHING, true))
                  .with(HEIGHT_VARIATION, 4))
               .with(CANOPY_DEPTH, 3))
            .with(BRANCHING_HEIGHT, 3))
         .with(ZIGZAG_UP_CHANCE, 5);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{FORCE_UP_AFTER_BRANCHING, HEIGHT_VARIATION, CANOPY_DEPTH, BRANCHING_HEIGHT, ZIGZAG_UP_CHANCE});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      int lowestBranch = configuration.getLowestBranchHeight(context);
      int deltaYFromLowest = signal.delta.getY() - lowestBranch;
      int branchingHeight = (Integer)configuration.get(BRANCHING_HEIGHT);
      probMap[0] = 0;
      if (!signal.isInTrunk() && deltaYFromLowest >= 0 && deltaYFromLowest <= branchingHeight) {
         boolean goUp = CoordUtils.coordHashCode(context.pos(), 2) % (Integer)configuration.get(ZIGZAG_UP_CHANCE) == 0
            || signal.energy % 2.0F == 0.0F && (Boolean)configuration.get(FORCE_UP_AFTER_BRANCHING);
         probMap[1] = goUp ? 1 : 0;
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = goUp ? 0 : 1;
      } else {
         probMap[1] = (!signal.isInTrunk() || deltaYFromLowest < 0) && deltaYFromLowest < branchingHeight + configuration.get(CANOPY_DEPTH)
            ? context.species().getUpProbability()
            : 0;
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 3;
         if (!signal.isInTrunk() && signal.dir != Direction.UP) {
            int increase = signal.numTurns > 2 ? 0 : 2;
            probMap[signal.dir.ordinal()] += increase;
         }
      }

      Direction originDir = signal.dir.getOpposite();
      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
