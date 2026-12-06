package dev.xardas.nekorodynamictrees.plus.worldgen.canceller;

import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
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
   private static final RandomSource PLACEHOLDER_RANDOM = RandomSource.create(0L);
   private final Class<T> cactusBlockClass;

   public CactusFeatureCanceller(ResourceLocation registryName, Class<T> cactusBlockClass) {
      super(registryName);
      this.cactusBlockClass = cactusBlockClass;
   }

   public boolean shouldCancel(ConfiguredFeature<?, ?> configuredFeature, NormalFeatureCancellation featureCancellations) {
      ResourceLocation featureResLoc = BuiltInRegistries.FEATURE.getKey(configuredFeature.feature());
      if (featureResLoc == null) {
         return false;
      } else {
         FeatureConfiguration featureConfig = configuredFeature.config();
         if (featureConfig instanceof RandomPatchConfiguration randomPatchConfiguration) {
            PlacedFeature placedFeature = (PlacedFeature)randomPatchConfiguration.feature().value();
            featureConfig = ((ConfiguredFeature)placedFeature.feature().value()).config();
         }

         if (featureConfig instanceof BlockColumnConfiguration blockColumnConfiguration
            && featureCancellations.shouldCancelNamespace(featureResLoc.getNamespace())) {
            for (Layer layer : blockColumnConfiguration.layers()) {
               BlockStateProvider stateProvider = layer.state();
               if (stateProvider instanceof SimpleStateProvider
                  && this.cactusBlockClass.isInstance(stateProvider.getState(PLACEHOLDER_RANDOM, BlockPos.ZERO).getBlock())) {
                  return true;
               }
            }

            return false;
         }

         return false;
      }
   }
}
