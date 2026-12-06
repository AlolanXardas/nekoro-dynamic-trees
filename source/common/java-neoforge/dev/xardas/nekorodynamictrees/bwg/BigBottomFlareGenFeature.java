// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.genfeature.BottomFlareGenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class BigBottomFlareGenFeature extends BottomFlareGenFeature {
   private static final int[] curve = new int[]{0, 9, 8, 6, 4, 2, 1};

   public BigBottomFlareGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   public void flareBottom(@Nonnull GenFeatureConfiguration configuration, LevelAccessor world, BlockPos rootPos, Species species) {
      Family family = species.getFamily();

      for (int i = curve.length; i > 0; i--) {
         int rad = TreeHelper.getRadius(world, rootPos.above(i));
         if (rad > (Integer)configuration.get(MIN_RADIUS)) {
            for (int j = 1; j < i; j++) {
               int finalJ = j;
               int finalI = i;
               family.getBranch()
                  .ifPresent(branch -> branch.setRadius(world, rootPos.above(finalJ), rad + curve[finalJ + (curve.length - finalI)], Direction.UP));
            }
            break;
         }
      }
   }
}
