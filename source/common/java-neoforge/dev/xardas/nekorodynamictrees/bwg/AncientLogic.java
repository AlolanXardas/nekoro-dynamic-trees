// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class AncientLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Float> CANOPY_ENERGY = ConfigurationProperty.floatProperty("canopy_energy");

   public AncientLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
               .with(CANOPY_ENERGY, 8.0F))
            .with(HEIGHT_VARIATION, 5))
         .with(LOWEST_BRANCH_VARIATION, 3);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CANOPY_ENERGY, HEIGHT_VARIATION, LOWEST_BRANCH_VARIATION});
   }

   private void branchTwisting(Level world, BlockPos pos, GrowSignal signal, int[] probMap) {
      boolean allowUp = signal.numTurns != 1 || signal.delta.distSqr(new Vec3i(0, signal.delta.getY(), 0)) != 1.0;
      boolean found = false;

      for (Direction dir : Direction.values()) {
         if (dir != signal.dir.getOpposite() && (allowUp || dir != Direction.UP) && TreeHelper.isBranch(world.getBlockState(pos.offset(dir.getNormal())))) {
            probMap[dir.ordinal()] = 1;
            found = true;
         }
      }

      if (!found) {
         if (allowUp) {
            probMap[1] = 1;
         }

         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 1;
      }
   }

   private void darkOakCanopy(GrowSignal signal, int[] probMap) {
      probMap[Direction.UP.get3DDataValue()] = 4;
      if (!signal.isInTrunk()) {
         probMap[Direction.UP.get3DDataValue()] = 0;
         probMap[Direction.DOWN.get3DDataValue()] = 0;
         int var10001 = signal.dir.ordinal();
         probMap[var10001] = (int)((double)probMap[var10001] * 0.35);
      }

      float spreadPush = 1.5F;

      for (Direction dir : CoordUtils.HORIZONTALS) {
         int var16 = dir.ordinal();
         probMap[var16] = (int)((float)probMap[var16] * spreadPush);
      }

      if (signal.numTurns == 1 && signal.delta.distSqr(new Vec3i(0, signal.delta.getY(), 0)) == 1.0) {
         for (Direction dir : CoordUtils.HORIZONTALS) {
            if (signal.dir != dir) {
               probMap[dir.ordinal()] = 0;
            }
         }
      }

      if (signal.isInTrunk()) {
         for (Direction dirx : CoordUtils.HORIZONTALS) {
            if (probMap[dirx.ordinal()] >= 7) {
               probMap[dirx.ordinal()] = 2;
            }
         }
      }
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Level world = context.level();
      BlockPos pos = context.pos();
      Species species = context.species();
      Direction originDir = signal.dir.getOpposite();
      int treeHash = CoordUtils.coordHashCode(signal.rootPos, 2);
      probMap[0] = 0;
      if (signal.energy > (Float)configuration.get(CANOPY_ENERGY)) {
         probMap[1] = species.getUpProbability();
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
         if (signal.isInTrunk()) {
            if (signal.delta.getY() <= configuration.getLowestBranchHeight(context) + 1) {
               int sideHash = treeHash % 16;
               probMap[2] = sideHash % 2 < 1 ? 1 : 0;
               probMap[3] = sideHash % 4 < 2 ? 1 : 0;
               probMap[4] = sideHash % 8 < 4 ? 1 : 0;
               probMap[5] = sideHash < 8 ? 1 : 0;
            }
         } else {
            this.branchTwisting(world, pos, signal, probMap);
         }
      } else {
         this.darkOakCanopy(signal, probMap);
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Direction newDir = super.selectNewDirection(configuration, context);
      GrowSignal signal = context.signal();
      if (signal.isInTrunk() && newDir != Direction.UP) {
         signal.energy = Math.min(signal.energy, (Float)configuration.get(CANOPY_ENERGY) + 3.5F);
      }

      return newDir;
   }

   @Override
   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getLowestBranchHeight(configuration, context)
         + getHashedVariation(context.level(), context.pos(), (Integer)configuration.get(LOWEST_BRANCH_VARIATION));
   }
}
