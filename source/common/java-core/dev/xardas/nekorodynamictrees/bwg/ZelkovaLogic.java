// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class ZelkovaLogic extends ConiferLogic {
   public ZelkovaLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
               .with(ENERGY_DIVISOR, 10.0F))
            .with(HORIZONTAL_LIMITER, 2.0F))
         .with(VariateHeightLogic.LOWEST_BRANCH_VARIATION, 7);
   }

   protected void registerProperties() {
      this.register(
         new ConfigurationProperty[]{ENERGY_DIVISOR, HORIZONTAL_LIMITER, HEIGHT_VARIATION, VariateHeightLogic.LOWEST_BRANCH_VARIATION, VARIATE_LOWEST_BRANCH}
      );
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      Species species = context.species();
      BlockPos pos = context.pos();
      long day = context.level().getGameTime() / 24000L;
      int month = (int)day / 30;
      return (int)(
         (float)super.getLowestBranchHeight(configuration, context) * species.biomeSuitability(context.level(), pos)
            + (float)(CoordUtils.coordHashCode(pos.above(month), 2) % (Integer)configuration.get(VariateHeightLogic.LOWEST_BRANCH_VARIATION))
      );
   }
}
