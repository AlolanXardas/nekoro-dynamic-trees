package dev.xardas.nekorodynamictrees.logic;

import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext;
import com.dtteam.dynamictrees.utility.MathUtils;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Prickly pear pads never grow downward. Based on Dynamic Trees Addon Lib (DT team, MIT). */
public class PricklyPearLogic extends GrowthLogicKit {
    public PricklyPearLogic(ResourceLocation name) {
        super(name);
    }

    @Override
    public Direction selectNewDirection(GrowthLogicKitConfiguration configuration, DirectionSelectionContext context) {
        int[] probMap = configuration.populateDirectionProbabilityMap(new DirectionManipulationContext(context.level(),
                context.pos(), context.species(), context.branch(), context.signal(),
                context.branch().getRadius(context.level().getBlockState(context.pos())), new int[6]));
        probMap[Direction.DOWN.ordinal()] = 0;
        int choice = MathUtils.selectRandomFromDistribution(context.signal().rand, probMap);
        return Direction.values()[choice != -1 ? choice : 1];
    }
}
