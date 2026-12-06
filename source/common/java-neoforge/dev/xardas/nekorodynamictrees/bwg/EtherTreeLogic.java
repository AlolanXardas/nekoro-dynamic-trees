// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class EtherTreeLogic extends TwistingTreeLogic {
   public static final ConfigurationProperty<Float> CANOPY_SIDE_ENERGY = ConfigurationProperty.floatProperty("canopy_side_energy");
   public static final ConfigurationProperty<Integer> HEIGHT_BETWEEN_CANOPY_LAYERS = ConfigurationProperty.integer("height_between_canopy_layers");

   public EtherTreeLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
                  .with(CHANCE_TO_SPLIT, 0.0F))
               .with(HEIGHT_VARIATION, 30))
            .with(CANOPY_SIDE_ENERGY, 15.0F))
         .with(HEIGHT_BETWEEN_CANOPY_LAYERS, 8);
   }

   @Override
   protected void registerProperties() {
      super.registerProperties();
      this.register(new ConfigurationProperty[]{CANOPY_SIDE_ENERGY, HEIGHT_BETWEEN_CANOPY_LAYERS});
   }

   @Override
   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      LevelAccessor world = context.level();
      BlockPos pos = context.pos();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      float maxEnergy = configuration.getEnergy(context);
      int HBCL = (Integer)configuration.get(HEIGHT_BETWEEN_CANOPY_LAYERS);
      if (signal.delta.getY() % HBCL == 0) {
         probMap[0] = (Integer)configuration.get(DOWN_PROBABILITY);
         probMap[1] = TreeHelper.isBranch(world.getBlockState(pos.below())) ? context.species().getUpProbability() : 0;
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 1;
         probMap[signal.dir.getOpposite().ordinal()] = 0;
         return probMap;
      } else {
         return super.populateDirectionProbabilityMap(configuration, context);
      }
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Direction newDir = super.selectNewDirection(configuration, context);
      GrowSignal signal = context.signal();
      int HBCL = (Integer)configuration.get(HEIGHT_BETWEEN_CANOPY_LAYERS);
      if (signal.delta.getY() % HBCL == 0 && newDir != Direction.UP) {
         signal.energy = Math.max(signal.energy, (Float)configuration.get(CANOPY_SIDE_ENERGY));
      }

      return newDir;
   }
}
