// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.utility.CoordUtils;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.MushroomShapeConfiguration;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;
import java.util.LinkedList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class LinearShape extends MushroomShapeKit {
   public static final ConfigurationProperty<Integer> POINTED_TIP_AGE = ConfigurationProperty.integer("pointed_tip_max_age");
   public static final ConfigurationProperty<Float> FACTOR = ConfigurationProperty.floatProperty("factor");
   public static final ConfigurationProperty<Float> FACTOR_VARIATION = ConfigurationProperty.floatProperty("factor_variation");

   public LinearShape(ResourceLocation registryName) {
      super(registryName);
   }
   public MushroomShapeConfiguration getDefaultConfiguration() {
      return (MushroomShapeConfiguration)((MushroomShapeConfiguration)((MushroomShapeConfiguration)((MushroomShapeConfiguration)((MushroomShapeConfiguration)((MushroomShapeConfiguration)this.defaultConfiguration)
                     .with(CHANCE_TO_AGE, 0.75F))
                  .with(MAX_CAP_AGE, 6))
               .with(POINTED_TIP_AGE, 0))
            .with(FACTOR, 1.0F))
         .with(FACTOR_VARIATION, 0.0F);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CHANCE_TO_AGE, MAX_CAP_AGE, POINTED_TIP_AGE, FACTOR, FACTOR_VARIATION});
   }

   public void generateMushroomCap(MushroomShapeConfiguration configuration, MushroomCapContext context) {
      this.placeRing(configuration, context, Math.min(context.age(), (Integer)configuration.get(MAX_CAP_AGE)), LinearShape.ringAction.PLACE);
   }

   public void clearMushroomCap(MushroomShapeConfiguration configuration, MushroomCapContext context) {
      this.placeRing(configuration, context, context.age(), LinearShape.ringAction.CLEAR);
   }

   public List<BlockPos> getShapeCluster(MushroomShapeConfiguration configuration, MushroomCapContext context) {
      return this.placeRing(configuration, context, context.age(), LinearShape.ringAction.GET);
   }

   public int getMaxCapAge(MushroomShapeConfiguration configuration) {
      return (Integer)configuration.get(MAX_CAP_AGE);
   }

   public float getChanceToAge(MushroomShapeConfiguration configuration) {
      return (Float)configuration.get(CHANCE_TO_AGE);
   }

   @Nonnull
   private List<BlockPos> placeRing(MushroomShapeConfiguration configuration, MushroomCapContext context, int age, LinearShape.ringAction action) {
      DynamicCapCenterBlock centerBlock = (DynamicCapCenterBlock)context.species().getCapProperties().getDynamicCapCenterBlock().orElse(null);
      List<BlockPos> ringPositions = new LinkedList<>();
      if (centerBlock == null) {
         return ringPositions;
      } else {
         float rand = (float)CoordUtils.coordHashCode(new BlockPos(context.pos().getX(), 0, context.pos().getZ()), 2) / 65535.0F;
         float factor = (Float)configuration.get(FACTOR) + (Float)configuration.get(FACTOR_VARIATION) * (2.0F * rand - 1.0F);
         int y = 0;
         int radius = 1;

         for (int i = 1; i <= age; i++) {
            boolean tip = i == 1 && age > (Integer)configuration.get(POINTED_TIP_AGE);
            boolean moveY = !tip && (factor < 1.0F || i % (int)factor == 0);
            if (moveY) {
               y++;
            }

            BlockPos pos = context.pos().below(y);
            if (action == LinearShape.ringAction.CLEAR) {
               centerBlock.clearRing(context.level(), pos, radius);
            } else if (action == LinearShape.ringAction.PLACE) {
               if (!centerBlock.placeRing(context.level(), pos, radius, i, i > 1 || moveY, factor < 0.0F)) {
                  break;
               }
            } else if (action == LinearShape.ringAction.GET) {
               ringPositions.addAll(centerBlock.getRing(context.level(), pos, radius));
            }

            if (factor > 1.0F || i % (int)(1.0F / factor) == 0) {
               radius++;
            }
         }

         ringPositions.add(context.pos());
         return ringPositions;
      }
   }

   static enum ringAction {
      PLACE,
      CLEAR,
      GET;
   }
}
