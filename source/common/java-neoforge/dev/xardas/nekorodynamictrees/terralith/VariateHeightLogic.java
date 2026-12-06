// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class VariateHeightLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Integer> LOWEST_BRANCH_VARIATION = ConfigurationProperty.integer("lowest_branch_variation");

   public VariateHeightLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(HEIGHT_VARIATION, 6);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{HEIGHT_VARIATION});
   }

   public static int getHashedVariation(LevelAccessor world, BlockPos pos, int heightVariation) {
      long day = world.dayTime() / 24000L;
      int month = (int)day / 30;
      return CoordUtils.coordHashCode(pos.above(month), 2) % heightVariation;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      Level world = context.level();
      BlockPos pos = context.pos();
      return super.getEnergy(configuration, context) * context.species().biomeSuitability(world, pos)
         + (float)getHashedVariation(world, pos, (Integer)configuration.get(HEIGHT_VARIATION));
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getLowestBranchHeight(configuration, context)
         + getHashedVariation(context.level(), context.pos(), (Integer)configuration.get(HEIGHT_VARIATION));
   }
}
