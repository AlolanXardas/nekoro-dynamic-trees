// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.block.pod.PodBlock;
import com.dtteam.dynamictrees.tree.TreeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class PalmPod extends Pod {
   public static final EntryType<Pod> TYPE = TypedRegistry.newType(PalmPod::new);

   public PalmPod(ResourceLocation registryName) {
      super(registryName);
   }

   protected PodBlock createBlock(Properties properties) {
      return new PodBlock(properties, this) {
         public boolean isSupported(LevelReader world, BlockPos pos, BlockState state) {
            BlockState branchState = world.getBlockState(pos.relative((Direction)state.getValue(HorizontalDirectionalBlock.FACING)));
            BranchBlock branch = TreeHelper.getBranch(branchState);
            return branch != null && branch.getRadius(branchState) >= 2;
         }
      };
   }
}
