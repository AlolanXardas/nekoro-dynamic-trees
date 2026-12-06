// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.tree.TreeHelper;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.potionstudios.biomeswevegone.world.level.block.BWGBlocks;
import net.potionstudios.biomeswevegone.world.level.block.plants.tree.branch.TreeBranchBlock;

public class SideBranchPlaceEventHandler {
   static final Map<Supplier<TreeBranchBlock>, Supplier<DynamicWitchHazelBranch>> branches = ImmutableMap.<Supplier<TreeBranchBlock>, Supplier<DynamicWitchHazelBranch>>builder()
      .put(BWGBlocks.WITCH_HAZEL_BRANCH, BWG.WITCH_HAZEL_BRANCH)
      .build();

   /** A witch hazel branch used on a thick trunk becomes a side branch; called by the loader code on a right click. */
   public static InteractionResult onUse(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
      ItemStack heldItem = player.getItemInHand(hand);
      Item handItem = player.getItemInHand(hand).getItem();
      Block bloomBranch = null;
      if (handItem instanceof BlockItem handBlockItem && handBlockItem.getBlock() instanceof TreeBranchBlock handBlock) {
         Supplier<TreeBranchBlock> normalBranch = branches.keySet().stream().filter(i -> handBlock.equals(i.get())).findFirst().orElse(null);
         if (normalBranch != null) {
            bloomBranch = (Block)branches.get(normalBranch).get();
         }
      }

      if (bloomBranch != null) {
         BlockPos branchPos = hit.getBlockPos();
         BlockState state = world.getBlockState(branchPos);
         if (TreeHelper.isBranch(state) && TreeHelper.getRadius(world, branchPos) >= 3) {
            BlockPos pos = branchPos.relative(hit.getDirection());
            if (world.getBlockState(pos).canBeReplaced()) {
               if (!player.isCreative()) {
                  heldItem.shrink(1);
               }

               world.playSound(null, pos, bloomBranch.defaultBlockState().getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
               BlockPlaceContext context = new BlockPlaceContext(
                  player, hand, heldItem, new BlockHitResult(player.getEyePosition(1.0F), hit.getDirection(), branchPos, false)
               );
               BlockState placeState = bloomBranch.getStateForPlacement(context);
               if (placeState != null) {
                  world.setBlock(pos, placeState, 3);
                  return InteractionResult.SUCCESS;
               }
            }
         }
      }
      return InteractionResult.PASS;
   }
}
