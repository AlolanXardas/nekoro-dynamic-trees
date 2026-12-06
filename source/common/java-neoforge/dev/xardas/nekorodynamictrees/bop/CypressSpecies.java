// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.JoCode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class CypressSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(CypressSpecies::new);
   private static final int maxDepth = 3;

   public CypressSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor level, BlockPos pos, BlockState soilBlockState) {
      boolean isAcceptableSoil = this.isAcceptableSoil(level, pos, soilBlockState);
      if (isAcceptableSoil && this.isWater(soilBlockState)) {
         for (int i = 1; i <= 3; i++) {
            BlockPos down = pos.below(i);
            BlockState downState = level.getBlockState(down);
            if (!this.isWater(downState) && this.isAcceptableSoilUnderWater(downState)) {
               return true;
            }
         }

         return false;
      } else {
         return isAcceptableSoil;
      }
   }

   public BlockPos preGeneration(LevelAccessor level, MutableBlockPos rootPosition, int radius, Direction facing, boolean worldgen, JoCode joCode) {
      if (this.isWater(level.getBlockState(rootPosition))) {
         int i;
         for (i = 1; i <= 3; i++) {
            BlockPos down = rootPosition.below(i);
            BlockState downState = level.getBlockState(down);
            if (!this.isWater(downState) && this.isAcceptableSoilUnderWater(downState)) {
               break;
            }
         }

         rootPosition.move(Direction.DOWN, i);
      }

      return super.preGeneration(level, rootPosition, radius, facing, worldgen, joCode);
   }

   public boolean isAcceptableSoilUnderWater(BlockState soilBlockState) {
      return SoilHelper.isSoilAcceptable(soilBlockState, this.soilTypeFlags | SoilHelper.getSoilFlags(new String[]{"sand_like", "mud_like"}));
   }
}
