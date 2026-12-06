package dev.xardas.nekorodynamictrees.logic;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.PositionalSpeciesContext;
import com.dtteam.dynamictrees.utility.CoordUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

/**
 * Maple shape: a straight trunk, branches spreading at the canopy height, the height varying per tree.
 * Based on the maple logic of Dynamic Trees Addon Lib (DT team, MIT).
 */
public class MapleLogic extends GrowthLogicKit {
    public static final ConfigurationProperty<Boolean> FORCE_UP_AFTER_BRANCHING = ConfigurationProperty.bool("force_up_after_branching");
    public static final ConfigurationProperty<Integer> CANOPY_DEPTH = ConfigurationProperty.integer("canopy_depth");
    public static final ConfigurationProperty<Integer> BRANCHING_HEIGHT = ConfigurationProperty.integer("branching_height");
    public static final ConfigurationProperty<Integer> ZIGZAG_UP_CHANCE = ConfigurationProperty.integer("zigzag_up_chance");

    public MapleLogic(ResourceLocation name) {
        super(name);
    }

    @Override
    protected GrowthLogicKitConfiguration createDefaultConfiguration() {
        return super.createDefaultConfiguration()
                .with(FORCE_UP_AFTER_BRANCHING, true)
                .with(HEIGHT_VARIATION, 4)
                .with(CANOPY_DEPTH, 3)
                .with(BRANCHING_HEIGHT, 3)
                .with(ZIGZAG_UP_CHANCE, 5);
    }

    @Override
    protected void registerProperties() {
        register(FORCE_UP_AFTER_BRANCHING, HEIGHT_VARIATION, CANOPY_DEPTH, BRANCHING_HEIGHT, ZIGZAG_UP_CHANCE);
    }

    /** Height changes from tree to tree and slowly over the months. */
    private static int variation(LevelAccessor level, BlockPos pos, int heightVariation) {
        int month = (int) (level.dayTime() / 24000L) / 30;
        return CoordUtils.coordHashCode(pos.above(month), 2) % heightVariation;
    }

    @Override
    public float getEnergy(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
        return super.getEnergy(configuration, context) * context.species().biomeSuitability(context.level(), context.pos())
                + variation(context.level(), context.pos(), configuration.get(HEIGHT_VARIATION));
    }

    @Override
    public int getLowestBranchHeight(GrowthLogicKitConfiguration configuration, PositionalSpeciesContext context) {
        return super.getLowestBranchHeight(configuration, context)
                + variation(context.level(), context.pos(), configuration.get(HEIGHT_VARIATION));
    }

    @Override
    public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
        GrowSignal signal = context.signal();
        int[] probMap = context.probMap();
        int deltaYFromLowest = signal.delta.getY() - configuration.getLowestBranchHeight(context);
        int branchingHeight = configuration.get(BRANCHING_HEIGHT);
        probMap[0] = 0;
        if (!signal.isInTrunk() && deltaYFromLowest >= 0 && deltaYFromLowest <= branchingHeight) {
            boolean goUp = CoordUtils.coordHashCode(context.pos(), 2) % configuration.get(ZIGZAG_UP_CHANCE) == 0
                    || signal.energy % 2.0F == 0.0F && configuration.get(FORCE_UP_AFTER_BRANCHING);
            probMap[1] = goUp ? 1 : 0;
            probMap[2] = probMap[3] = probMap[4] = probMap[5] = goUp ? 0 : 1;
        } else {
            probMap[1] = (!signal.isInTrunk() || deltaYFromLowest < 0)
                    && deltaYFromLowest < branchingHeight + configuration.get(CANOPY_DEPTH)
                    ? context.species().getUpProbability() : 0;
            probMap[2] = probMap[3] = probMap[4] = probMap[5] = 3;
            if (!signal.isInTrunk() && signal.dir != Direction.UP) {
                probMap[signal.dir.ordinal()] += signal.numTurns > 2 ? 0 : 2;
            }
        }
        probMap[signal.dir.getOpposite().ordinal()] = 0;
        return probMap;
    }
}
