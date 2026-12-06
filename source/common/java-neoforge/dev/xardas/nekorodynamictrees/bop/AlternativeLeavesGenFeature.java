// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.api.voxmap.BlockPosBounds;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class AlternativeLeavesGenFeature extends GenFeature {
   public static final ConfigurationProperty<Block> ALT_LEAVES = ConfigurationProperty.block("alternative_leaves");

   public AlternativeLeavesGenFeature(ResourceLocation registryName) {
      super(registryName);
   }

   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{ALT_LEAVES, PLACE_CHANCE, QUANTITY});
   }

   @NotNull
   public GenFeatureConfiguration createDefaultConfiguration() {
      return (GenFeatureConfiguration)((GenFeatureConfiguration)((GenFeatureConfiguration)super.createDefaultConfiguration().with(ALT_LEAVES, Blocks.AIR))
            .with(PLACE_CHANCE, 0.5F))
         .with(QUANTITY, 5);
   }

   protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
      BlockPosBounds bounds = context.species().getFamily().expandLeavesBlockBounds(new BlockPosBounds(context.endPoints()));
      return this.setAltLeaves(configuration, context.level(), bounds, context.species());
   }

   protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
      if (context.fertility() == 0) {
         return false;
      } else {
         LevelAccessor level = context.level();
         BlockPos rootPos = context.pos();
         Species species = context.species();
         FindEndsNode endFinder = new FindEndsNode();
         TreeHelper.startAnalysisFromRoot(level, rootPos, new MapSignal(new NodeInspector[]{endFinder}));
         List<BlockPos> endPoints = endFinder.getEnds();
         if (endPoints.isEmpty()) {
            return false;
         } else {
            BlockPos chosenEndPoint = endPoints.get(level.getRandom().nextInt(endPoints.size()));
            BlockPosBounds bounds = species.getFamily().expandLeavesBlockBounds(new BlockPosBounds(chosenEndPoint));
            return this.setAltLeaves(configuration, level, bounds, species);
         }
      }
   }

   private boolean setAltLeaves(GenFeatureConfiguration configuration, LevelAccessor level, BlockPosBounds leafPositions, Species species) {
      boolean worldGen = false;
      if (worldGen) {
         AtomicBoolean isSet = new AtomicBoolean(false);
         leafPositions.iterator()
            .forEachRemaining(
               posx -> {
                  if (level.getRandom().nextFloat() < (Float)configuration.get(PLACE_CHANCE)
                     && level.setBlock(posx, this.getSwapBlockState(configuration, level, species, level.getBlockState(posx), true), 2)) {
                     isSet.set(true);
                  }
               }
            );
         return isSet.get();
      } else {
         boolean isSet = false;
         List<BlockPos> posList = new LinkedList<>();

         for (BlockPos leafPosition : leafPositions) {
            posList.add(new BlockPos(leafPosition));
         }

         if (posList.isEmpty()) {
            return false;
         } else {
            for (int i = 0; i < configuration.get(QUANTITY); i++) {
               BlockPos pos = posList.get(level.getRandom().nextInt(posList.size()));
               if (level.setBlock(pos, this.getSwapBlockState(configuration, level, species, level.getBlockState(pos), false), 2)) {
                  isSet = true;
               }
            }

            return isSet;
         }
      }
   }

   private BlockState getSwapBlockState(GenFeatureConfiguration configuration, LevelAccessor level, Species species, BlockState state, boolean worldgen) {
      DynamicLeavesBlock originalLeaves = (DynamicLeavesBlock)species.getLeavesBlock().orElse(null);
      Block alt = (Block)configuration.get(ALT_LEAVES);
      DynamicLeavesBlock altLeaves = alt instanceof DynamicLeavesBlock ? (DynamicLeavesBlock)alt : null;
      if (originalLeaves != null && altLeaves != null) {
         if (!worldgen && !(level.getRandom().nextFloat() < (Float)configuration.get(PLACE_CHANCE))) {
            if (state.getBlock() == altLeaves) {
               return originalLeaves.properties.getDynamicLeavesState((Integer)state.getValue(LeavesBlock.DISTANCE));
            }
         } else if (state.getBlock() == originalLeaves) {
            return altLeaves.properties.getDynamicLeavesState((Integer)state.getValue(LeavesBlock.DISTANCE));
         }
      }

      return state;
   }
}
