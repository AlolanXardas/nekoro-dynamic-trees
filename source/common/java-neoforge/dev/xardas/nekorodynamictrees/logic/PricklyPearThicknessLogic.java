package dev.xardas.nekorodynamictrees.logic;

import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;
import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock.CactusThickness;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/** Thick and thin pads mixed; the bottom one is thick. Based on Addon Lib (DT team, MIT). */
public class PricklyPearThicknessLogic extends CactusThicknessLogic {
    public PricklyPearThicknessLogic(ResourceLocation name) {
        super(name);
    }

    @Override
    public CactusThickness thicknessAfterGrowthSignal(Level level, BlockPos pos, GrowSignal signal, CactusThickness current) {
        return CoordUtils.coordHashCode(pos, 3) % 2 == 0 ? CactusThickness.TRUNK : CactusThickness.BRANCH;
    }

    @Override
    public CactusThickness thicknessForBranchPlaced(LevelAccessor level, BlockPos pos, boolean isLast) {
        return TreeHelper.isRooty(level.getBlockState(pos.below())) ? CactusThickness.TRUNK : CactusThickness.BRANCH;
    }
}
