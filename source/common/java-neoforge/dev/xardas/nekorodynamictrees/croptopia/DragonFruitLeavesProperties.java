// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.leaves.PalmLeavesProperties;
import com.dtteam.dynamictrees.block.leaves.PalmLeavesProperties.DynamicPalmLeavesBlock;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class DragonFruitLeavesProperties extends PalmLeavesProperties {
   public static final EntryType<LeavesProperties> TYPE = TypedRegistry.newType(DragonFruitLeavesProperties::new);

   public DragonFruitLeavesProperties(ResourceLocation registryName) {
      super(registryName);
   }

   public Properties getDefaultBlockProperties() {
      return super.getDefaultBlockProperties().mapColor(MapColor.PLANT);
   }

   @Nonnull
   protected DynamicLeavesBlock createDynamicLeaves(@Nonnull Properties properties) {
      return new DragonFruitLeavesProperties.DynamicDragonfruitLeavesBlock(this, properties);
   }

   public static class DynamicDragonfruitLeavesBlock extends DynamicPalmLeavesBlock {
      private static final double hurtMovementDelta = 0.003;

      public DynamicDragonfruitLeavesBlock(LeavesProperties leavesProperties, Properties properties) {
         super(leavesProperties, properties.strength(0.4F).sound(SoundType.WOOL));
      }

      public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entity) {
         boolean damage = false;
         if (entity instanceof LivingEntity) {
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
         } else if (!(entity instanceof ItemEntity)) {
            damage = true;
         }

         if (damage) {
            entity.hurt(worldIn.damageSources().cactus(), 1.0F);
         }
      }
   }
}
