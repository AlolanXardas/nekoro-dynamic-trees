// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;

public class MushroomVinesGenFeature extends GenFeature {
   public static final ConfigurationProperty<Float> VINE_PLACE_CHANCE = ConfigurationProperty.floatProperty("vine_place_chance");
   public static final ConfigurationProperty<Integer> MAX_LENGTH = ConfigurationProperty.integer("max_length");
   public static final ConfigurationProperty<Block> BLOCK = ConfigurationProperty.block("block");
   public static final ConfigurationProperty<Block> TIP_BLOCK = ConfigurationProperty.block("tip_block");

   public MushroomVinesGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{VINE_PLACE_CHANCE, MAX_LENGTH, BLOCK, TIP_BLOCK});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)super.createDefaultConfiguration()
                  .with(VINE_PLACE_CHANCE, 0.05F))
               .with(MAX_LENGTH, 8))
            .with(BLOCK, Blocks.WEEPING_VINES_PLANT))
         .with(TIP_BLOCK, Blocks.WEEPING_VINES);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      if (!(context.species() instanceof HugeMushroomSpecies mushroomSpecies)) {
         return false;
      } else {
         LevelAccessor level = context.level();
         BlockPos rootPos = context.pos();
         FindEndsNode endFinder = new FindEndsNode();
         TreeHelper.startAnalysisFromRoot(level, rootPos, new MapSignal(new NodeInspector[]{endFinder}));

         for (BlockPos endPoint : endFinder.getEnds()) {
            if (!endPoint.equals(BlockPos.ZERO) && level.getBlockState(endPoint.above()).getBlock() instanceof DynamicCapCenterBlock) {
               int age = (Integer)level.getBlockState(endPoint.above()).getValue(DynamicCapCenterBlock.AGE);

               for (BlockPos findPos : mushroomSpecies.getMushroomShapeKit()
                  .getShapeCluster(new MushroomCapContext(level, endPoint.above(), mushroomSpecies, age))) {
                  if (level.getRandom().nextFloat() < (Float)configuration.get(VINE_PLACE_CHANCE) && level.getBlockState(findPos.below()).isAir()) {
                     BlockPos vinePos = findPos.below();
                     this.placeVines(
                        level,
                        vinePos,
                        ((Block)configuration.get(BLOCK)).defaultBlockState(),
                        (Integer)configuration.get(MAX_LENGTH),
                        configuration.getAsOptional(TIP_BLOCK)
                           .map(block -> (BlockState)block.defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, context.isWorldGen() ? 25 : 0))
                           .orElse(null),
                        context.isWorldGen()
                     );
                  }
               }
            }
         }

         return true;
      }
   }

   protected void placeVines(LevelAccessor level, BlockPos vinePos, BlockState vinesState, int maxLength, @Nullable BlockState tipState, boolean worldGen) {
      int len = worldGen ? Mth.clamp(level.getRandom().nextInt(maxLength) + 3, 3, maxLength) : 1;
      MutableBlockPos mPos = new MutableBlockPos(vinePos.getX(), vinePos.getY(), vinePos.getZ());
      tipState = tipState == null ? vinesState : tipState;

      for (int i = 0; i < len; i++) {
         if (!level.isEmptyBlock(mPos)) {
            if (i > 0) {
               mPos.setY(mPos.getY() + 1);
               level.setBlock(mPos, tipState, 3);
            }
            break;
         }

         level.setBlock(mPos, i == len - 1 ? tipState : vinesState, 3);
         mPos.setY(mPos.getY() + -1);
      }
   }
}
