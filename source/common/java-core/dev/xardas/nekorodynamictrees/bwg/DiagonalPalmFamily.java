// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.branch.BasicBranchBlock;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.branch.ThickBranchBlock;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.family.PalmFamily;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class DiagonalPalmFamily extends PalmFamily {
   public static final EntryType<Family> TYPE = TypedRegistry.newType(DiagonalPalmFamily::new);

   public DiagonalPalmFamily(ResourceLocation name) {
      super(name);
   }

   protected BranchBlock createBranchBlock(ResourceLocation name) {
      BasicBranchBlock branch = (BasicBranchBlock)(this.isThick() ? new ThickBranchBlock(name, this.getProperties()) {
         public GrowSignal growIntoAir(Level world, BlockPos pos, GrowSignal signal, int fromRadius) {
            return DiagonalPalmFamily.growIntoAir(world, pos, signal, fromRadius, this);
         }
      } : new BasicBranchBlock(name, this.getProperties()) {
         public GrowSignal growIntoAir(Level world, BlockPos pos, GrowSignal signal, int fromRadius) {
            return DiagonalPalmFamily.growIntoAir(world, pos, signal, fromRadius, this);
         }
      });
      if (this.isFireProof()) {
         branch.setFireSpreadSpeed(0).setFlammability(0);
      }

      return branch;
   }

   private static GrowSignal growIntoAir(Level world, BlockPos pos, GrowSignal signal, int fromRadius, BranchBlock branchBlock) {
      Species species = signal.getSpecies();
      DynamicLeavesBlock leaves = (DynamicLeavesBlock)species.getLeavesBlock().orElse(null);
      if (leaves != null) {
         if (fromRadius != branchBlock.getFamily().getPrimaryThickness()) {
            return leaves.branchOut(world, pos, signal);
         }

         if (BranchBlock.isNextToBranch(world, pos, signal.dir.getOpposite())) {
            signal.success = false;
            return signal;
         }

         signal.success = leaves.growLeavesIfLocationIsSuitable(world, species.getLeavesProperties(), pos.above(), 0) != 0;
         if (signal.success) {
            return leaves.branchOut(world, pos, signal);
         }
      } else {
         if (BranchBlock.isNextToBranch(world, pos, signal.dir.getOpposite())) {
            signal.success = false;
            return signal;
         }

         branchBlock.setRadius(world, pos, branchBlock.getFamily().getPrimaryThickness(), null);
         signal.radius = (float)branchBlock.getFamily().getSecondaryThickness();
         signal.success = true;
      }

      return signal;
   }
}
