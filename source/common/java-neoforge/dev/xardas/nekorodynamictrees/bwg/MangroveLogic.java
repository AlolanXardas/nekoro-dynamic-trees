// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class MangroveLogic extends GrowthLogicKit {
   public MangroveLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
      GrowSignal signal = context.signal();
      Direction newDir = super.selectNewDirection(configuration, context);
      if (newDir != Direction.UP) {
         signal.energy += 0.75F;
      }

      if (newDir == Direction.UP && signal.dir != Direction.UP) {
         signal.energy = signal.energy + ((float)Math.max(Math.abs(signal.delta.getX()), Math.abs(signal.delta.getZ())) - 2.0F) * 1.5F;
      }

      return newDir;
   }

   private float getHashedVariation(Level world, BlockPos pos, int mod) {
      long day = world.getGameTime() / 24000L;
      int month = (int)day / 30;
      return (float)(CoordUtils.coordHashCode(pos.above(month), 2) % mod);
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return context.species().getSignalEnergy()
         + (float)this.getLowestBranchHeight(configuration, context) * (1.5F + this.getHashedVariation(context.level(), context.pos(), 10) / 20.0F);
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (int)((float)context.species().getLowestBranchHeight() + this.getHashedVariation(context.level(), context.pos(), 9));
   }
}
