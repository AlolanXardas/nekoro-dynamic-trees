package dev.xardas.nekorodynamictrees.vinery;

import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.vinery.core.registry.ObjectRegistry;
import net.satisfy.vinery.platform.PlatformHelper;

/**
 * Dynamic leaves that grow apples or dark cherries like Vinery's own leaves: age 0 and 1 without fruit, age 2 unripe
 * fruit, age 3 ripe. Right-click ripe leaves to pick the fruit; bone meal moves them one stage on. About a third of the
 * leaves bear fruit, chosen by position, so it works the same for trees from world generation (whose leaves never go
 * through a placement hook). Based on Dynamic Trees: Let's Do Compat (MIT).
 */
public class VineryFruitingLeavesBlock extends DynamicLeavesBlock implements BonemealableBlock {
    public static final BooleanProperty HAS_FRUIT = BooleanProperty.create("has_fruit");
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);

    private final boolean cherry;

    public VineryFruitingLeavesBlock(LeavesProperties properties, Properties blockProperties, boolean cherry) {
        super(properties, blockProperties);
        this.cherry = cherry;
        registerDefaultState(defaultBlockState().setValue(HAS_FRUIT, false).setValue(AGE, 0));
        // the super constructor stored its default state before this one was set
        properties.setDynamicLeavesState(defaultBlockState());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HAS_FRUIT, AGE);
    }

    /** Whether the leaves at this position bear fruit: about a third of them, the same every time. */
    private static boolean bearsFruit(BlockPos pos) {
        return Math.floorMod(Mth.getSeed(pos), 10) < 3;
    }

    /** Keeps the fruit when Dynamic Trees replaces the leaves with another hydration. */
    @Override
    public BlockState getLeavesBlockStateForPlacement(net.minecraft.world.level.LevelAccessor level, BlockPos pos,
                                                      BlockState newState, int oldHydro, boolean worldGen) {
        BlockState old = level.getBlockState(pos);
        if (newState.is(this) && old.is(this)) {
            return newState.setValue(HAS_FRUIT, old.getValue(HAS_FRUIT)).setValue(AGE, old.getValue(AGE));
        }
        return newState;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return super.isRandomlyTicking(state) || !state.getValue(HAS_FRUIT) || state.getValue(AGE) < 3;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        BlockState current = level.getBlockState(pos);
        if (current.is(this) && bearsFruit(pos) && level.getRawBrightness(pos, 0) > 9
                && random.nextDouble() < (cherry ? PlatformHelper.getCherryGrowthChance() : PlatformHelper.getAppleGrowthChance())) {
            advance(current, level, pos);
        }
    }

    private void advance(BlockState state, ServerLevel level, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age >= 3) {
            return;
        }
        BlockState next = state.setValue(AGE, age + 1).setValue(HAS_FRUIT, age + 1 >= 2);
        level.setBlock(pos, next, 2);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(next));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(HAS_FRUIT) && state.getValue(AGE) == 3) {
            if (!level.isClientSide) {
                int count = level.random.nextBoolean() ? level.random.nextInt(1, 4) : 1;
                popResourceFromFace(level, pos, hit.getDirection(),
                        new ItemStack(cherry ? ObjectRegistry.CHERRY.get() : Items.APPLE, count));
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlock(pos, state.setValue(HAS_FRUIT, false).setValue(AGE, 1), 2);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < 3;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        advance(state, level, pos);
    }
}
