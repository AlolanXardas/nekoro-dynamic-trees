package dev.xardas.nekorodynamictrees.plus.block;

import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CactusFruitBlock extends FruitBlock {
   public static final BooleanProperty OFFSET = BooleanProperty.create("is_offset");

   public CactusFruitBlock(Properties properties, Fruit fruit) {
      super(properties, fruit);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(OFFSET, false));
   }

   public boolean isSupported(LevelReader world, BlockPos pos, BlockState state) {
      return world.getBlockState(pos.below()).getBlock() instanceof CactusBranchBlock;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{OFFSET}));
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = super.getShape(state, level, pos, context);
      return state.getValue(OFFSET) ? shape.move(0.0, -0.25, 0.0) : shape;
   }
}
