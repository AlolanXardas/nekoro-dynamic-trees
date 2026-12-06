// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class RedwoodLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Integer> HEIGHT_OF_CANOPY = ConfigurationProperty.integer("height_of_canopy");

   public RedwoodLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
               .with(HEIGHT_OF_CANOPY, 8))
            .with(HEIGHT_VARIATION, 18))
         .with(LOWEST_BRANCH_VARIATION, 5);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{HEIGHT_OF_CANOPY, HEIGHT_VARIATION, LOWEST_BRANCH_VARIATION});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      Species species = context.species();
      Level world = context.level();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      int radius = context.radius();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      int treeHash = CoordUtils.coordHashCode(signal.rootPos, 2);
      probMap[0] = 0;
      probMap[1] = signal.isInTrunk() ? species.getUpProbability() : 0;
      boolean branchOut = (signal.numSteps + treeHash) % 5 == 0;
      int sideTurn = signal.isInTrunk() && (!signal.isInTrunk() || !branchOut || radius <= 1) ? 0 : 2;
      int canopyHeight = species.getLowestBranchHeight() + treeHash % 8 + (Integer)configuration.get(HEIGHT_OF_CANOPY);
      if (signal.delta.getY() < canopyHeight) {
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
         probMap[2 + getHashedVariation(world, pos, 4)] = sideTurn;
      } else {
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.isInTrunk() && (!signal.isInTrunk() || signal.numSteps % 4 != 1 || radius <= 1) ? 0 : 2;
      }

      probMap[originDir.ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      if (!signal.isInTrunk() && signal.numTurns == 1 && signal.delta.distSqr(new Vec3i(0, signal.delta.getY(), 0)) <= 1.5) {
         probMap[signal.dir.getClockWise().ordinal()] = probMap[signal.dir.getCounterClockWise().ordinal()] = 0;
      }

      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Species species = context.species();
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      int signalY = signal.delta.getY();
      int treeHash = CoordUtils.coordHashCode(signal.rootPos, 2);
      int canopyHeight = species.getLowestBranchHeight() + treeHash % 8 + (Integer)configuration.get(HEIGHT_OF_CANOPY);
      float bottomSlope = 1.0F + (float)(treeHash % 10) / 4095.0F;
      if (signal.isInTrunk() && newDir != Direction.UP) {
         if (signalY < canopyHeight) {
            signal.energy = 3.0F;
         } else {
            signal.energy += 2.0F;
            signal.energy /= 3.2F;
            float maxEnergy = Math.max(2.0F, Math.min(8.2F, (float)(signalY - canopyHeight) * bottomSlope));
            signal.energy = Math.min(maxEnergy, signal.energy);
         }
      }

      return newDir;
   }

   @Override
   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getLowestBranchHeight(configuration, context)
         + (int)((double)getHashedVariation(context.level(), context.pos(), (Integer)configuration.get(LOWEST_BRANCH_VARIATION)) * 0.5);
   }
}
