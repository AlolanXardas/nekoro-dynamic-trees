// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class PlantSuckerGenFeature extends GenFeature {
   public static final ConfigurationProperty<Block> SUCKER_BLOCK = ConfigurationProperty.block("sucker_block");
   public static final ConfigurationProperty<Float> PLACE_CHANCE_WORLDGEN = ConfigurationProperty.floatProperty("place_chance_worldgen");

   public PlantSuckerGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{SUCKER_BLOCK, PLACE_CHANCE, PLACE_CHANCE_WORLDGEN});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)new GenFeatureConfiguration(this).with(SUCKER_BLOCK, Blocks.AIR))
            .with(PLACE_CHANCE, 0.06F))
         .with(PLACE_CHANCE_WORLDGEN, 0.6F);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      LevelAccessor world = context.level();
      boolean placed = false;

      for (Direction dir : Plane.HORIZONTAL) {
         if (context.random().nextFloat() < (Float)configuration.get(PLACE_CHANCE_WORLDGEN)
            && this.addSucker(world, context.pos(), true, (Block)configuration.get(SUCKER_BLOCK), dir)) {
            placed = true;
         }
      }

      return placed;
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      if (context.random().nextFloat() < (Float)configuration.get(PLACE_CHANCE)) {
         Direction dir = Plane.HORIZONTAL.getRandomDirection(context.random());
         return this.addSucker(context.level(), context.treePos(), false, (Block)configuration.get(SUCKER_BLOCK), dir);
      } else {
         return false;
      }
   }

   private BlockPos getGroundPos(LevelAccessor world, BlockPos pos) {
      for (int i = 0; i < 3; i++) {
         BlockPos testPos = pos.offset(0, i, 0);
         if (world.hasChunksAt(testPos.offset(-16, -16, -16), testPos.offset(16, 16, 16))
            && world.getBlockState(testPos).canBeReplaced()
            && world.getBlockState(testPos.below()).isFaceSturdy(world, pos, Direction.UP)) {
            return testPos;
         }
      }

      return null;
   }

   private boolean addSucker(LevelAccessor world, BlockPos rootPos, boolean worldGen, Block sucker, Direction dir) {
      BlockPos ground = this.getGroundPos(world, rootPos.offset(dir.getNormal()));
      if (ground == null) {
         return false;
      } else {
         world.setBlock(ground, (BlockState)sucker.defaultBlockState().setValue(BananaSuckerBlock.FACING, dir), worldGen ? 0 : 2);
         return true;
      }
   }
}
