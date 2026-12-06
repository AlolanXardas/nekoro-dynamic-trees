// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.genfeature.AlternativeLeavesGenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import net.minecraft.resources.ResourceLocation;

public class AlternativeLeavesWithHeightLimitGenFeature extends AlternativeLeavesGenFeature {
   public static final ConfigurationProperty<Integer> MIN_HEIGHT = ConfigurationProperty.integer("min_height");

   public AlternativeLeavesWithHeightLimitGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{ALT_LEAVES, ALT_LEAVES_BLOCK, PLACE_CHANCE, QUANTITY, MIN_HEIGHT});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)super.createDefaultConfiguration().with(MIN_HEIGHT, 0);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      int minHeight = (Integer)configuration.get(MIN_HEIGHT);
      int rootHeight = context.pos().getY();
      return rootHeight < minHeight ? false : super.postGenerate(configuration, context);
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      int minHeight = (Integer)configuration.get(MIN_HEIGHT);
      int rootHeight = context.pos().getY();
      return rootHeight < minHeight ? false : super.postGrow(configuration, context);
   }
}
