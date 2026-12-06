// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class TwistingTreeLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Float> CHANCE_TO_SPLIT = ConfigurationProperty.floatProperty("chance_to_split");
   public static final ConfigurationProperty<Integer> DOWN_PROBABILITY = ConfigurationProperty.integer("down_probability");
   public static final ConfigurationProperty<Integer> SPLIT_ENDS_ENERGY = ConfigurationProperty.integer("split_ends_energy");

   public TwistingTreeLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
                  .with(CHANCE_TO_SPLIT, 0.01F))
               .with(DOWN_PROBABILITY, 0))
            .with(HEIGHT_VARIATION, 3))
         .with(SPLIT_ENDS_ENERGY, 3);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CHANCE_TO_SPLIT, DOWN_PROBABILITY, HEIGHT_VARIATION, SPLIT_ENDS_ENERGY});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      LevelAccessor level = context.level();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      int count = 0;

      for (Direction direction : Direction.values()) {
         int rad = TreeHelper.getRadius(level, pos.offset(direction.getNormal()));
         if (rad > 0) {
            count++;
         }

         probMap[direction.ordinal()] = rad + (level.getRandom().nextFloat() < configuration.get(CHANCE_TO_SPLIT) ? 1 : 0);
      }

      if (count <= 1 || signal.energy < (float)((Integer)configuration.get(SPLIT_ENDS_ENERGY)).intValue()) {
         probMap[0] = (Integer)configuration.get(DOWN_PROBABILITY);
         probMap[1] = context.species().getUpProbability();
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 1;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      long day = context.level().getGameTime() / 24000L;
      int month = (int)day / 30;
      return super.getEnergy(configuration, context) * context.species().biomeSuitability(context.level(), context.pos())
         + (float)(CoordUtils.coordHashCode(context.pos().above(month), 3) % (Integer)configuration.get(HEIGHT_VARIATION));
   }
}
