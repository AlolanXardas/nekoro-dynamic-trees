// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GenOnStoneSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(GenOnStoneSpecies::new);

   public GenOnStoneSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor level, BlockPos pos, BlockState soilBlockState) {
      return soilBlockState.is(Blocks.STONE) ? true : super.isAcceptableSoilForWorldgen(level, pos, soilBlockState);
   }

   public boolean placeRootyDirtBlock(LevelAccessor level, BlockPos rootPos, int fertility) {
      if (level.getBlockState(rootPos).is(Blocks.STONE)) {
         SoilHelper.getProperties(Blocks.GRAVEL).getBlock().ifPresent(rootyBlock -> level.setBlock(rootPos, rootyBlock.defaultBlockState(), 3));
      }

      return super.placeRootyDirtBlock(level, rootPos, fertility);
   }
}
