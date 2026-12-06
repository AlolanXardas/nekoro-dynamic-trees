// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.tree.TreeHelper;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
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
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.potionstudios.biomeswevegone.world.level.block.BWGBlocks;
import net.potionstudios.biomeswevegone.world.level.block.plants.tree.branch.TreeBranchBlock;

public class SideBranchPlaceEventHandler {
   static final Map<Supplier<TreeBranchBlock>, Supplier<DynamicWitchHazelBranch>> branches = ImmutableMap.<Supplier<TreeBranchBlock>, Supplier<DynamicWitchHazelBranch>>builder()
      .put(BWGBlocks.WITCH_HAZEL_BRANCH, BWG.WITCH_HAZEL_BRANCH)
      .build();

   public static void onPlayerRightClickBlock(RightClickBlock event) {
      Player player = event.getEntity();
      InteractionHand hand = event.getHand();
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
         Level world = event.getLevel();
         BlockPos branchPos = event.getPos();
         BlockState state = world.getBlockState(branchPos);
         if (TreeHelper.isBranch(state) && TreeHelper.getRadius(world, branchPos) >= 3) {
            BlockPos pos = branchPos.relative(Objects.requireNonNull(event.getFace()));
            if (world.getBlockState(pos).canBeReplaced()) {
               if (!player.isCreative()) {
                  heldItem.shrink(1);
               }

               world.playSound(null, pos, bloomBranch.getSoundType(state, world, pos, player).getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
               BlockPlaceContext context = new BlockPlaceContext(
                  player, hand, heldItem, new BlockHitResult(player.getEyePosition(1.0F), event.getFace(), branchPos, false)
               );
               BlockState placeState = bloomBranch.getStateForPlacement(context);
               if (placeState != null) {
                  world.setBlock(pos, placeState, 3);
                  event.setCancellationResult(InteractionResult.SUCCESS);
                  event.setCanceled(true);
               }
            }
         }
      }
   }
}
