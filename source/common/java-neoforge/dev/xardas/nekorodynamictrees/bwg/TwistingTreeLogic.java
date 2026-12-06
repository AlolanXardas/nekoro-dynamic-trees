// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class TwistingTreeLogic extends VariateHeightLogic {
   public static final ConfigurationProperty<Float> CHANCE_TO_SPLIT = ConfigurationProperty.floatProperty("chance_to_split");
   public static final ConfigurationProperty<Integer> DOWN_PROBABILITY = ConfigurationProperty.integer("down_probability");
   public static final ConfigurationProperty<Boolean> SPLIT_ENDS = ConfigurationProperty.bool("split_ends");

   public TwistingTreeLogic(ResourceLocation registryName) {
      super(registryName);
   }

   @Override
   protected GrowthLogicKitConfiguration createDefaultConfiguration() {
      return (GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)((GrowthLogicKitConfiguration)super.createDefaultConfiguration()
                  .with(CHANCE_TO_SPLIT, 0.01F))
               .with(DOWN_PROBABILITY, 0))
            .with(HEIGHT_VARIATION, 3))
         .with(SPLIT_ENDS, true);
   }

   @Override
   protected void registerProperties() {
      this.register(new ConfigurationProperty[]{CHANCE_TO_SPLIT, DOWN_PROBABILITY, HEIGHT_VARIATION, SPLIT_ENDS});
   }

   public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
      LevelAccessor level = context.level();
      GrowSignal signal = context.signal();
      int[] probMap = context.probMap();
      BlockPos pos = context.pos();
      Direction originDir = signal.dir.getOpposite();
      int count = this.validSurroundingBranches(level, pos, originDir, (dir, rad) -> {
         boolean shouldSplit = level.getRandom().nextFloat() < (Float)configuration.get(CHANCE_TO_SPLIT);
         probMap[dir.ordinal()] = rad + (shouldSplit ? 1 : 0);
      });
      if (count == 0 || (Boolean)configuration.get(SPLIT_ENDS) && signal.energy < 3.0F) {
         probMap[0] = (Integer)configuration.get(DOWN_PROBABILITY);
         probMap[1] = context.species().getUpProbability();
         probMap[2] = probMap[3] = probMap[4] = probMap[5] = 1;
      }

      probMap[originDir.ordinal()] = 0;
      return probMap;
   }

   protected int validSurroundingBranches(LevelAccessor level, BlockPos pos, Direction originDir, BiConsumer<Direction, Integer> runForValidDirs) {
      int count = 0;

      for (Direction direction : Direction.values()) {
         if (direction != originDir) {
            int rad = TreeHelper.getRadius(level, pos.offset(direction.getNormal()));
            if (rad > 0) {
               count++;
               runForValidDirs.accept(direction, rad);
            }
         }
      }

      return count;
   }
}
