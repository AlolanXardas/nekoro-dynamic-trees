package dev.xardas.nekorodynamictrees.logic;

import java.util.List;

import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.block.pod.PodBlock;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.google.common.collect.Lists;

import dev.xardas.nekorodynamictrees.NekoroDynamicTreesNeoForge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A ripe pod (coconut) that sometimes falls while a player is near the tree and hurts whoever it lands on.
 * Damage type falling_fruit/<pod>. Based on the falling pod of Dynamic Trees Addon Lib (DT team, MIT).
 */
public class FallingPodBlock extends PodBlock {
    private static final float FALL_CHANCE = 0.005F;
    private static final double PLAYER_DISTANCE = 10.0;

    private final ResourceKey<DamageType> damageType;

    public FallingPodBlock(Properties properties, Pod pod) {
        super(properties, pod);
        ResourceLocation name = pod.getRegistryName();
        damageType = ResourceKey.create(Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "falling_fruit/" + name.getPath()));
    }

    /** Hangs only beside the thick top of the trunk. */
    @Override
    public boolean isSupported(LevelReader level, BlockPos pos, BlockState state) {
        BlockState branchState = level.getBlockState(pos.relative(state.getValue(HorizontalDirectionalBlock.FACING)));
        BranchBlock branch = TreeHelper.getBranch(branchState);
        return branch != null && branch.getRadius(branchState) == 3;
    }

    @Override
    public void doTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean ripe = getAge(state) >= getMaxAge();
        if (!(ripe && random.nextFloat() <= FALL_CHANCE && fall(state, level, pos))) {
            super.doTick(state, level, pos, random);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!isSupported(level, pos, state) && !fall(state, level, pos)) {
            super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        }
    }

    /** The ground under the tree: the soil block below the trunk the pod hangs on. */
    private int rootY(BlockState state, Level level, BlockPos pos) {
        Direction dir = state.getValue(HorizontalDirectionalBlock.FACING);
        for (int i = 0; i < 20; i++) {
            BlockPos below = pos.relative(dir).below(i);
            if (level.getBlockState(below).getBlock() instanceof SoilBlock) {
                return below.getY();
            }
        }
        return pos.getY();
    }

    private boolean fall(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide() || !level.isLoaded(pos) || pos.getY() < level.getMinBuildHeight()
                || !FallingBlock.isFree(level.getBlockState(pos.below()))
                || !level.hasNearbyAlivePlayer(pos.getX(), rootY(state, level, pos), pos.getZ(), PLAYER_DISTANCE)) {
            return false;
        }
        level.addFreshEntity(new Falling(level, pos, state));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        return true;
    }

    private final class Falling extends FallingBlockEntity {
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
                        .getHolderOrThrow(damageType));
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
