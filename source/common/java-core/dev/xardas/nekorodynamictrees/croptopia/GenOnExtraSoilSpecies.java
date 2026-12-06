// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GenOnExtraSoilSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(GenOnExtraSoilSpecies::new);
   private Block extraSoil = Blocks.STONE;
   private Block soilReplacement = Blocks.GRAVEL;

   public GenOnExtraSoilSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public void setExtraSoil(Block extraSoil) {
      this.extraSoil = extraSoil;
   }

   public void setSoilReplacement(Block soilReplacement) {
      this.soilReplacement = soilReplacement;
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor world, BlockPos pos, BlockState soilBlockState) {
      return soilBlockState.is(this.extraSoil) ? true : super.isAcceptableSoilForWorldgen(world, pos, soilBlockState);
   }

   public boolean placeRootyDirtBlock(LevelAccessor world, BlockPos rootPos, int fertility) {
      if (world.getBlockState(rootPos).is(this.extraSoil)) {
         SoilHelper.getProperties(this.soilReplacement).getBlock().ifPresent(rootyBlock -> world.setBlock(rootPos, rootyBlock.defaultBlockState(), 3));
      }

      return super.placeRootyDirtBlock(world, rootPos, fertility);
   }
}
