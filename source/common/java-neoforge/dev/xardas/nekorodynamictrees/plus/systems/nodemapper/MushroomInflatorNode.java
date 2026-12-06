package dev.xardas.nekorodynamictrees.plus.systems.nodemapper;

import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.api.treedata.TreePart;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import oshi.util.tuples.Pair;

public class MushroomInflatorNode implements NodeInspector {
   private static final int minRadiusHeightDivider = 3;
   private float radius;
   private BlockPos last;
   private BlockPos highestTrunkBlock;
   private final List<Pair<BlockPos, Integer>> capAges;
   private final int generationRadius;
   private int lastCapBranchRadius;
   private final BlockPos rootPos;
   HugeMushroomSpecies species;

   public MushroomInflatorNode(HugeMushroomSpecies species, List<Pair<BlockPos, Integer>> capAges, int genRadius, BlockPos root) {
      this.species = species;
      this.last = BlockPos.ZERO;
      this.highestTrunkBlock = null;
      this.capAges = capAges;
      this.generationRadius = genRadius;
      this.rootPos = root;
   }

   public boolean run(BlockState state, LevelAccessor level, BlockPos pos, Direction fromDir) {
      BranchBlock branch = TreeHelper.getBranch(state);
      if (branch != null) {
         this.radius = (float)this.species.getFamily().getPrimaryThickness();
         if (this.highestTrunkBlock == null && !TreeHelper.isBranch(level.getBlockState(pos.above()))) {
            this.highestTrunkBlock = pos;
         }
      }

      return false;
   }

   public boolean returnRun(BlockState state, LevelAccessor level, BlockPos pos, Direction fromDir) {
      BlockPos dist = pos.subtract(this.last);
      if (dist.getX() * dist.getX() + dist.getY() * dist.getY() + dist.getZ() * dist.getZ() != 1
         && DynamicCapCenterBlock.canCapReplace(level.getBlockState(pos.above()))) {
         int height = pos.subtract(this.rootPos).getY();
         int maxAge = Math.min(Math.min(Math.min(this.species.getCapProperties().getMaxAge(this.species), 8), height), this.generationRadius);
         int minAge = Math.max(0, height / 3);
         int capAge = minAge + CoordUtils.coordHashCode(new BlockPos(pos.getX(), 0, pos.getZ()), 3) % (Math.abs(maxAge - minAge) + 1);
         this.lastCapBranchRadius = Math.min(this.species.getFamily().getPrimaryThickness() + capAge, this.species.getMaxBranchRadius());
         this.radius = (float)this.lastCapBranchRadius;
         this.capAges.add(new Pair(pos.above(), capAge));
      }

      BranchBlock branch = TreeHelper.getBranch(state);
      if (branch != null) {
         float areaAccum = this.radius * this.radius;
         boolean isTwig = true;

         for (Direction dir : Direction.values()) {
            if (!dir.equals(fromDir)) {
               BlockPos dPos = pos.relative(dir);
               if (dPos.equals(this.last)) {
                  isTwig = false;
               } else {
                  BlockState deltaBlockState = level.getBlockState(dPos);
                  TreePart treepart = TreeHelper.getTreePart(deltaBlockState);
                  if (branch.isSameTree(treepart)) {
                     int branchRadius = treepart.getRadius(deltaBlockState);
                     areaAccum += (float)(branchRadius * branchRadius);
                  }
               }
            }
         }

         if (isTwig) {
            branch.setRadius(level, pos, (int)this.radius, null);
         } else {
            this.radius = (float)Math.sqrt((double)areaAccum) + this.species.getTapering() * this.species.getWorldGenTaperingFactor();
            int maxRadius = this.species.getMaxBranchRadius();
            if (this.radius > (float)maxRadius) {
               this.radius = (float)maxRadius;
            }

            if (this.highestTrunkBlock != null) {
               int blockRadius = 8;
               boolean isInTrunk = pos.getX() == this.highestTrunkBlock.getX()
                  && pos.getY() <= this.highestTrunkBlock.getY()
                  && pos.getZ() == this.highestTrunkBlock.getZ();
               if (this.radius > (float)blockRadius && !isInTrunk) {
                  this.radius = (float)blockRadius;
               }
            }

            float secondaryThickness = (float)Math.min(this.lastCapBranchRadius + 1, this.species.getMaxBranchRadius());
            if (this.radius < secondaryThickness) {
               this.radius = secondaryThickness;
            }

            branch.setRadius(level, pos, (int)Math.floor((double)this.radius), null);
         }

         this.last = pos;
      }

      return false;
   }
}
