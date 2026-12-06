// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class MegaPineLogic extends ConiferLogic {
   public MegaPineLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(ENERGY_DIVISOR, 3.5F);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      int absDistance = Math.max(Math.abs(signal.delta.getX()), Math.abs(signal.delta.getZ()));
      if (signal.isInTrunk()) {
         probMap[0] = 0;
         probMap[1] = context.species().getUpProbability();
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.numSteps % 3 == 1 && context.radius() > 1 ? 1 : 0;
      } else {
         if (absDistance == 1) {
            int[] prob = new int[]{0, 0, 0, 0, 0, 0};
            prob[signal.dir.ordinal()] = 1;
            return prob;
         }

         boolean isBranchAbove = TreeHelper.isBranch(context.level().getBlockState(pos.above())) || Math.abs(CoordUtils.coordHashCode(pos, 2)) % 4 == 0;
         probMap[1] = 0;
         probMap[0] = !isBranchAbove ? 1 : 0;
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = isBranchAbove ? 1 : 0;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
