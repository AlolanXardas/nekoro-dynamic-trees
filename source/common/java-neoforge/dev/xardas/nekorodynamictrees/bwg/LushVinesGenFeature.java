// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class LushVinesGenFeature extends GenFeature {
   protected final BooleanProperty[] sideVineStates = new BooleanProperty[]{null, null, VineBlock.NORTH, VineBlock.SOUTH, VineBlock.WEST, VineBlock.EAST};
   public static final ConfigurationProperty<Integer> MAX_LENGTH = ConfigurationProperty.integer("max_length");
   public static final ConfigurationProperty<Block> BLOCK = ConfigurationProperty.block("block");
   public static final ConfigurationProperty<Block> TIP_BLOCK = ConfigurationProperty.block("tip_block");
   public static final ConfigurationProperty<Integer> BERRIES_CHANCE = ConfigurationProperty.integer("berries_chance");
   public static final BooleanProperty BERRIES = BooleanProperty.create("berries");

   public LushVinesGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{QUANTITY, MAX_LENGTH, VERTICAL_SPREAD, RAY_DISTANCE, BLOCK, TIP_BLOCK, BERRIES_CHANCE, FRUITING_RADIUS});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)super.createDefaultConfiguration()
                              .with(QUANTITY, 4))
                           .with(MAX_LENGTH, 8))
                        .with(VERTICAL_SPREAD, 60.0F))
                     .with(RAY_DISTANCE, 5.0F))
                  .with(BLOCK, Blocks.VINE))
               .with(TIP_BLOCK, null))
            .with(BERRIES_CHANCE, 0))
         .with(FRUITING_RADIUS, -1);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      if (context.isWorldGen() && !context.endPoints().isEmpty()) {
         int quantity = (Integer)configuration.get(QUANTITY);

         for (int i = 0; i < quantity; i++) {
            BlockPos endPoint = (BlockPos)context.endPoints().get(context.random().nextInt(context.endPoints().size()));
            this.addVerticalVines(configuration, context.level(), context.species(), context.pos(), endPoint, true);
         }

         return true;
      } else {
         return false;
      }
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      LevelAccessor level = context.level();
      BlockPos rootPos = context.pos();
      Species species = context.species();
      int fruitingRadius = (Integer)configuration.get(FRUITING_RADIUS);
      if (fruitingRadius >= 0 && context.fertility() >= 1) {
         BlockState blockState = level.getBlockState(context.treePos());
         BranchBlock branch = TreeHelper.getBranch(blockState);
         if (branch != null
            && branch.getRadius(blockState) >= fruitingRadius
            && context.natural()
            && species.seasonalFruitProductionFactor(context.levelContext(), rootPos) > level.getRandom().nextFloat()) {
            FindEndsNode endFinder = new FindEndsNode();
            TreeHelper.startAnalysisFromRoot(level, rootPos, new MapSignal(new NodeInspector[]{endFinder}));
            List<BlockPos> endPoints = endFinder.getEnds();
            int qty = (Integer)configuration.get(QUANTITY);
            if (!endPoints.isEmpty()) {
               for (int i = 0; i < qty; i++) {
                  BlockPos endPoint = endPoints.get(level.getRandom().nextInt(endPoints.size()));
                  this.addVerticalVines(configuration, level, species, rootPos, endPoint, false);
               }

               return true;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected void addVerticalVines(
      GenFeatureConfiguration configuration, LevelAccessor level, Species species, BlockPos rootPos, BlockPos branchPos, boolean worldgen
   ) {
      BlockPos vinePos = CoordUtils.getRayTraceFruitPos(level, species, rootPos, branchPos, worldgen);
      if (worldgen && vinePos != BlockPos.ZERO) {
         this.placeVines(
            level,
            vinePos,
            ((Block)configuration.get(BLOCK)).defaultBlockState(),
            (Integer)configuration.get(MAX_LENGTH),
            configuration.getAsOptional(TIP_BLOCK).<BlockState>map(Block::defaultBlockState).orElse(null),
            worldgen,
            configuration
         );
      }
   }

   protected void placeVines(
      LevelAccessor level,
      BlockPos vinePos,
      BlockState vinesState,
      int maxLength,
      @Nullable BlockState tipState,
      boolean worldGen,
      GenFeatureConfiguration configuration
   ) {
      int len = worldGen ? Mth.clamp(level.getRandom().nextInt(maxLength) + 3, 3, maxLength) : 1;
      MutableBlockPos mPos = new MutableBlockPos(vinePos.getX(), vinePos.getY(), vinePos.getZ());
      int berriesChance = (Integer)configuration.get(BERRIES_CHANCE);
      tipState = tipState == null ? vinesState : tipState;

      for (int i = 0; i < len; i++) {
         if (!level.isEmptyBlock(mPos)) {
            if (i > 0) {
               mPos.setY(mPos.getY() + 1);
               level.setBlock(mPos, tipState, 3);
            }
            break;
         }

         boolean hasBerries = level.getRandom().nextInt(10) < berriesChance;
         BlockState currentState = i == len - 1 ? tipState : vinesState;
         if (hasBerries && currentState.hasProperty(BERRIES)) {
            currentState = (BlockState)currentState.setValue(BERRIES, true);
         }

         level.setBlock(mPos, currentState, 3);
         mPos.setY(mPos.getY() - 1);
      }
   }
}
