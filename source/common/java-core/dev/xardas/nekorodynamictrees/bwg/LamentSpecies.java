// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.sapling.DynamicSaplingBlock;
import com.dtteam.dynamictrees.item.Seed;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class LamentSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(LamentSpecies::new);
   private Species altSpecies = Species.NULL_SPECIES;

   public void setAltSpecies(Species altSpecies) {
      if (altSpecies != this) {
         this.altSpecies = altSpecies;
      }
   }

   public LamentSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public boolean generate(DynamicTreeGenerationContext context) {
      LevelAccessor level = context.level();
      BlockPos rootPos = context.rootPos();
      return this.altSpecies.isAcceptableSoilForWorldgen(level, rootPos, level.getBlockState(rootPos))
         ? this.altSpecies.generate(context)
         : super.generate(context);
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor level, BlockPos pos, BlockState soilBlockState) {
      return super.isAcceptableSoilForWorldgen(level, pos, soilBlockState) || this.altSpecies.isAcceptableSoilForWorldgen(level, pos, soilBlockState);
   }

   public boolean isAcceptableSoil(LevelReader level, BlockPos pos, BlockState soilBlockState) {
      return super.isAcceptableSoil(level, pos, soilBlockState) || this.altSpecies.isAcceptableSoil(level, pos, soilBlockState);
   }

   protected boolean transitionToTree(Level level, BlockPos pos, Family family) {
      return this.altSpecies.isAcceptableSoil(level, pos.below(), level.getBlockState(pos.below()))
         ? this.altSpecies.transitionToTree(level, pos)
         : super.transitionToTree(level, pos, family);
   }

   public Species generateSeed() {
      return (Species)(this.shouldGenerateSeed() && this.seed == null
         ? this.setSeed(RegistryHandler.addItem(this.getSeedName(), () -> new Seed(this, new Properties().fireResistant()) {
            }))
         : this);
   }

   public boolean plantSapling(LevelAccessor level, BlockPos pos, boolean locationOverride) {
      FluidState fluidState = level.getFluidState(pos);
      FluidState fluidStateUp = level.getFluidState(pos.above());
      DynamicSaplingBlock sapling = (DynamicSaplingBlock)this.getSapling().orElse(null);
      return sapling != null && fluidState.getType() == Fluids.LAVA && fluidStateUp.getType() == Fluids.EMPTY
         ? super.plantSapling(level, pos.above(), locationOverride)
         : super.plantSapling(level, pos, locationOverride);
   }
}
