// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import org.jetbrains.annotations.NotNull;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.api.voxmap.BlockPosBounds;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap.VoxmapCell;
import com.dtteam.dynamictrees.block.branch.BasicBranchBlock;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.branch.BranchBlock.ItemStackPos;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapBlock;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.MushroomBranchBlock;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomFamily;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class WartyMushroomFamily extends HugeMushroomFamily {
   public static final EntryType<Family> TYPE = TypedRegistry.newType(WartyMushroomFamily::new);

   public WartyMushroomFamily(ResourceLocation name) {
      super(name);
   }

   protected BranchBlock createBranchBlock(ResourceLocation name) {
      BasicBranchBlock branch = new MushroomBranchBlock(name, this.getProperties()) {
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
                           for (BlockPos findPos : mushSpecies.getMushroomShapeKit()
                              .getShapeCluster(new MushroomCapContext(level, endPos.above(), mushSpecies, age))) {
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
                           Block shroomlightBlock = null;
                           if (cap instanceof WartyCapProperties wartyCap) {
                              shroomlightBlock = wartyCap.getShroomlightBlock();
                           }

                           dropList.addAll(cap.getDrops(level, pos, tool, species));
                           BlockPos imPos = pos.immutable();
                           BlockPos relPos = imPos.subtract(cutPos);
                           level.setBlock(imPos, Blocks.AIR.defaultBlockState(), 3);
                           if (shroomlightBlock != null) {
                              BlockState upState = level.getBlockState(imPos.above());
                              BlockState downState = level.getBlockState(imPos.below());
                              if (upState.is(shroomlightBlock)) {
                                 level.destroyBlock(imPos.above(), true);
                              }

                              if (downState.is(shroomlightBlock)) {
                                 level.destroyBlock(imPos.below(), true);
                              }
                           }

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
      };
      if (this.isFireProof()) {
         branch.setFireSpreadSpeed(0).setFlammability(0);
      }

      return branch;
   }
}
