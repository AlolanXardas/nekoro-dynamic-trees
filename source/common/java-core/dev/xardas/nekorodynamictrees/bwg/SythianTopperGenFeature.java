// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;

public class SythianTopperGenFeature extends GenFeature {
   public static final ConfigurationProperty<LeavesProperties> LEAVES_PROPERTIES = ConfigurationProperty.property("leaves_properties", LeavesProperties.class);

   public SythianTopperGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{LEAVES_PROPERTIES});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)super.createDefaultConfiguration().with(LEAVES_PROPERTIES, LeavesProperties.NULL);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      List<BlockPos> endPoints = context.endPoints();
      if (endPoints.isEmpty()) {
         return false;
      } else {
         BlockPos highest = Collections.max(endPoints, Comparator.comparingInt(Vec3i::getY));
         LeavesProperties leavesProperties = (LeavesProperties)((LeavesProperties)configuration.get(LEAVES_PROPERTIES))
            .elseIfInvalid(context.species().getLeavesProperties());
         context.level().setBlock(highest.above(1), leavesProperties.getDynamicLeavesState(1), 3);
         return true;
      }
   }
}
