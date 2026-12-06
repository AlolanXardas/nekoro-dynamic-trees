// Ported from Dynamic Trees for Croptopia by Max Hyper and Groupix05 (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.item.Seed;
import com.dtteam.dynamictrees.tree.species.Species;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.NotNull;

public class BananaSuckerBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<BananaSuckerBlock> CODEC = simpleCodec(BananaSuckerBlock::new);
   protected static final VoxelShape SHAPE_E = Shapes.box(0.0, 0.0, 0.375, 0.25, 0.9375, 0.625);
   protected static final VoxelShape SHAPE_W = Shapes.box(0.75, 0.0, 0.375, 1.0, 0.9375, 0.625);
   protected static final VoxelShape SHAPE_N = Shapes.box(0.375, 0.0, 0.75, 0.625, 0.9375, 1.0);
   protected static final VoxelShape SHAPE_S = Shapes.box(0.375, 0.0, 0.0, 0.625, 0.9375, 0.25);
   private Item seed;

   public BananaSuckerBlock(Properties properties) {
      super(properties);
   }

   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING}));
   }

   public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
      return pFacing == Direction.DOWN && !pState.canSurvive(pLevel, pCurrentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
   }

   protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(BlockTags.DIRT) || state.getBlock() instanceof FarmBlock;
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos blockpos = pos.below();
      BlockState belowBlockState = level.getBlockState(blockpos);
      TriState soilDecision = belowBlockState.canSustainPlant(level, blockpos, Direction.UP, state);
      return !soilDecision.isDefault() ? soilDecision.isTrue() : this.mayPlaceOn(belowBlockState, level, blockpos);
   }

   @Nonnull
   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case EAST -> SHAPE_E;
         case SOUTH -> SHAPE_S;
         case WEST -> SHAPE_W;
         default -> SHAPE_N;
      };
   }

   @NotNull
   public Item asItem() {
      if (this.seed == null) {
         Optional<Seed> fetch = ((Species)Species.REGISTRY.get(Croptopia.id("banana"))).getSeed();
         if (fetch.isPresent()) {
            this.seed = (Item)fetch.get();
         } else {
            this.seed = Items.AIR;
         }
      }

      return this.seed;
   }
}
