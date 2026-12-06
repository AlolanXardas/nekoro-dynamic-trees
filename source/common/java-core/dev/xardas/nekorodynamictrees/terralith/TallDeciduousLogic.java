// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class TallDeciduousLogic extends GrowthLogicKit {
   public static final ConfigurationProperty<Integer> TRUNK_UP_BOOST = ConfigurationProperty.integer("trunk_up_boost");

   public TallDeciduousLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(TRUNK_UP_BOOST, 5);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{TRUNK_UP_BOOST});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      int[] probMap = super.populateDirectionProbabilityMap(configuration, context);
      if (context.signal().isInTrunk()) {
         probMap[Direction.UP.ordinal()] += configuration.get(TRUNK_UP_BOOST);
      } else if (this.justTurnedOutOfTrunk(context.signal())) {
         probMap[Direction.UP.ordinal()] = 0;
      }

      return probMap;
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getEnergy(configuration, context) * context.species().biomeSuitability(context.level(), context.pos());
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (int)((float)super.getLowestBranchHeight(configuration, context) * context.species().biomeSuitability(context.level(), context.pos()));
   }

   private boolean justTurnedOutOfTrunk(GrowSignal signal) {
      return signal.numTurns == 1 && (Math.abs(signal.delta.getX()) == 1 || Math.abs(signal.delta.getZ()) == 1);
   }
}
