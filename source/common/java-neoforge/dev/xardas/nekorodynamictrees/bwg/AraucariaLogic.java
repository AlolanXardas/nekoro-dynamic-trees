// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;

public class AraucariaLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Float> CANOPY_HEIGHT_FACTOR = ConfigurationProperty.floatProperty("canopy_height_factor");
   public static final ConfigurationProperty<Float> SPLIT_HEIGHT_FACTOR = ConfigurationProperty.floatProperty("split_height_factor");

   public AraucariaLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
                  .with(CANOPY_HEIGHT_FACTOR, 0.8F))
               .with(SPLIT_HEIGHT_FACTOR, 0.6F))
            .with(HEIGHT_VARIATION, 13))
         .with(LOWEST_BRANCH_VARIATION, 7);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CANOPY_HEIGHT_FACTOR, SPLIT_HEIGHT_FACTOR, HEIGHT_VARIATION, LOWEST_BRANCH_VARIATION});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = super.populateDirectionProbabilityMap(configuration, context);
      float energy = context.species().getEnergy(context.level(), signal.rootPos);
      float splitCanopyHeight = energy * (Float)configuration.get(SPLIT_HEIGHT_FACTOR);
      if ((float)signal.delta.getY() > splitCanopyHeight && signal.isInTrunk()
         || (float)signal.delta.getY() > energy * (Float)configuration.get(CANOPY_HEIGHT_FACTOR)) {
         probMap[Direction.UP.ordinal()] = 0;
      }

      if ((float)signal.delta.getY() < splitCanopyHeight) {
         if (signal.numTurns == 1 && signal.delta.distSqr(new Vec3i(0, signal.delta.getY(), 0)) <= 1.0) {
            probMap[Direction.UP.ordinal()] = 0;
         }

         if (signal.isInTrunk()) {
            probMap[Direction.UP.ordinal()] *= 10;
         }
      }

      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      float energy = context.species().getEnergy(context.level(), signal.rootPos);
      if (signal.isInTrunk() && newDir != Direction.UP && (float)signal.delta.getY() < energy * (Float)configuration.get(SPLIT_HEIGHT_FACTOR)) {
         signal.energy = Math.min(2.5F, signal.energy);
      }

      return newDir;
   }

   @Override
   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return super.getLowestBranchHeight(configuration, context)
         + getHashedVariation(context.level(), context.pos(), (Integer)configuration.get(LOWEST_BRANCH_VARIATION));
   }
}
