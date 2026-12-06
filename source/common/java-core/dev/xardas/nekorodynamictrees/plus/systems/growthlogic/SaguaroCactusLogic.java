package dev.xardas.nekorodynamictrees.plus.systems.growthlogic;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public final class SaguaroCactusLogic extends StraightLogic {
   public SaguaroCactusLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      int[] probMap = context.probMap();
      GrowSignal signal = context.signal();
      Direction originDir = signal.dir.getOpposite();
      probMap[0] = 0;
      probMap[1] = signal.delta.getX() % 2 != 0 && signal.delta.getZ() % 2 != 0 ? 0 : context.species().getUpProbability();
      probMap[2] = probMap[3] = probMap[4] = probMap[5] = signal.isInTrunk() && signal.energy > 1.0F ? 1 : 0;
      if (signal.dir != Direction.UP) {
         probMap[signal.dir.ordinal()] = 0;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }
}
