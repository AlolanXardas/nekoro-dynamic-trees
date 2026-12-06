package dev.xardas.nekorodynamictrees.plus.systems.featuregen;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.systems.genfeature.FruitGenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.systems.season.SeasonHelper;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.CoordUtils;
import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class CactusFruitGenFeature extends FruitGenFeature {
   public CactusFruitGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{FRUIT, QUANTITY, FRUITING_RADIUS, PLACE_CHANCE});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)new GenFeatureConfiguration(this)
                  .with(FRUIT, Fruit.NULL))
               .with(QUANTITY, 2))
            .with(FRUITING_RADIUS, 4))
         .with(PLACE_CHANCE, 0.6F);
   }

   public boolean shouldApply(Species species, GenFeatureConfiguration configuration) {
      return species.hasFruit((Fruit)configuration.get(FRUIT));
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      if (context.endPoints().isEmpty()) {
         return false;
      } else {
         int qty = (Integer)configuration.get(QUANTITY);
         qty = (int)((float)qty * context.fruitProductionFactor());

         for (int i = 0; i < qty; i++) {
            BlockPos endPoint = (BlockPos)context.endPoints().get(context.random().nextInt(context.endPoints().size()));
            this.placeDuringWorldGen(
               configuration, context.species(), context.level(), context.pos().above(), endPoint, context.isWorldGen(), context.seasonValue()
            );
         }

         return true;
      }
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      if (context.fertility() != 0) {
         return false;
      } else {
         LevelAccessor world = context.level();
         BlockState blockState = world.getBlockState(context.treePos());
         BranchBlock branch = TreeHelper.getBranch(blockState);
         Fruit fruit = (Fruit)configuration.get(FRUIT);
         if (branch != null && branch.getRadius(blockState) >= (Integer)configuration.get(FRUITING_RADIUS) && context.natural()) {
            BlockPos rootPos = context.pos();
            float fruitingFactor = fruit.seasonalFruitProductionFactor(context.levelContext(), rootPos);
            if (fruitingFactor > fruit.getRequiredProductionFactor() && fruitingFactor > world.getRandom().nextFloat()) {
               FindEndsNode endFinder = new FindEndsNode();
               TreeHelper.startAnalysisFromRoot(world, rootPos, new MapSignal(new NodeInspector[]{endFinder}));
               List<BlockPos> endPoints = endFinder.getEnds();
               int qty = (Integer)configuration.get(QUANTITY);
               if (!endPoints.isEmpty()) {
                  for (int i = 0; i < qty; i++) {
                     BlockPos endPoint = endPoints.get(world.getRandom().nextInt(endPoints.size()));
                     this.place(
                        configuration, context.species(), world, rootPos.above(), endPoint, SeasonHelper.getSeasonValue(context.levelContext(), rootPos)
                     );
                  }
               }
            }
         }

         return true;
      }
   }

   protected boolean shouldPlace(GenFeatureConfiguration configuration, LevelAccessor world, BlockPos pos) {
      BlockState belowState = world.getBlockState(pos.below());
      return pos != BlockPos.ZERO
         && (CoordUtils.coordHashCode(pos, 0) & 6) == 0
         && world.getRandom().nextFloat() <= (Float)configuration.get(PLACE_CHANCE)
         && world.getBlockState(pos).canBeReplaced()
         && (
            !(belowState.getBlock() instanceof CactusBranchBlock)
               || belowState.getValue(CactusBranchBlock.TRUNK_TYPE) == CactusBranchBlock.CactusThickness.BRANCH
         );
   }

   protected void place(GenFeatureConfiguration configuration, Species species, LevelAccessor world, BlockPos treePos, BlockPos branchPos, Float seasonValue) {
      BlockPos fruitPos = branchPos.above();
      if (this.shouldPlace(configuration, world, fruitPos)) {
         ((Fruit)configuration.get(FRUIT)).place(world, fruitPos, seasonValue);
      }
   }

   protected void placeDuringWorldGen(
      GenFeatureConfiguration configuration, Species species, LevelAccessor level, BlockPos treePos, BlockPos branchPos, boolean worldGen, Float seasonValue
   ) {
      BlockPos fruitPos = branchPos.above();
      if (this.shouldPlaceDuringWorldGen(configuration, level, fruitPos)) {
         ((Fruit)configuration.get(FRUIT)).placeDuringWorldGen(level, fruitPos, seasonValue);
      }
   }
}
