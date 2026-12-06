package dev.xardas.nekorodynamictrees.plus.systems.growthlogic;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.resources.ResourceLocation;

public class StraightLogic extends GrowthLogicKit {
   public StraightLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{HEIGHT_VARIATION});
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(HEIGHT_VARIATION, 5);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      return new int[]{0, 1, 0, 0, 0, 0};
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      long day = context.level().getGameTime() / 24000L;
      int month = (int)day / 30;
      return context.species().getSignalEnergy() * context.species().biomeSuitability(context.level(), context.pos())
         + (float)(CoordUtils.coordHashCode(context.pos().above(month), 2) % (Integer)configuration.get(HEIGHT_VARIATION));
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getLowestBranchHeight(configuration, context);
   }
}
