package dev.xardas.nekorodynamictrees.plus.block.mushroom;

import com.dtteam.dynamictrees.DynamicTrees.DestroyMode;
import com.dtteam.dynamictrees.api.cell.Cell;
import com.dtteam.dynamictrees.api.cell.CellNull;
import com.dtteam.dynamictrees.api.network.BranchDestructionData;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.api.voxmap.BlockPosBounds;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap.VoxmapCell;
import com.dtteam.dynamictrees.block.branch.ThickBranchBlock;
import com.dtteam.dynamictrees.block.branch.BranchBlock.ItemStackPos;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.nodemapper.DestroyerNode;
import com.dtteam.dynamictrees.systems.nodemapper.NetVolumeNode;
import com.dtteam.dynamictrees.systems.nodemapper.SpeciesNode;
import com.dtteam.dynamictrees.systems.nodemapper.StateNode;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.data.DTPLootTableHandler;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomFamily;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

public class MushroomBranchBlock extends ThickBranchBlock {
   public MushroomBranchBlock(ResourceLocation name, Properties properties) {
      super(name, properties);
      this.setFlammability(0);
      this.setFireSpreadSpeed(0);
   }

   @NotNull
   public Cell getHydrationCell(
      @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Direction dir, @NotNull LeavesProperties leavesProperties
   ) {
      return CellNull.NULL_CELL;
   }

   @NotNull
   public GrowSignal growIntoAir(@NotNull Level level, @NotNull BlockPos pos, GrowSignal signal, int fromRadius) {
      if (signal.getSpecies() instanceof HugeMushroomSpecies species) {
         DynamicCapCenterBlock cap = species.getCapCenterBlock().orElse(null);
         if (cap != null) {
            if (fromRadius != this.getFamily().getPrimaryThickness()) {
               return cap.branchOut(level, pos, signal, 0);
            }

            signal.success = cap.tryGrowCap(level, species.getCapProperties(), 0, signal, pos, pos, false);
         } else {
            if (isNextToBranch(level, pos, signal.dir.getOpposite())) {
               signal.success = false;
               return signal;
            }

            this.setRadius(level, pos, this.getFamily().getPrimaryThickness(), null);
            signal.radius = (float)this.getFamily().getSecondaryThickness();
            signal.success = true;
         }

         return signal;
      } else {
         return signal;
      }
   }

   public BranchDestructionData destroyBranchFromNode(Level level, BlockPos cutPos, Direction toolDir, boolean wholeTree, @Nullable LivingEntity entity) {
      BlockState blockState = level.getBlockState(cutPos);
      SpeciesNode speciesNode = new SpeciesNode();
      MapSignal signal = this.analyse(blockState, level, cutPos, null, new MapSignal(new NodeInspector[]{speciesNode}));
      Species species = speciesNode.getSpecies();
      StateNode stateMapper = new StateNode(cutPos);
      this.analyse(blockState, level, cutPos, wholeTree ? null : signal.localRootDir, new MapSignal(new NodeInspector[]{stateMapper}));
      NetVolumeNode volumeSum = new NetVolumeNode();
      DestroyerNode destroyer = new DestroyerNode(species).setPlayer(entity instanceof Player ? (Player)entity : null);
      destroyMode = DestroyMode.HARVEST;
      this.analyse(blockState, level, cutPos, wholeTree ? null : signal.localRootDir, new MapSignal(new NodeInspector[]{volumeSum, destroyer}));
      destroyMode = DestroyMode.SLOPPY;
      List<BlockPos> endPoints = destroyer.getEnds();
      Map<BlockPos, BlockState> destroyedLeaves = new HashMap<>();
      List<ItemStackPos> leavesDropsList = new ArrayList<>();
      this.destroyMushroomCap(level, cutPos, species, entity == null ? ItemStack.EMPTY : entity.getMainHandItem(), endPoints, destroyedLeaves, leavesDropsList);
      endPoints = endPoints.stream().map(p -> p.subtract(cutPos)).collect(Collectors.toList());
      int trunkHeight = 1;

      for (BlockPos iter = new BlockPos(0, 1, 0); stateMapper.getBranchConnectionMap().containsKey(iter); iter = iter.above()) {
         trunkHeight++;
      }

      Direction cutDir = signal.localRootDir;
      if (cutDir == null) {
         cutDir = Direction.DOWN;
      }

      Pair<ResourceLocation, Integer> soilState = getCachedSoilState(level, cutPos.offset(cutDir.getNormal()), true);
      return new BranchDestructionData(
         species,
         stateMapper.getBranchConnectionMap(),
         destroyedLeaves,
         leavesDropsList,
         endPoints,
         volumeSum.getVolume(),
         cutPos,
         cutPos,
         cutDir,
         toolDir,
         trunkHeight,
         soilState
      );
   }

   public void destroyMushroomCap(
      @NotNull Level level,
      @NotNull BlockPos cutPos,
      @NotNull Species species,
      @NotNull ItemStack tool,
      @NotNull List<BlockPos> endPoints,
      @NotNull Map<BlockPos, BlockState> destroyedCapBlocks,
      @NotNull List<ItemStackPos> drops
   ) {
      if (species instanceof HugeMushroomSpecies mushSpecies) {
         if (species.getFamily() instanceof HugeMushroomFamily family) {
            if (!level.isClientSide && !endPoints.isEmpty()) {
               BlockPosBounds bounds = this.getFamily().expandLeavesBlockBounds(new BlockPosBounds(endPoints));
               SimpleVoxmap capMap = new SimpleVoxmap(bounds);

               for (BlockPos endPos : endPoints) {
                  int age = DynamicCapCenterBlock.getCapAge(level, endPos.above());
                  if (age >= 0) {
                     for (BlockPos findPos : mushSpecies.getMushroomShapeKit().getShapeCluster(new MushroomCapContext(level, endPos.above(), mushSpecies, age))) {
                        BlockState findState = level.getBlockState(findPos);
                        if (family.isCompatibleCap(mushSpecies, findState, level, findPos)) {
                           capMap.setVoxel(findPos.getX(), findPos.getY(), findPos.getZ(), (byte)1);
                        }
                     }

                     capMap.setVoxel(endPos, (byte)0);
                  }
               }

               List<ItemStack> dropList = new ArrayList<>();

               for (VoxmapCell cell : capMap.getAllNonZeroCells()) {
                  MutableBlockPos pos = cell.getPos();
                  BlockState state = level.getBlockState(pos);
                  if (family.isCompatibleCap(mushSpecies, state, level, pos)) {
                     dropList.clear();
                     CapProperties cap = this.getCapProperties(state);
                     dropList.addAll(cap.getDrops(level, pos, tool, species));
                     BlockPos imPos = pos.immutable();
                     BlockPos relPos = imPos.subtract(cutPos);
                     level.setBlock(imPos, Blocks.AIR.defaultBlockState(), 3);
                     destroyedCapBlocks.put(relPos, state);
                     dropList.forEach(i -> drops.add(new ItemStackPos(i, relPos)));
                  }
               }
            }
         }
      }
   }

   private CapProperties getCapProperties(BlockState state) {
      if (state.getBlock() instanceof DynamicCapBlock) {
         return Optional.of((DynamicCapBlock)state.getBlock()).map(block -> block.getProperties(state)).orElse(CapProperties.NULL);
      } else {
         return state.getBlock() instanceof DynamicCapCenterBlock
            ? Optional.of((DynamicCapCenterBlock)state.getBlock()).map(block -> block.getProperties(state)).orElse(CapProperties.NULL)
            : CapProperties.NULL;
      }
   }

   public Builder createBranchDrops(Provider registries) {
      return DTPLootTableHandler.createMushroomBranchDrops((Block)this.getPrimitiveLog().get(), registries);
   }
}
