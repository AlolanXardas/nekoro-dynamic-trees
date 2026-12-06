// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class OffsetFruit extends Fruit {
   public static final EntryType<Fruit> TYPE = TypedRegistry.newType(OffsetFruit::new);

   public OffsetFruit(ResourceLocation registryName) {
      super(registryName);
   }

   protected FruitBlock createBlock(Properties properties) {
      return new FruitBlock(properties, this) {
         public boolean isSupported(LevelReader world, BlockPos pos, BlockState state) {
            return world.getBlockState(pos.above()).getBlock() instanceof LeavesBlock || world.getBlockState(pos.above(2)).getBlock() instanceof LeavesBlock;
         }
      };
   }
}
