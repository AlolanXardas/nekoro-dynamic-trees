// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class PoplarLogic extends VariateHeightLogic {
   public PoplarLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      int[] probMap = context.probMap();
      GrowSignal signal = context.signal();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = signal.isInTrunk() ? 0 : 1;
      probMap[1] = signal.isInTrunk() ? 4 : 1;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = (signal.isInTrunk() && signal.numSteps % 2 == 0 || !signal.isInTrunk()) && signal.energy < 8.0F
         ? 2
         : 0;
      probMap[originDir.ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      if (signal.isInTrunk() && newDir != Direction.UP) {
         if (signal.energy >= 4.0F) {
            signal.energy = 1.8F;
         } else if (signal.energy < 5.0F) {
            signal.energy = 0.8F;
         } else {
            signal.energy = 0.0F;
         }
      }

      return newDir;
   }
}
