// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.worldgen.LevelContext;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.season.SeasonHelper;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;

/** Base of the banana feature (the original Addon Lib palm fruit feature; nekorodynamictrees:palm_fruit is logic.PalmFruitGenFeature). */
public class AddonPalmFruitGenFeature extends GenFeature {
   public static final ConfigurationProperty<Pod> POD = ConfigurationProperty.property("pod", Pod.class);
   public static final ConfigurationProperty<Integer> EXPAND_UP_FRUIT_HEIGHT = ConfigurationProperty.integer("expand_up_fruit_height");
   public static final ConfigurationProperty<Integer> EXPAND_DOWN_FRUIT_HEIGHT = ConfigurationProperty.integer("expand_down_fruit_height");

   public AddonPalmFruitGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{POD, QUANTITY, FRUITING_RADIUS, PLACE_CHANCE, EXPAND_UP_FRUIT_HEIGHT, EXPAND_DOWN_FRUIT_HEIGHT});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)super.createDefaultConfiguration()
                        .with(POD, Pod.NULL))
                     .with(QUANTITY, 8))
                  .with(FRUITING_RADIUS, 6))
               .with(PLACE_CHANCE, 0.25F))
            .with(EXPAND_UP_FRUIT_HEIGHT, 0))
         .with(EXPAND_DOWN_FRUIT_HEIGHT, 0);
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      LevelAccessor world = context.level();
      BlockPos rootPos = context.pos();
      if (TreeHelper.getRadius(world, rootPos.above()) >= (Integer)configuration.get(FRUITING_RADIUS)
         && context.natural()
         && world.getRandom().nextInt() % 16 == 0
         && context.species().seasonalFruitProductionFactor(LevelContext.create(world), rootPos) > world.getRandom().nextFloat()) {
         this.addFruit(configuration, context.levelContext(), rootPos, this.getLeavesHeight(rootPos, world).below(), false);
         return true;
      } else {
         return false;
      }
   }

   private BlockPos getLeavesHeight(BlockPos rootPos, LevelAccessor world) {
      for (int y = 1; y < 20; y++) {
         BlockPos testPos = rootPos.above(y);
         if (world.getBlockState(testPos).getBlock() instanceof LeavesBlock) {
            return testPos;
         }
      }

      return rootPos;
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      LevelAccessor world = context.level();
      BlockPos rootPos = context.pos();
      boolean placed = false;
      int qty = (Integer)configuration.get(QUANTITY);
      qty = (int)((float)qty * context.fruitProductionFactor());

      for (int i = 0; i < qty; i++) {
         if (!context.endPoints().isEmpty() && world.getRandom().nextFloat() <= (Float)configuration.get(PLACE_CHANCE)) {
            this.addFruit(configuration, context.levelContext(), rootPos, (BlockPos)context.endPoints().get(0), true);
            placed = true;
         }
      }

      return placed;
   }

   protected void addFruit(GenFeatureConfiguration configuration, LevelContext context, BlockPos rootPos, BlockPos leavesPos, boolean worldGen) {
      if (rootPos.getY() != leavesPos.getY()) {
         LevelAccessor world = context.accessor();
         Direction placeDir = CoordUtils.HORIZONTALS[world.getRandom().nextInt(4)];
         BlockPos pos = this.expandRandom(configuration, world, leavesPos.offset(placeDir.getNormal()));
         if (world.getBlockState(pos).canBeReplaced()) {
            Float seasonValue = SeasonHelper.getSeasonValue(context, rootPos);
            Pod pod = (Pod)configuration.get(POD);
            if (worldGen) {
               pod.placeDuringWorldGen(world, pos, seasonValue, placeDir.getOpposite(), 8);
            } else {
               pod.place(world, pos, seasonValue, placeDir.getOpposite(), 8);
            }
         }
      }
   }

   protected BlockPos expandRandom(GenFeatureConfiguration configuration, LevelAccessor world, BlockPos startingPos) {
      int fullHeight = 1 + (Integer)configuration.get(EXPAND_UP_FRUIT_HEIGHT) + (Integer)configuration.get(EXPAND_DOWN_FRUIT_HEIGHT);
      return startingPos.below((Integer)configuration.get(EXPAND_DOWN_FRUIT_HEIGHT)).above(world.getRandom().nextInt(fullHeight));
   }
}
