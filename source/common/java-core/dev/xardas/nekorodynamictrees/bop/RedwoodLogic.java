// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.treedata.TreePart;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import com.dtteam.dynamictrees.utility.MathUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RedwoodLogic extends GrowthLogicKit {
   public RedwoodLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Level level = context.level();
      BlockPos pos = context.pos();
      Species species = context.species();
      GrowSignal signal = context.signal();
      Direction originDir = signal.dir.getOpposite();
      int signalY = signal.delta.getY();
      if (signal.numSteps + 1 <= configuration.getLowestBranchHeight(context)) {
         return Direction.UP;
      } else {
         int[] probMap = new int[6];
         probMap[Direction.UP.ordinal()] = signal.dir != Direction.DOWN ? species.getUpProbability() : 0;
         probMap[signal.dir.ordinal()] += species.getProbabilityForCurrentDir();
         int radius = context.branch().getRadius(level.getBlockState(pos));
         if (signal.delta.getY() < configuration.getLowestBranchHeight(context) - 3) {
            int treeHash = this.getHashedVariation(level, signal.rootPos, 2);
            int posHash = this.getHashedVariation(level, pos, 2);
            int hashMod = signalY < 7 ? 3 : 11;
            boolean sideTurn = !signal.isInTrunk() || signal.isInTrunk() && (signal.numSteps + treeHash) % hashMod == 0 && radius > 1;
            if (!sideTurn) {
               return Direction.UP;
            }

            probMap[2 + posHash % 4] = 1;
         }

         for (Direction dir : Direction.values()) {
            if (!dir.equals(originDir)) {
               BlockPos deltaPos = pos.offset(dir.getNormal());
               if (signalY >= configuration.getLowestBranchHeight(context)) {
                  BlockState deltaBlockState = level.getBlockState(deltaPos);
                  TreePart treePart = TreeHelper.getTreePart(deltaBlockState);
                  probMap[dir.ordinal()] += treePart.probabilityForBlock(deltaBlockState, level, deltaPos, context.branch());
               }
            }
         }

         probMap = configuration.populateDirectionProbabilityMap(
            new DirectionManipulationContext(
               level,
               context.pos(),
               context.species(),
               context.branch(),
               context.signal(),
               context.branch().getRadius(level.getBlockState(context.pos())),
               probMap
            )
         );
         int choice = MathUtils.selectRandomFromDistribution(signal.rand, probMap);
         return this.newDirectionSelected(configuration, context, Direction.values()[choice != -1 ? choice : 1]);
      }
   }

   private Direction newDirectionSelected(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context, Direction newDir) {
      GrowSignal signal = context.signal();
      if (signal.isInTrunk() && newDir != Direction.UP) {
         int signalY = signal.delta.getY();
         if (signalY < configuration.getLowestBranchHeight(context)) {
            signal.energy = 0.9F + (1.0F - (float)signalY / (float)configuration.getLowestBranchHeight(context)) * 3.7F;
         } else {
            signal.energy += 5.0F;
            signal.energy /= 4.8F;
            if (signal.energy > 5.8F) {
               signal.energy = 5.8F;
            }
         }
      }

      return newDir;
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = 0;
      probMap[1] = !signal.isInTrunk() && signal.delta.getY() < configuration.getLowestBranchHeight(context) ? 1 : context.species().getUpProbability();
      probMap[originDir.ordinal()] = 0;
      if (signal.numTurns == 1 && signal.delta.distSqr(new Vec3i(0, signal.delta.getY(), 0)) == 1.0) {
         probMap[1] = 0;
      }

      return probMap;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      Level level = context.level();
      BlockPos pos = context.pos();
      Species species = context.species();
      return species.getSignalEnergy() * species.biomeSuitability(level, pos) + this.getHashedVariation(level, pos, 2, 16);
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      Level level = context.level();
      BlockPos pos = context.pos();
      return (int)(
         ((float)super.getLowestBranchHeight(configuration, context) + this.getHashedVariation(level, pos, 2, 16) * 0.5F)
            * context.species().biomeSuitability(level, pos)
      );
   }

   private int getHashedVariation(Level level, BlockPos pos, int readyMade) {
      long day = level.getGameTime() / 24000L;
      int month = (int)day / 30;
      return CoordUtils.coordHashCode(pos.above(month), readyMade);
   }

   private float getHashedVariation(Level level, BlockPos pos, int readyMade, Integer mod) {
      return (float)(this.getHashedVariation(level, pos, readyMade) % mod);
   }
}
