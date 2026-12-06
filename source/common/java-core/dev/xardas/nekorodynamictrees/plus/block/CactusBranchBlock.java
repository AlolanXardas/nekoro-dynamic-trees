package dev.xardas.nekorodynamictrees.plus.block;

import com.dtteam.dynamictrees.DynamicTrees.DestroyMode;
import com.dtteam.dynamictrees.api.cell.Cell;
import com.dtteam.dynamictrees.api.cell.CellNull;
import com.dtteam.dynamictrees.api.network.Connections;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.treedata.TreePart;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.loot.DTLootParameterSets;
import com.dtteam.dynamictrees.loot.entry.SeedItemLootPoolEntry;
import com.dtteam.dynamictrees.loot.function.MultiplyByLogsCount;
import com.dtteam.dynamictrees.loot.function.MultiplyBySticksCount;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.tree.ChunkTreeHelper;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.PlusSettings;
import dev.xardas.nekorodynamictrees.plus.tree.CactusSpecies;
import com.google.common.base.Predicate;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CactusBranchBlock extends BranchBlock {
   public static final EnumProperty<Direction> ORIGIN = EnumProperty.create("origin", Direction.class, (Predicate)dir -> dir != Direction.UP);
   public static final EnumProperty<CactusBranchBlock.CactusThickness> TRUNK_TYPE = EnumProperty.create("type", CactusBranchBlock.CactusThickness.class);
   private static final double hurtMovementDelta = 0.003;

   public CactusBranchBlock(ResourceLocation name, Properties properties) {
      super(name, properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(TRUNK_TYPE, CactusBranchBlock.CactusThickness.TRUNK))
            .setValue(ORIGIN, Direction.DOWN)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{ORIGIN, TRUNK_TYPE});
   }

   public int branchSupport(BlockState blockState, BlockGetter blockAccess, BranchBlock branch, BlockPos pos, Direction dir, int radius) {
      return 0;
   }

   public boolean checkForRot(LevelAccessor level, BlockPos pos, Species species, int fertility, int radius, RandomSource rand, float chance, boolean rapid) {
      return false;
   }

   public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entity) {
      boolean damage = false;
      if (PlusSettings.CACTUS_PRICKLE_ON_MOVE_ONLY && entity instanceof LivingEntity) {
         boolean falling = entity.getDeltaMovement().y < 0.0;
         entity.setDeltaMovement(entity.getDeltaMovement().x * 0.25, entity.getDeltaMovement().y * (falling ? 0.5 : 1.0), entity.getDeltaMovement().z * 0.25);
         if (!worldIn.isClientSide && (entity.xOld != entity.getX() || entity.yOld != entity.getY() || entity.zOld != entity.getZ())) {
            double xMovement = Math.abs(entity.getX() - entity.xOld);
            double yMovement = Math.abs(entity.getY() - entity.yOld);
            double zMovement = Math.abs(entity.getZ() - entity.zOld);
            if (xMovement >= 0.003 || yMovement >= 0.003 || zMovement >= 0.003) {
               damage = true;
            }
         }
      } else if (!(entity instanceof ItemEntity) || PlusSettings.CACTUS_KILL_ITEMS) {
         damage = true;
      }

      if (damage) {
         entity.hurt(worldIn.damageSources().cactus(), 1.0F);
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState returnState = this.defaultBlockState();
      BlockState adjState = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
      boolean trunk = context.getClickedFace() == Direction.UP
         && (adjState.getBlock() != this || adjState.getValue(TRUNK_TYPE) != CactusBranchBlock.CactusThickness.BRANCH);
      return (BlockState)((BlockState)returnState.setValue(
            TRUNK_TYPE, trunk ? CactusBranchBlock.CactusThickness.TRUNK : CactusBranchBlock.CactusThickness.BRANCH
         ))
         .setValue(ORIGIN, context.getClickedFace() != Direction.DOWN ? context.getClickedFace().getOpposite() : Direction.DOWN);
   }

   public Cell getHydrationCell(BlockGetter blockAccess, BlockPos pos, BlockState blockState, Direction dir, LeavesProperties leavesProperties) {
      return CellNull.NULL_CELL;
   }

   protected int getCactusRadius(CactusBranchBlock.CactusThickness trunk) {
      switch (trunk) {
         case BRANCH:
         default:
            return this.getFamily().getSecondaryThickness();
         case TRUNK:
            return this.getFamily().getPrimaryThickness();
         case CORE:
            return 7;
      }
   }

   public int getRadius(BlockState blockState) {
      return blockState.getBlock() == this ? this.getCactusRadius((CactusBranchBlock.CactusThickness)blockState.getValue(TRUNK_TYPE)) : 0;
   }

   public int setRadius(LevelAccessor world, BlockPos pos, int radius, @Nullable Direction originDir, int flags) {
      destroyMode = DestroyMode.SET_RADIUS;
      world.setBlock(pos, (BlockState)this.getStateForRadius(radius).setValue(ORIGIN, (Direction)Objects.requireNonNullElse(originDir, Direction.DOWN)), flags);
      destroyMode = DestroyMode.SLOPPY;
      return radius;
   }

   public int probabilityForBlock(BlockState blockState, BlockGetter blockAccess, BlockPos pos, BranchBlock from) {
      return this.isSameTree(from) ? this.getRadius(blockState) + 2 : 0;
   }

   public GrowSignal growIntoAir(Level world, BlockPos pos, GrowSignal signal) {
      Direction originDir = signal.dir.getOpposite();
      CactusBranchBlock.CactusThickness trunk;
      if (signal.getSpecies() instanceof CactusSpecies) {
         trunk = ((CactusSpecies)signal.getSpecies()).thicknessForBranchPlaced(world, pos, true);
      } else {
         trunk = CactusBranchBlock.CactusThickness.BRANCH;
      }

      if (originDir.getAxis() == Axis.Y || world.getBlockState(pos.above()).getBlock() != this && world.getBlockState(pos.below()).getBlock() != this) {
         if (originDir == Direction.UP) {
            originDir = Direction.DOWN;
         }

         signal.success = world.setBlock(
            pos, (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(TRUNK_TYPE, trunk)).setValue(ORIGIN, originDir), 2
         );
         signal.radius = (float)this.getCactusRadius(trunk);
         return signal;
      } else {
         signal.success = false;
         return signal;
      }
   }

   public GrowSignal growSignal(Level world, BlockPos pos, GrowSignal signal) {
      if (signal.step()) {
         Species species = signal.getSpecies();
         Direction targetDir = species.getGrowthLogicKit().selectNewDirection(new DirectionSelectionContext(world, pos, signal.getSpecies(), this, signal));
         signal.doTurn(targetDir);
         BlockPos deltaPos = pos.relative(targetDir);
         BlockState deltaState = world.getBlockState(deltaPos);
         TreePart treepart = TreeHelper.getTreePart(deltaState);
         if (treepart == this) {
            signal = treepart.growSignal(world, deltaPos, signal);
         } else if (world.isEmptyBlock(deltaPos)) {
            signal = this.growIntoAir(world, deltaPos, signal);
         }

         BlockState thisState = world.getBlockState(pos);
         if (thisState.getBlock() == this && species instanceof CactusSpecies) {
            CactusBranchBlock.CactusThickness isTrunk = (CactusBranchBlock.CactusThickness)thisState.getValue(TRUNK_TYPE);
            CactusBranchBlock.CactusThickness newIsTrunk = ((CactusSpecies)species).thicknessAfterGrowthSignal(world, pos, signal, isTrunk);
            if (isTrunk != newIsTrunk) {
               this.setRadius(world, pos, this.getCactusRadius(newIsTrunk), (Direction)thisState.getValue(ORIGIN));
            }
         }
      }

      return signal;
   }

   public BlockState getStateForRadius(int radius) {
      CactusBranchBlock.CactusThickness thickness = CactusBranchBlock.CactusThickness.BRANCH;
      if (radius >= this.getCactusRadius(CactusBranchBlock.CactusThickness.CORE)) {
         thickness = CactusBranchBlock.CactusThickness.CORE;
      } else if (radius >= this.getCactusRadius(CactusBranchBlock.CactusThickness.TRUNK)) {
         thickness = CactusBranchBlock.CactusThickness.TRUNK;
      }

      return (BlockState)this.defaultBlockState().setValue(TRUNK_TYPE, thickness);
   }

   public Connections getConnectionData(@Nonnull BlockAndTintGetter world, @Nonnull BlockPos pos, @Nonnull BlockState state) {
      Connections connections = new Connections();

      for (Direction dir : Direction.values()) {
         connections.setRadius(dir, this.getSideConnectionRadius(world, pos, dir));
      }

      return connections;
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      int thisRadius = this.getRadius(state);
      VoxelShape shape = Shapes.empty();
      int numConnections = 0;

      for (Direction dir : Direction.values()) {
         int connRadius = this.getSideConnectionRadius(worldIn, pos, dir);
         if (connRadius > 0) {
            numConnections++;
            double radius = (double)Mth.clamp(connRadius, 1, thisRadius) / 16.0;
            double gap = 0.5 - radius;
            AABB aabb = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0).inflate(radius);
            aabb = aabb.move((double)dir.getStepX() * gap, (double)dir.getStepY() * gap, (double)dir.getStepZ() * gap).move(0.5, 0.5, 0.5);
            shape = Shapes.joinUnoptimized(shape, Shapes.create(aabb), BooleanOp.OR);
         }
      }

      if (state.getValue(TRUNK_TYPE) == CactusBranchBlock.CactusThickness.BRANCH
         && numConnections == 1
         && ((Direction)state.getValue(ORIGIN)).getAxis().isHorizontal()) {
         double radius = (double)Mth.clamp(this.getCactusRadius(CactusBranchBlock.CactusThickness.BRANCH), 1, thisRadius) / 16.0;
         double gap = 0.5 - radius;
         AABB aabb = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0).inflate(radius);
         aabb = aabb.move((double)Direction.UP.getStepX() * gap, (double)Direction.UP.getStepY() * gap, (double)Direction.UP.getStepZ() * gap)
            .move(0.5, 0.5, 0.5);
         shape = Shapes.joinUnoptimized(shape, Shapes.create(aabb), BooleanOp.OR);
      }

      double min = 0.5 - (double)thisRadius / 16.0;
      double max = 0.5 + (double)thisRadius / 16.0;
      return Shapes.joinUnoptimized(shape, Shapes.create(new AABB(min, min, min, max, max, max)), BooleanOp.OR);
   }

   public int getRadiusForConnection(BlockState blockState, BlockGetter blockAccess, BlockPos pos, BranchBlock from, Direction side, int fromRadius) {
      return this.getRadius(blockState);
   }

   protected int getSideConnectionRadius(BlockGetter blockAccess, BlockPos pos, Direction side) {
      BlockPos deltaPos = pos.relative(side);
      BlockState otherState = ChunkTreeHelper.getStateSafe(blockAccess, deltaPos);
      BlockState state = ChunkTreeHelper.getStateSafe(blockAccess, pos);
      if (otherState != null && state != null && state.getBlock() == this) {
         if (otherState.getBlock() != this || otherState.getValue(ORIGIN) != side.getOpposite() && state.getValue(ORIGIN) != side) {
            return side != Direction.DOWN || state.getValue(ORIGIN) != side || otherState.getBlock() != this && !(otherState.getBlock() instanceof SoilBlock)
               ? 0
               : this.getCactusRadius((CactusBranchBlock.CactusThickness)state.getValue(TRUNK_TYPE));
         } else {
            return Math.min(
               this.getCactusRadius((CactusBranchBlock.CactusThickness)state.getValue(TRUNK_TYPE)),
               this.getCactusRadius((CactusBranchBlock.CactusThickness)otherState.getValue(TRUNK_TYPE))
            );
         }
      } else {
         return 0;
      }
   }

   public MapSignal analyse(BlockState blockState, LevelAccessor world, BlockPos pos, @Nullable Direction fromDir, MapSignal signal) {
      if (signal.depth++ < 32) {
         BlockState state = world.getBlockState(pos);
         signal.run(blockState, world, pos, fromDir);

         for (Direction dir : Direction.values()) {
            if (dir != fromDir) {
               BlockPos deltaPos = pos.relative(dir);
               BlockState deltaState = world.getBlockState(deltaPos);
               if (deltaState.getBlock() == this && deltaState.getValue(ORIGIN) == dir.getOpposite()) {
                  signal = ((TreePart)deltaState.getBlock()).analyse(deltaState, world, deltaPos, dir.getOpposite(), signal);
               } else if (state.getBlock() == this && state.getValue(ORIGIN) == dir) {
                  signal = TreeHelper.getTreePart(deltaState).analyse(deltaState, world, deltaPos, dir.getOpposite(), signal);
               }

               if (signal.foundRoot && signal.localRootDir == null && fromDir == null) {
                  signal.localRootDir = dir;
               }
            }
         }

         signal.returnRun(blockState, world, pos, fromDir);
      } else {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof BranchBlock) {
            BranchBlock branch = (BranchBlock)state.getBlock();
            branch.breakDeliberate(world, pos, DestroyMode.OVERFLOW);
         }

         signal.overflow = true;
      }

      signal.depth--;
      return signal;
   }

   public net.minecraft.world.level.storage.loot.LootTable.Builder createBranchDrops(Provider registries) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  LootItem.lootTableItem((ItemLike)this.getPrimitiveLog().get())
                     .apply(MultiplyByLogsCount.multiplyByLogsCount())
                     .apply(ApplyExplosionDecay.explosionDecay())
               )
         )
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(SeedItemLootPoolEntry.lootTableSeedItem().apply(MultiplyBySticksCount.multiplyBySticksCount()).apply(ApplyExplosionDecay.explosionDecay()))
         )
         .setParamSet(DTLootParameterSets.BRANCHES);
   }

   public static enum CactusThickness implements StringRepresentable {
      BRANCH("branch", 4),
      TRUNK("trunk", 5),
      CORE("core", 7);

      final String name;
      final int radius;

      private CactusThickness(String name, int radius) {
         this.name = name;
         this.radius = radius;
      }

      public int getRadius() {
         return this.radius;
      }

      @Override
      public String toString() {
         return this.name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
