// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.PalmGrowthLogic;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class DiagonalPalmLogic extends PalmGrowthLogic {
   public static final ConfigurationProperty<Float> CHANCE_TO_DIVERGE = ConfigurationProperty.floatProperty("chance_to_diverge");
   public static final ConfigurationProperty<Float> CHANCE_TO_SPLIT = ConfigurationProperty.floatProperty("chance_to_split");
   public static final ConfigurationProperty<Float> SPLIT_MAX_ENERGY_FACTOR = ConfigurationProperty.floatProperty("split_max_energy_factor");

   public DiagonalPalmLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
               .with(CHANCE_TO_DIVERGE, 0.8F))
            .with(CHANCE_TO_SPLIT, 0.06F))
         .with(SPLIT_MAX_ENERGY_FACTOR, 0.5F);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CHANCE_TO_DIVERGE, CHANCE_TO_SPLIT, SPLIT_MAX_ENERGY_FACTOR});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      Species species = context.species();
      Level world = context.level();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = 0;
      probMap[1] = species.getUpProbability();
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
      int diverge = (int)(4.0F / (Float)configuration.get(CHANCE_TO_DIVERGE));
      int split = (int)(1.0F / (Float)configuration.get(CHANCE_TO_SPLIT));
      int randCoordCode = Math.abs(CoordUtils.coordHashCode(pos, 2));
      int directionSelection = randCoordCode % diverge;
      int splitSelection = randCoordCode % split;
      if (directionSelection < 4 && signal.energy > 1.0F) {
         Direction selectedDir = Direction.values()[2 + directionSelection];
         if (originDir == Direction.DOWN) {
            probMap[selectedDir.ordinal()] = 10;
            if (splitSelection == 0
               && signal.energy
                  > species.getEnergy(world, signal.rootPos) * Math.max(0.0F, Math.min(1.0F, 1.0F - (Float)configuration.get(SPLIT_MAX_ENERGY_FACTOR)))) {
               probMap[selectedDir.getClockWise().ordinal()] = 10;
            }

            probMap[1] = 0;
         }
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
