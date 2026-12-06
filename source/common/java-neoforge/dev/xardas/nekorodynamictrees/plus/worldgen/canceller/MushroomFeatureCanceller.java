package dev.xardas.nekorodynamictrees.plus.worldgen.canceller;

import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.dtteam.dynamictrees.api.worldgen.BiomePropertySelectors.NormalFeatureCancellation;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;

public class MushroomFeatureCanceller<T extends FeatureConfiguration> extends FeatureCanceller {
   private final Class<T> mushroomFeatureConfigClass;

   public MushroomFeatureCanceller(ResourceLocation registryName, Class<T> mushroomFeatureConfigClass) {
      super(registryName);
      this.mushroomFeatureConfigClass = mushroomFeatureConfigClass;
   }

   public boolean shouldCancel(ConfiguredFeature<?, ?> configuredFeature, NormalFeatureCancellation featureCancellations) {
      ResourceLocation featureRegistryName = BuiltInRegistries.FEATURE.getKey(configuredFeature.feature());
      if (featureRegistryName == null) {
         return false;
      } else if (configuredFeature.config() instanceof RandomFeatureConfiguration randomFeatureConfig) {
         return this.randomFeatureContainsConfigClass(randomFeatureConfig.getFeatures())
            && featureCancellations.shouldCancelNamespace(featureRegistryName.getNamespace());
      } else {
         return !(configuredFeature.config() instanceof RandomBooleanFeatureConfiguration randomBoolConfig)
            ? this.mushroomFeatureConfigClass.isInstance(configuredFeature.config())
            : this.randomFeatureContainsConfigClass(randomBoolConfig.getFeatures())
               && featureCancellations.shouldCancelNamespace(featureRegistryName.getNamespace());
      }
   }

   private boolean randomFeatureContainsConfigClass(Stream<ConfiguredFeature<?, ?>> randomFeatureConfig) {
      Stream<FeatureConfiguration> stream = randomFeatureConfig.map(ConfiguredFeature::config);
      return stream.anyMatch(this.mushroomFeatureConfigClass::isInstance);
   }
}
