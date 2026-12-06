package dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context;

import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

public record MushroomCapContext(LevelAccessor level, BlockPos pos, HugeMushroomSpecies species, Integer age) {
}
