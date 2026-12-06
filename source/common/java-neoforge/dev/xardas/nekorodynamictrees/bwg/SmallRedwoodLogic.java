// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class SmallRedwoodLogic extends ConiferLogic {
   public SmallRedwoodLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(HEIGHT_VARIATION, 6);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      Species species = context.species();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      int treeHash = CoordUtils.coordHashCode(signal.rootPos, 2);
      probMap[0] = 0;
      probMap[1] = signal.isInTrunk() ? species.getUpProbability() : 0;
      int canopyHeight = species.getLowestBranchHeight() + 4;
      if (signal.delta.getY() == species.getLowestBranchHeight()) {
         int sideHash = treeHash % 16;
         probMap[2] = sideHash % 2 < 1 ? 1 : 0;
         probMap[3] = sideHash % 4 < 2 ? 1 : 0;
         probMap[4] = sideHash % 8 < 4 ? 1 : 0;
         probMap[5] = sideHash < 8 ? 1 : 0;
      } else if (signal.delta.getY() < canopyHeight) {
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
      } else {
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.isInTrunk() && (!signal.isInTrunk() || signal.numSteps % 2 != 1 || context.radius() <= 1)
            ? 0
            : 2;
      }

      probMap[originDir.ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      if (signal.isInTrunk() && newDir != Direction.UP && signal.delta.getY() < configuration.getLowestBranchHeight(context) + 3) {
         signal.energy = 2.0F;
      }

      return newDir;
   }
}
