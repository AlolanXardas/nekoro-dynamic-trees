// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.dtteam.dynamictrees.api.worldgen.RandomXOR;
import com.dtteam.dynamictrees.api.worldgen.BiomePropertySelectors.NormalFeatureCancellation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration.Layer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class CactusFeatureCanceller<T extends Block> extends FeatureCanceller {
   private static final RandomSource PLACEHOLDER_RAND = new RandomXOR();
   private final Class<T> cactusBlockClass;

   public CactusFeatureCanceller(ResourceLocation registryName, Class<T> cactusBlockClass) {
      super(registryName);
      this.cactusBlockClass = cactusBlockClass;
   }

   public boolean shouldCancel(ConfiguredFeature<?, ?> configuredFeature, NormalFeatureCancellation featureCancellations) {
      ResourceLocation featureRegistryName = BuiltInRegistries.FEATURE.getKey(configuredFeature.feature());
      if (featureRegistryName == null) {
         return false;
      } else {
         FeatureConfiguration featureConfig = configuredFeature.config();
         if (featureConfig instanceof RandomPatchConfiguration randomPatchConfiguration) {
            PlacedFeature placedFeature = (PlacedFeature)randomPatchConfiguration.feature().value();
            featureConfig = ((ConfiguredFeature)placedFeature.feature().value()).config();
         }

         if (featureConfig instanceof BlockColumnConfiguration blockColumnConfiguration) {
            for (Layer layer : blockColumnConfiguration.layers()) {
               BlockStateProvider stateProvider = layer.state();
               if (stateProvider instanceof SimpleStateProvider
                  && this.cactusBlockClass.isInstance(stateProvider.getState(PLACEHOLDER_RAND, BlockPos.ZERO).getBlock())) {
                  return true;
               }
            }

            return false;
         } else {
            return featureCancellations.shouldCancelNamespace(featureRegistryName.getNamespace());
         }
      }
   }
}
