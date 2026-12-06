// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.branch.TrunkShellBlock;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import com.mojang.datafixers.util.Pair;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BranchSproutsGenFeature extends GenFeature {
   public static final ConfigurationProperty<Block> SPROUT_BLOCK = ConfigurationProperty.property("sprout_block", Block.class);
   public static final ConfigurationProperty<Integer> MIN_RADIUS = ConfigurationProperty.integer("min_radius");
   public static final ConfigurationProperty<Integer> MAX_RADIUS = ConfigurationProperty.integer("max_radius");

   public BranchSproutsGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{SPROUT_BLOCK, FRUITING_RADIUS, PLACE_CHANCE, MAX_COUNT, MIN_RADIUS, MAX_RADIUS});
   }

   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)super.createDefaultConfiguration()
                        .with(SPROUT_BLOCK, Blocks.AIR))
                     .with(FRUITING_RADIUS, 8))
                  .with(PLACE_CHANCE, 0.05F))
               .with(MAX_COUNT, 16))
            .with(MIN_RADIUS, 8))
         .with(MAX_RADIUS, 12);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      LevelAccessor world = context.level();
      BlockPos rootPos = context.pos();
      BlockState blockState = world.getBlockState(rootPos.above());
      BranchBlock branch = TreeHelper.getBranch(blockState);
      if (branch != null && branch.getRadius(blockState) >= (Integer)configuration.get(MIN_RADIUS)) {
         int count = 1 + world.getRandom().nextInt((Integer)configuration.get(MAX_COUNT));
         this.placeSprouts(count, configuration, world, rootPos);
      }

      return true;
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      if (context.fertility() == 0) {
         return false;
      } else {
         LevelAccessor world = context.level();
         BlockPos rootPos = context.pos();
         BlockState blockState = world.getBlockState(rootPos.above());
         BranchBlock branch = TreeHelper.getBranch(blockState);
         if (branch != null
            && branch.getRadius(blockState) >= (Integer)configuration.get(MIN_RADIUS)
            && context.natural()
            && world.getRandom().nextFloat() < (Float)configuration.get(PLACE_CHANCE)) {
            this.placeSprouts(1, configuration, world, rootPos);
         }

         return true;
      }
   }

   private void placeSprouts(int count, GenFeatureConfiguration configuration, LevelAccessor world, BlockPos rootPos) {
      List<Pair<BlockPos, Direction>> validSpots = new LinkedList<>();
      BranchSproutsGenFeature.FindSidedBlockNode sproutPlacer = new BranchSproutsGenFeature.FindSidedBlockNode(
         validSpots, (Integer)configuration.get(MIN_RADIUS), (Integer)configuration.get(MAX_RADIUS)
      );
      TreeHelper.startAnalysisFromRoot(world, rootPos, new MapSignal(new NodeInspector[]{sproutPlacer}));
      if (!validSpots.isEmpty()) {
         for (int i = 0; i < count; i++) {
            Pair<BlockPos, Direction> selection = validSpots.get(world.getRandom().nextInt(validSpots.size()));
            BlockPos pos = (BlockPos)selection.getFirst();
            Block block = (Block)configuration.get(SPROUT_BLOCK);
            if (world.getBlockState(pos.below()).getBlock() == block) {
               return;
            }

            world.setBlock(pos, (BlockState)block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, (Direction)selection.getSecond()), 3);
         }
      }
   }

   public static class FindSidedBlockNode implements NodeInspector {
      private final List<Pair<BlockPos, Direction>> validSpots;
      private final int minRadius;
      private final int maxRadius;

      public FindSidedBlockNode(List<Pair<BlockPos, Direction>> spots, int minRadius, int maxRadius) {
         this.validSpots = spots;
         this.minRadius = minRadius;
         this.maxRadius = maxRadius;
      }

      public boolean run(BlockState blockState, LevelAccessor world, BlockPos pos, Direction fromDir) {
         int radius = TreeHelper.getRadius(world, pos);
         if (TreeHelper.isBranch(blockState) && radius >= this.minRadius && radius <= this.maxRadius) {
            boolean found = false;

            for (Direction dir : CoordUtils.HORIZONTALS) {
               BlockPos offsetPos = pos.offset(dir.getNormal());
               BlockState offsetState = world.getBlockState(offsetPos);
               if (offsetState.isAir() || offsetState.getBlock() instanceof TrunkShellBlock) {
                  for (int i = 0; i < radius; i++) {
                     this.validSpots.add(new Pair(offsetPos, dir));
                  }

                  found = true;
               }
            }

            return found;
         } else {
            return false;
         }
      }

      public boolean returnRun(BlockState blockState, LevelAccessor world, BlockPos pos, Direction fromDir) {
         return false;
      }
   }
}
