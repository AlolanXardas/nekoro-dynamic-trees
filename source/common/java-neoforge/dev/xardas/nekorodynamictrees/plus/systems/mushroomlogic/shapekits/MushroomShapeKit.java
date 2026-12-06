package dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.configuration.Configurable;
import com.dtteam.dynamictrees.api.configuration.ConfigurableRegistry;
import com.dtteam.dynamictrees.api.configuration.ConfigurableRegistryEntry;
import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;

import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.MushroomShapeConfiguration;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public abstract class MushroomShapeKit extends ConfigurableRegistryEntry<MushroomShapeKit, MushroomShapeConfiguration> implements Configurable {
   public static final ConfigurationProperty<Integer> MAX_CAP_AGE = ConfigurationProperty.integer("max_cap_age");
   public static final ConfigurationProperty<Float> CHANCE_TO_AGE = ConfigurationProperty.floatProperty("chance_to_age");
   public static final MushroomShapeKit NULL = new MushroomShapeKit(Plus.location("null")) {
      @Override
      public void generateMushroomCap(MushroomShapeConfiguration configuration, MushroomCapContext context) {
      }

      @Override
      public void clearMushroomCap(MushroomShapeConfiguration configuration, MushroomCapContext context) {
      }

      @Override
      public List<BlockPos> getShapeCluster(MushroomShapeConfiguration configuration, MushroomCapContext context) {
         return null;
      }

      @Override
      public int getMaxCapAge(MushroomShapeConfiguration configuration) {
         return 0;
      }

      @Override
      public float getChanceToAge(MushroomShapeConfiguration configuration) {
         return 0.0F;
      }
   };
   public static final ConfigurableRegistry<MushroomShapeKit, MushroomShapeConfiguration> REGISTRY = new ConfigurableRegistry(
      MushroomShapeKit.class, NULL, MushroomShapeConfiguration.TEMPLATES
   );

   public MushroomShapeKit(ResourceLocation registryName) {
      super(registryName);
   }

   @NotNull
   protected MushroomShapeConfiguration createDefaultConfiguration() {
      return new MushroomShapeConfiguration(this);
   }

   protected void registerProperties() {
   }

   public abstract void generateMushroomCap(MushroomShapeConfiguration var1, MushroomCapContext var2);

   public abstract void clearMushroomCap(MushroomShapeConfiguration var1, MushroomCapContext var2);

   public abstract List<BlockPos> getShapeCluster(MushroomShapeConfiguration var1, MushroomCapContext var2);

   public abstract int getMaxCapAge(MushroomShapeConfiguration var1);

   public abstract float getChanceToAge(MushroomShapeConfiguration var1);
}
