// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.nodemapper.DenuderNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class RandomStrippedBranches extends GenFeature {
   public RandomStrippedBranches(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{PLACE_CHANCE});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)super.createDefaultConfiguration().with(PLACE_CHANCE, 0.2F);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      if (!context.species().getFamily().hasStrippedBranch()) {
         return false;
      } else {
         LevelAccessor level = context.level();
         BlockPos rootPos = context.pos();
         SoilBlock dirt = TreeHelper.getRooty(level.getBlockState(rootPos));
         if (dirt == null) {
            return false;
         } else {
            final Family family = context.species().getFamily();
            final float chance = (Float)configuration.get(PLACE_CHANCE);
            if (!level.isClientSide()) {
               dirt.startAnalysis(level, rootPos, new MapSignal(new NodeInspector[]{new DenuderNode(context.species(), context.species().getFamily()) {
                  public boolean run(BlockState state, LevelAccessor level, BlockPos pos, Direction fromDir) {
                     if (level.getRandom().nextFloat() >= chance) {
                        return false;
                     } else {
                        BranchBlock branch = TreeHelper.getBranch(state);
                        if (branch != null && !family.getBranch().map(other -> branch != other).orElse(false)) {
                           branch.stripBranch(state, level, pos, branch.getRadius(state));
                           return true;
                        } else {
                           return false;
                        }
                     }
                  }
               }}));
            }

            return true;
         }
      }
   }
}
