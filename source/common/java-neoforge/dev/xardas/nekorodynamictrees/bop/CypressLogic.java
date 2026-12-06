// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class CypressLogic extends GrowthLogicKit {
   public CypressLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      if (signal.isInTrunk()) {
         int sideProb = 2;
         Direction branchSide = null;
         if (signal.energy >= 6.0F) {
            if (signal.numSteps % 3 == 0) {
               for (Direction dir : CoordUtils.HORIZONTALS) {
                  if (TreeHelper.isBranch(context.level().getBlockState(context.pos().offset(dir.getNormal())))) {
                     sideProb = 0;
                     branchSide = dir;
                  }
               }
            } else {
               sideProb = 0;
            }
         }

         probMap[2] = probMap[3] = probMap[4] = probMap[5] = sideProb;
         if (branchSide != null) {
            probMap[branchSide.ordinal()] = 2;
         }
      }

      probMap[0] = 0;
      probMap[signal.dir.getOpposite().ordinal()] = 0;
      return probMap;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      Level level = context.level();
      BlockPos rootPos = context.pos();
      Species species = context.species();
      return species.getSignalEnergy()
         + (float)this.getLowestBranchHeight(configuration, context) * (1.5F + this.getHashedVariation(level, rootPos, 10) / 20.0F);
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (int)((float)super.getLowestBranchHeight(configuration, context) + this.getHashedVariation(context.level(), context.pos(), 9));
   }

   private float getHashedVariation(Level level, BlockPos pos, int mod) {
      long day = level.getGameTime() / 24000L;
      int month = (int)day / 30;
      return (float)(CoordUtils.coordHashCode(pos.above(month), 2) % mod);
   }
}
