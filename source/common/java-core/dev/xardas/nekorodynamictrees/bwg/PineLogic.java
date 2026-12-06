// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class PineLogic extends ConiferLogic {
   public PineLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(ENERGY_DIVISOR, 10.0F))
         .with(HORIZONTAL_LIMITER, 2.0F);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      int[] probMap = context.probMap();
      GrowSignal signal = context.signal();
      probMap[0] = 0;
      probMap[1] = signal.isInTrunk() ? context.species().getUpProbability() : 0;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.isInTrunk() && (!signal.isInTrunk() || context.radius() <= 1) ? 0 : 2;
      if (signal.isInTrunk()) {
         for (Direction dir : CoordUtils.HORIZONTALS) {
            if (TreeHelper.isBranch(context.level().getBlockState(context.pos().offset(dir.getNormal())))) {
               probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
               probMap[dir.ordinal()] = 2;
               break;
            }
         }
      }

      probMap[signal.dir.getOpposite().ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      return probMap;
   }
}
