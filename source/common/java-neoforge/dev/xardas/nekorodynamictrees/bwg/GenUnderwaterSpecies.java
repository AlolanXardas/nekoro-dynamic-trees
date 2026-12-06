// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.JoCode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class GenUnderwaterSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(GenUnderwaterSpecies::new);
   private static final int maxDepth = 7;

   public GenUnderwaterSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor world, BlockPos pos, BlockState soilBlockState) {
      boolean isAcceptableSoil = this.isAcceptableSoil(world, pos, soilBlockState);
      if (isAcceptableSoil && this.isWater(soilBlockState)) {
         for (int i = 1; i <= 7; i++) {
            BlockPos down = pos.below(i);
            BlockState downState = world.getBlockState(down);
            if (!this.isWater(downState) && this.isAcceptableSoilForWorldgen(downState)) {
               return true;
            }
         }

         return false;
      } else {
         return isAcceptableSoil;
      }
   }

   public BlockPos preGeneration(LevelAccessor world, MutableBlockPos rootPos, int radius, Direction facing, boolean worldGen, JoCode joCode) {
      if (this.isWater(world.getBlockState(rootPos))) {
         for (int i = 1; i <= 7; i++) {
            rootPos.move(Direction.DOWN);
            BlockState downState = world.getBlockState(rootPos);
            if (!this.isWater(downState) && this.isAcceptableSoilForWorldgen(downState)) {
               break;
            }
         }
      }

      return super.preGeneration(world, rootPos, radius, facing, worldGen, joCode);
   }
}
