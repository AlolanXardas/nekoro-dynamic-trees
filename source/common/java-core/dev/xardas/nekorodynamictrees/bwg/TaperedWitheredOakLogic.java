// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class TaperedWitheredOakLogic extends ConiferLogic {
   public TaperedWitheredOakLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
               .with(ENERGY_DIVISOR, 6.0F))
            .with(HORIZONTAL_LIMITER, 6.0F))
         .with(HEIGHT_VARIATION, 7);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      Species species = context.species();
      LevelAccessor world = context.level();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      int radius = context.radius();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      int treeHash = CoordUtils.coordHashCode(signal.rootPos, 2);
      probMap[0] = 0;
      probMap[1] = signal.isInTrunk() ? species.getUpProbability() : 1;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
      int lowestBranch = species.getLowestBranchHeight();
      int height = lowestBranch * 2 + treeHash % 7829 % 3;
      if (signal.delta.getY() >= height) {
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.isInTrunk() && radius <= 1 ? 0 : 2;
         probMap[originDir.ordinal()] = 0;
         probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      } else if (signal.delta.getY() == lowestBranch) {
         if (!signal.isInTrunk()) {
            probMap[1] = signal.energy >= 2.0F ? 0 : 1;
            probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.energy >= 3.0F ? 0 : 1;
            probMap[originDir.ordinal()] = 1;
         } else {
            int sideHash = treeHash % 16;
            probMap[2] = sideHash % 2 < 1 ? 1 : 0;
            probMap[3] = sideHash % 4 < 2 ? 1 : 0;
            probMap[4] = sideHash % 8 < 4 ? 1 : 0;
            probMap[5] = sideHash < 8 ? 1 : 0;
         }
      }

      probMap[originDir.ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Species species = context.species();
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      if (signal.delta.getY() == species.getLowestBranchHeight() && signal.isInTrunk() && newDir != Direction.UP) {
         signal.energy = 5.0F;
      }

      return newDir;
   }
}
