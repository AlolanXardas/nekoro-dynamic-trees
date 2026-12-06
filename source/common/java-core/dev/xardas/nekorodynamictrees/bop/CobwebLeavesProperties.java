// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.leaves.ScruffyLeavesProperties;
import com.dtteam.dynamictrees.utility.CoordUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class CobwebLeavesProperties extends ScruffyLeavesProperties {
   public static final EntryType<LeavesProperties> TYPE = TypedRegistry.newType(CobwebLeavesProperties::new);
   private static final SoundType WEB_SOUND = new SoundType(1.0F, 1.0F, SoundEvents.VINE_STEP, SoundEvents.VINE_STEP,
      SoundEvents.VINE_STEP, SoundEvents.GRASS_HIT, SoundEvents.VINE_STEP);
   private float leafChance = 0.66F;
   private int maxHydro = 1;

   public CobwebLeavesProperties(ResourceLocation registryName) {
      super(registryName);
   }

   public String getBlockRegistryNameSuffix() {
      return "_web";
   }

   public void setLeafChance(float leafChance) {
      this.leafChance = leafChance;
   }

   public void setMaxHydro(int maxHydro) {
      this.maxHydro = maxHydro;
   }

   @NotNull
   protected DynamicLeavesBlock createDynamicLeaves(Properties properties) {
      return new DynamicLeavesBlock(this, properties.sound(WEB_SOUND)) {
         public void fallOn(Level level, BlockState blockState, BlockPos pos, Entity entity, float fallDistance) {
         }

         public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            entity.makeStuckInBlock(state, new Vec3(0.25, 0.05F, 0.25));
         }

         public int getHydrationLevelFromNeighbors(LevelAccessor level, BlockPos pos, LeavesProperties leavesProperties) {
            int hydro = super.getHydrationLevelFromNeighbors(level, pos, leavesProperties);
            if (hydro <= CobwebLeavesProperties.this.maxHydro) {
               int hash = CoordUtils.coordHashCode(pos, 2) % 1000;
               float rand = (float)hash / 1000.0F;
               if (rand >= CobwebLeavesProperties.this.leafChance) {
                  return 0;
               }
            }

            return hydro;
         }
      };
   }
}
