// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class WillowLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Integer> CANOPY_DEPTH = ConfigurationProperty.integer("canopy_depth");

   public WillowLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(CANOPY_DEPTH, 4)).with(HEIGHT_VARIATION, 8);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CANOPY_DEPTH, HEIGHT_VARIATION});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[Direction.DOWN.ordinal()] = 2;
      int lowestBranch = configuration.getLowestBranchHeight(context);
      if (signal.delta.getY() >= lowestBranch + (Integer)configuration.get(CANOPY_DEPTH)) {
         probMap[Direction.UP.ordinal()] = 0;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
