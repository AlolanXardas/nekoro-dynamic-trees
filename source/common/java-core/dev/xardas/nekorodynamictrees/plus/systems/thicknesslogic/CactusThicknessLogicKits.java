package dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.tree.TreeHelper;

import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CactusThicknessLogicKits {
   public static final CactusThicknessLogic PILLAR = new CactusThicknessLogic(Plus.location("pillar")) {
      @Override
      public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
         Level world, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
      ) {
         BlockState upState = world.getBlockState(pos.above());
         BlockState downState = world.getBlockState(pos.below());
         return upState.getBlock() instanceof CactusBranchBlock && downState.getBlock() instanceof CactusBranchBlock
            ? CactusBranchBlock.CactusThickness.TRUNK
            : CactusBranchBlock.CactusThickness.BRANCH;
      }

      @Override
      public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor world, BlockPos pos, boolean isLast) {
         BlockState downState = world.getBlockState(pos.below());
         return !TreeHelper.isRooty(downState) && !isLast ? CactusBranchBlock.CactusThickness.TRUNK : CactusBranchBlock.CactusThickness.BRANCH;
      }
   };
   public static final CactusThicknessLogic PIPE = new CactusThicknessLogic(Plus.location("pipe")) {
      @Override
      public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
         Level world, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
      ) {
         return CactusBranchBlock.CactusThickness.BRANCH;
      }

      @Override
      public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor world, BlockPos pos, boolean isLast) {
         return CactusBranchBlock.CactusThickness.BRANCH;
      }
   };
   public static final CactusThicknessLogic SAGUARO = new CactusThicknessLogic(Plus.location("saguaro")) {
      @Override
      public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
         Level world, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
      ) {
         return currentThickness;
      }

      @Override
      public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor world, BlockPos pos, boolean isLast) {
         BlockState downState = world.getBlockState(pos.below());
         return !TreeHelper.isRooty(downState)
               && (
                  !(downState.getBlock() instanceof CactusBranchBlock)
                     || downState.getValue(CactusBranchBlock.TRUNK_TYPE) != CactusBranchBlock.CactusThickness.TRUNK
                     || downState.getValue(CactusBranchBlock.ORIGIN) != Direction.DOWN
               )
            ? CactusBranchBlock.CactusThickness.BRANCH
            : CactusBranchBlock.CactusThickness.TRUNK;
      }
   };
   public static final CactusThicknessLogic MEGA = new CactusThicknessLogic(Plus.location("mega")) {
      @Override
      public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
         Level world, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
      ) {
         Block down = world.getBlockState(pos.below()).getBlock();
         Block down2 = world.getBlockState(pos.below(2)).getBlock();
         Block down3 = world.getBlockState(pos.below(3)).getBlock();
         return !(down instanceof SoilBlock) && !(down2 instanceof SoilBlock) && !(down3 instanceof SoilBlock)
            ? CactusBranchBlock.CactusThickness.TRUNK
            : CactusBranchBlock.CactusThickness.CORE;
      }

      @Override
      public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor world, BlockPos pos, boolean isLast) {
         Block down = world.getBlockState(pos.below()).getBlock();
         Block down2 = world.getBlockState(pos.below(2)).getBlock();
         Block down3 = world.getBlockState(pos.below(3)).getBlock();
         if (down instanceof SoilBlock || down2 instanceof SoilBlock || down3 instanceof SoilBlock) {
            return CactusBranchBlock.CactusThickness.CORE;
         } else {
            return down instanceof CactusBranchBlock ? CactusBranchBlock.CactusThickness.TRUNK : CactusBranchBlock.CactusThickness.BRANCH;
         }
      }
   };
}
