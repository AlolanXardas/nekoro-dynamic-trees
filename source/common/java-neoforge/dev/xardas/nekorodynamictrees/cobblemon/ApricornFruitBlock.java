package dev.xardas.nekorodynamictrees.cobblemon;

import java.util.List;

import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.google.common.collect.Lists;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.NekoroDynamicTreesNeoForge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An apricorn that sometimes falls when ripe while a player is near the tree and hurts whoever it lands on (damage
 * type falling_fruit/apricorn), like the coconut. An arrow or other projectile knocks it down (CobblemonTrees).
 * Based on Dynamic Trees for Cobblemon by nachorhsz (MIT).
 */
public class ApricornFruitBlock extends FruitBlock {
    private static final float FALL_CHANCE = 0.005F;
    private static final double PLAYER_DISTANCE = 10.0;
    private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            NekoroDynamicTrees.id("falling_fruit/apricorn"));

    public ApricornFruitBlock(Properties properties, Fruit fruit) {
        super(properties, fruit);
    }

    /** Hangs under leaves or a thin branch. */
    @Override
    public boolean isSupported(LevelReader level, BlockPos pos, BlockState state) {
        BlockState above = level.getBlockState(pos.above());
        BranchBlock branch = TreeHelper.getBranch(above);
        return branch != null ? branch.getRadius(above) <= 3 : above.getBlock() instanceof DynamicLeavesBlock;
    }

    @Override
    public void doTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean ripe = getAge(state) >= fruit.getMaxAge();
        if (!(ripe && random.nextFloat() <= FALL_CHANCE && fall(state, level, pos, true))) {
            super.doTick(state, level, pos, random);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!isSupported(level, pos, state) && !fall(state, level, pos, true)) {
            super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        }
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return fruit.getBlockShape(getAge(state));
    }

    /** The ground under the tree: the first soil block below. */
    private static int rootY(Level level, BlockPos pos) {
        for (int i = 0; i < 20; i++) {
            if (level.getBlockState(pos.below(i)).getBlock() instanceof SoilBlock) {
                return pos.below(i).getY();
            }
        }
        return pos.getY();
    }

    /** Knocked down by a projectile: falls if there is room, else drops where it is. */
    void knockDown(BlockState state, Level level, BlockPos pos) {
        if (!fall(state, level, pos, false) && !level.isClientSide()) {
            level.destroyBlock(pos, true);
        }
    }

    private boolean fall(BlockState state, Level level, BlockPos pos, boolean needsPlayer) {
        if (level.isClientSide() || !level.isLoaded(pos) || pos.getY() < level.getMinBuildHeight()
                || !FallingBlock.isFree(level.getBlockState(pos.below()))
                || needsPlayer && !level.hasNearbyAlivePlayer(pos.getX(), rootY(level, pos), pos.getZ(), PLAYER_DISTANCE)) {
            return false;
        }
        level.addFreshEntity(new Falling(level, pos, state));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        return true;
    }

    private static final class Falling extends FallingBlockEntity {
        private final BlockPos from;

        Falling(Level level, BlockPos pos, BlockState state) {
            super(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, state);
            this.from = pos;
        }

        @Override
        public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
            int blocks = (int) Math.ceil(fallDistance - 1.0F);
            if (blocks > 0) {
                DamageSource hit = new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DAMAGE));
                for (Entity entity : Lists.newArrayList(level().getEntities(this, getBoundingBox()))) {
                    if (entity instanceof LivingEntity) {
                        entity.hurt(hit, (float) Math.min(blocks * 2.0F, 40.0) * multiplier);
                        level().playSound(null, from, NekoroDynamicTreesNeoForge.FRUIT_BONK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                }
            }
            return false;
        }

        @Override
        public ItemEntity spawnAtLocation(ItemStack stack, float offsetY) {
            ItemStack drop = ItemStack.EMPTY;
            if (level() instanceof ServerLevel server) {
                List<ItemStack> drops = Block.getDrops(getBlockState(), server, blockPosition(), null);
                if (!drops.isEmpty()) {
                    drop = drops.get(0);
                }
            }
            return super.spawnAtLocation(drop, offsetY);
        }
    }
}
