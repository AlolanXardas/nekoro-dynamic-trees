// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class MegaRainbowEucalyptusLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Float> CANOPY_HEIGHT_FACTOR = ConfigurationProperty.floatProperty("canopy_height_factor");
   public static final ConfigurationProperty<Float> SPLIT_HEIGHT_FACTOR = ConfigurationProperty.floatProperty("split_height_factor");
   private static final float canopyHeightFraction = 0.5F;
   private static final float splitHeightFraction = 0.4F;

   public MegaRainbowEucalyptusLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(CANOPY_HEIGHT_FACTOR, 0.5F))
         .with(SPLIT_HEIGHT_FACTOR, 0.4F);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CANOPY_HEIGHT_FACTOR, SPLIT_HEIGHT_FACTOR});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      float energy = configuration.getEnergy(context);
      if ((float)signal.delta.getY() > energy * 0.4F && signal.isInTrunk() || (float)signal.delta.getY() > energy * 0.5F) {
         probMap[Direction.UP.ordinal()] = 0;
      }

      return probMap;
   }
}
