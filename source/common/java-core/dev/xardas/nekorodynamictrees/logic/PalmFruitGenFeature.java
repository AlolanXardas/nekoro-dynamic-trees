package dev.xardas.nekorodynamictrees.logic;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.api.worldgen.LevelContext;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.season.SeasonHelper;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.utility.CoordUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;

/**
 * Pods (coconuts) under the crown of a palm, placed with the tree and grown later.
 * Based on the palm fruit feature of Dynamic Trees Addon Lib (DT team, MIT).
 */
public class PalmFruitGenFeature extends GenFeature {
    public static final ConfigurationProperty<Pod> POD = ConfigurationProperty.property("pod", Pod.class);

    public PalmFruitGenFeature(ResourceLocation name) {
        super(name);
    }

    @Override
    protected void registerProperties() {
        register(POD, QUANTITY, FRUITING_RADIUS, PLACE_CHANCE);
    }

    @Override
    public GenFeatureConfiguration createDefaultConfiguration() {
        return super.createDefaultConfiguration()
                .with(POD, Pod.NULL)
                .with(QUANTITY, 8)
                .with(FRUITING_RADIUS, 6)
                .with(PLACE_CHANCE, 0.25F);
    }

    @Override
    protected boolean postGrow(GenFeatureConfiguration configuration, PostGrowContext context) {
        LevelAccessor level = context.level();
        BlockPos rootPos = context.pos();
        if (TreeHelper.getRadius(level, rootPos.above()) >= configuration.get(FRUITING_RADIUS) && context.natural()
                && level.getRandom().nextInt() % 16 == 0
                && context.species().seasonalFruitProductionFactor(LevelContext.create(level), rootPos) > level.getRandom().nextFloat()) {
            addFruit(configuration, context.levelContext(), rootPos, leavesHeight(rootPos, level).below(), false);
            return true;
        }
        return false;
    }

    private static BlockPos leavesHeight(BlockPos rootPos, LevelAccessor level) {
        for (int y = 1; y < 20; y++) {
            BlockPos pos = rootPos.above(y);
            if (level.getBlockState(pos).getBlock() instanceof LeavesBlock) {
                return pos;
            }
        }
        return rootPos;
    }

    @Override
    protected boolean postGenerate(GenFeatureConfiguration configuration, PostGenerationContext context) {
        LevelAccessor level = context.level();
        boolean placed = false;
        int quantity = (int) (configuration.get(QUANTITY) * context.fruitProductionFactor());
        for (int i = 0; i < quantity; i++) {
            if (!context.endPoints().isEmpty() && level.getRandom().nextFloat() <= configuration.get(PLACE_CHANCE)) {
                addFruit(configuration, context.levelContext(), context.pos(), context.endPoints().get(0), true);
                placed = true;
            }
        }
        return placed;
    }

    private void addFruit(GenFeatureConfiguration configuration, LevelContext context, BlockPos rootPos, BlockPos leavesPos,
                          boolean worldGen) {
        if (rootPos.getY() == leavesPos.getY()) {
            return;
        }
        LevelAccessor level = context.accessor();
        Direction dir = CoordUtils.HORIZONTALS[level.getRandom().nextInt(4)];
        BlockPos pos = leavesPos.relative(dir);
        if (level.getBlockState(pos).canBeReplaced()) {
            Float season = SeasonHelper.getSeasonValue(context, rootPos);
            Pod pod = configuration.get(POD);
            if (worldGen) {
                pod.placeDuringWorldGen(level, pos, season, dir.getOpposite(), 8);
            } else {
                pod.place(level, pos, season, dir.getOpposite(), 8);
            }
        }
    }
}
