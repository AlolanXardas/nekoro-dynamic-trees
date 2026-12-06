package dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.api.registry.RegistryEntry;
import com.dtteam.dynamictrees.api.registry.SimpleRegistry;
import com.dtteam.dynamictrees.systems.GrowSignal;

import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public abstract class CactusThicknessLogic extends RegistryEntry<CactusThicknessLogic> {
   public static final CactusThicknessLogic NULL_LOGIC = new CactusThicknessLogic(Plus.location("null")) {
      @Override
      public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
         Level world, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
      ) {
         return currentThickness;
      }

      @Override
      public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor world, BlockPos pos, boolean isLast) {
         return CactusBranchBlock.CactusThickness.BRANCH;
      }
   };
   public static final Registry<CactusThicknessLogic> REGISTRY = new SimpleRegistry(CactusThicknessLogic.class, NULL_LOGIC);

   public CactusThicknessLogic(ResourceLocation registryName) {
      super(registryName);
   }

   public abstract CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
      Level var1, BlockPos var2, GrowSignal var3, CactusBranchBlock.CactusThickness var4
   );

   public abstract CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor var1, BlockPos var2, boolean var3);
}
