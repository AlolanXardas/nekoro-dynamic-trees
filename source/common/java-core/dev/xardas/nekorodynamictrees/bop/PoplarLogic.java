// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class PoplarLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Boolean> LARGE = ConfigurationProperty.bool("large");

   public PoplarLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(LARGE, false);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{LARGE});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = signal.isInTrunk() ? 0 : 1;
      probMap[1] = signal.isInTrunk() ? context.species().getUpProbability() : 1;
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = (!signal.isInTrunk() || signal.numSteps % 2 != 0) && signal.isInTrunk() ? 0 : 2;
      probMap[originDir.ordinal()] = 0;
      probMap[signal.dir.ordinal()] += signal.isInTrunk() ? 0 : (signal.numTurns == 1 ? 2 : 1);
      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Direction direction = super.selectNewDirection(configuration, context);
      GrowSignal signal = context.signal();
      boolean large = (Boolean)configuration.get(LARGE);
      if (signal.isInTrunk() && direction != Direction.UP) {
         if (large && signal.energy >= 12.0F) {
            signal.energy = 1.8F;
         } else if (large && signal.energy >= 7.0F) {
            signal.energy = 2.8F;
         } else if (signal.energy >= 4.0F) {
            signal.energy = 1.8F;
         } else {
            signal.energy = 0.8F;
         }
      }

      return direction;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return context.species().getSignalEnergy() + this.getHashedVariation(context.level(), context.pos(), 3);
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (int)((float)super.getLowestBranchHeight(configuration, context) + this.getHashedVariation(context.level(), context.pos(), 3));
   }

   private float getHashedVariation(Level level, BlockPos pos, int mod) {
      long day = level.getGameTime() / 24000L;
      int month = (int)day / 30;
      return (float)(CoordUtils.coordHashCode(pos.above(month), 2) % mod);
   }
}
