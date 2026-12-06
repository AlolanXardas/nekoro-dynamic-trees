// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class MahoganyLogic extends GrowthLogicKit {
   public MahoganyLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = 0;
      if ((double)signal.energy < 3.5 && signal.energy > 1.0F) {
         probMap[1] = 1;
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 0;
      } else {
         float r = (float)Math.max(Math.abs(signal.delta.getX()), Math.abs(signal.delta.getZ()));
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 3;
         probMap[1] = 1 + (int)((double)r * 2.5);
         if (signal.delta.getZ() > 0) {
            probMap[2] = 0;
         }

         if (signal.delta.getZ() < 0) {
            probMap[3] = 0;
         }

         if (signal.delta.getX() > 0) {
            probMap[4] = 0;
         }

         if (signal.delta.getX() < 0) {
            probMap[5] = 0;
         }

         probMap[originDir.ordinal()] = 0;
         probMap[signal.dir.ordinal()] += signal.dir == Direction.UP ? (int)(((double)r - 1.75) * 1.5) : 0;
      }

      return probMap;
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      Direction direction = super.selectNewDirection(configuration, context);
      GrowSignal signal = context.signal();
      if (direction != Direction.UP) {
         signal.energy += 0.75F;
      }

      if (direction == Direction.UP && signal.dir != Direction.UP) {
         signal.energy = signal.energy + ((float)Math.max(Math.abs(signal.delta.getX()), Math.abs(signal.delta.getZ())) - 2.0F) * 1.5F;
      }

      return direction;
   }
}
