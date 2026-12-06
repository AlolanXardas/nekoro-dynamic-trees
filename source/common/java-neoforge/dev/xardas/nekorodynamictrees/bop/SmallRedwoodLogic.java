// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.systems.growthlogic.ConiferLogic;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class SmallRedwoodLogic extends ConiferLogic {
   public SmallRedwoodLogic(ResourceLocation registryName) {
      super(registryName);
   }

   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)super.createDefaultConfiguration().with(ENERGY_DIVISOR, 5.0F);
   }

   public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (float)configuration.getLowestBranchHeight(context)
         + context.species().getSignalEnergy()
         + this.getHashedVariation(context.level(), context.pos(), 8);
   }

   public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
      return (int)((float)super.getLowestBranchHeight(configuration, context) + this.getHashedVariation(context.level(), context.pos(), 11));
   }

   private float getHashedVariation(Level level, BlockPos pos, int mod) {
      long day = level.getGameTime() / 24000L;
      int month = (int)day / 30;
      return (float)(CoordUtils.coordHashCode(pos.above(month), 2) % mod);
   }
}
