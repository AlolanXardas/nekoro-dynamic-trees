// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class AspenLogic extends VariateHeightLogic {
   public AspenLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(HEIGHT_VARIATION, 3);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      int radius = context.radius();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = signal.isInTrunk() ? 0 : 1;
      probMap[1] = signal.isInTrunk() ? 4 : 1;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
      if (signal.isInTrunk()) {
         if (radius > 1) {
            int directionSelection = Math.abs(CoordUtils.coordHashCode(context.pos(), 2)) % 4;
            probMap[2 + directionSelection] = signal.numSteps % 2 == 0 ? 3 : 0;
         }
      } else {
         if (radius < 3) {
            probMap[0] = 0;
            probMap[1] = 0;
         }

         probMap[signal.dir.ordinal()] += signal.numTurns == 1 ? 2 : 1;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      if (signal.isInTrunk() && newDir != Direction.UP) {
         float energyAddition = (float)(CoordUtils.coordHashCode(signal.rootPos.offset(signal.delta), 1) % 1000) / 1000.0F * 2.0F;
         signal.energy = 1.0F + energyAddition;
      }

      return newDir;
   }
}
