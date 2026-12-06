// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class SythianLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Integer> THICKEN_THRESHOLD = ConfigurationProperty.integer("thicken_threshold");

   public SythianLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(THICKEN_THRESHOLD, 5))
         .with(HEIGHT_VARIATION, 13);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{THICKEN_THRESHOLD, HEIGHT_VARIATION});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = 0;
      probMap[1] = signal.isInTrunk() ? context.species().getUpProbability() : 0;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = !signal.isInTrunk() || signal.isInTrunk() && signal.numSteps % 2 == 0
         ? 1 + (signal.isInTrunk() ? (int)((float)signal.delta.getY() / (configuration.getEnergy(context) / 4.0F)) : 0)
         : 0;
      probMap[originDir.ordinal()] = 0;
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      int threshold = (Integer)configuration.get(THICKEN_THRESHOLD);
      Direction newDir = super.selectNewDirection(configuration, context);
      if (signal.isInTrunk() && newDir != Direction.UP) {
         int y = signal.delta.getY();
         boolean extra = y > threshold && (float)y < configuration.getEnergy(context) - (float)threshold;
         signal.energy = 1.5F + (float)(extra ? 1 : 0);
      }

      return newDir;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      LevelAccessor world = context.level();
      BlockPos pos = context.pos();
      float energy = super.getEnergy(configuration, context)
         + (float)VariateHeightLogic.getHashedVariation(world, pos, (Integer)configuration.get(HEIGHT_VARIATION));
      return (int)energy % 2 == 0 ? energy + 1.0F : energy + 0.5F;
   }
}
