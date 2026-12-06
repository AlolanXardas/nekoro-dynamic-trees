// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class EbonyLogic extends GrowthLogicKit {
   public EbonyLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(HEIGHT_VARIATION, 10);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{HEIGHT_VARIATION});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      Species species = context.species();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = species.getUpProbability();
      probMap[1] = signal.isInTrunk() && signal.energy > (float)configuration.getLowestBranchHeight(context) ? 0 : probMap[0];
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = 4;
      if (!signal.isInTrunk()) {
         probMap[signal.dir.ordinal()] += 2;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
