// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.systems.poissondisc.Vec2i;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapBlock;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.MushroomCapDisc;
import java.util.LinkedList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class WartyCapProperties extends CapProperties {
   public static final EntryType<CapProperties> TYPE = TypedRegistry.newType(WartyCapProperties::new);
   protected Block shroomlightBlock = Blocks.SHROOMLIGHT;
   protected float extraWartChance = 0.5F;
   protected float shroomlightUpChance = 0.02F;
   protected float shroomlightDownChance = 0.2F;
   protected boolean shroomlightRequireSupport = true;

   public WartyCapProperties(ResourceLocation registryName) {
      super(registryName);
   }

   protected String getBlockRegistryNameSuffix() {
      return "_wart";
   }

   protected String getCenterBlockRegistryNameSuffix() {
      return "_wart_center";
   }

   public void setShroomlightBlock(Block shroomlightBlock) {
      this.shroomlightBlock = shroomlightBlock;
   }

   public Block getShroomlightBlock() {
      return this.shroomlightBlock;
   }

   public void setShroomlightUpChance(float shroomlightUpChance) {
      this.shroomlightUpChance = shroomlightUpChance;
   }

   public void setShroomlightDownChance(float shroomlightDownChance) {
      this.shroomlightDownChance = shroomlightDownChance;
   }

   public void setShroomlightRequireSupport(boolean shroomlightRequireSupport) {
      this.shroomlightRequireSupport = shroomlightRequireSupport;
   }

   public Properties getDefaultBlockProperties(MapColor mapColor) {
      return Properties.of().mapColor(MapColor.GRASS).strength(1.0F).sound(SoundType.WART_BLOCK);
   }

   protected DynamicCapBlock createDynamicCap(Properties properties) {
      return new DynamicCapBlock(this, properties) {
         public void tick(BlockState pState, ServerLevel level, BlockPos pos, RandomSource pRandom) {
            if (level.getBlockState(pos).getBlock() == this) {
               int dist = (Integer)pState.getValue(DISTANCE);
               boolean supportFound = false;

               for (BlockPos offPos : BlockPos.withinManhattan(pos, 1, 1, 1)) {
                  if (offPos != pos) {
                     BlockState offsetState = level.getBlockState(offPos);
                     if (offsetState.hasProperty(DISTANCE) && (Integer)offsetState.getValue(DISTANCE) == dist - 1
                        || dist == 1 && offsetState.getBlock() == this.properties.getDynamicCapCenterBlock().orElse(null)) {
                        supportFound = true;
                        break;
                     }
                  }
               }

               if (!supportFound) {
                  level.destroyBlock(pos, true);
                  BlockState upState = level.getBlockState(pos.above());
                  BlockState downState = level.getBlockState(pos.below());
                  if (upState.is(WartyCapProperties.this.shroomlightBlock)) {
                     level.destroyBlock(pos.above(), true);
                  }

                  if (downState.is(WartyCapProperties.this.shroomlightBlock)) {
                     level.destroyBlock(pos.below(), true);
                  }

                  this.updateNeighborsSurround(level, pos, DynamicCapBlock.class);
               } else {
                  super.tick(pState, level, pos, pRandom);
               }
            }
         }
      };
   }

   protected DynamicCapCenterBlock createDynamicCapCenter(Properties properties) {
      return new DynamicCapCenterBlock(this, properties) {
         public List<BlockPos> getRing(LevelAccessor level, BlockPos pos, int radius) {
            List<Vec2i> ring = MushroomCapDisc.getPrecomputedRing(radius);
            List<BlockPos> positions = new LinkedList<>();

            for (Vec2i vec : ring) {
               BlockPos ringPos = new BlockPos(pos.getX() + vec.x, pos.getY(), pos.getZ() + vec.z);
               if (this.properties.isPartOfCap(level.getBlockState(ringPos))) {
                  positions.add(ringPos);
                  if (this.properties.isPartOfCap(level.getBlockState(ringPos.above()))) {
                     positions.add(ringPos.above());
                  }

                  if (this.properties.isPartOfCap(level.getBlockState(ringPos.below()))) {
                     positions.add(ringPos.below());
                  }
               }
            }

            return positions;
         }

         public void clearRing(LevelAccessor level, BlockPos pos, int radius) {
            for (Vec2i vec : MushroomCapDisc.getPrecomputedRing(radius)) {
               BlockPos ringPos = new BlockPos(pos.getX() + vec.x, pos.getY(), pos.getZ() + vec.z);
               if (this.properties.isPartOfCap(level.getBlockState(ringPos))) {
                  BlockState upState = level.getBlockState(ringPos.above());
                  BlockState downState = level.getBlockState(ringPos.below());
                  if (this.properties.isPartOfCap(upState) || upState.is(WartyCapProperties.this.shroomlightBlock)) {
                     level.setBlock(ringPos.above(), Blocks.AIR.defaultBlockState(), 2);
                  }

                  if (this.properties.isPartOfCap(downState) || downState.is(WartyCapProperties.this.shroomlightBlock)) {
                     level.setBlock(ringPos.below(), Blocks.AIR.defaultBlockState(), 2);
                  }

                  level.setBlock(ringPos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }

         public boolean placeRing(LevelAccessor level, BlockPos pos, int radius, int step, boolean yMoved, boolean negFactor) {
            List<Vec2i> ring = MushroomCapDisc.getPrecomputedRing(radius);
            int placed = 0;
            int notPlaced = 0;
            int age = 0;

            for (int i = 0; i < 8; i++) {
               BlockPos searchPos = pos.above((negFactor ? -1 : 1) * i);
               BlockState searchState = level.getBlockState(searchPos);
               if (searchState.hasProperty(AGE)) {
                  age = (Integer)searchState.getValue(AGE);
                  break;
               }
            }

            boolean lastRing = step == age;

            for (Vec2i vec : ring) {
               BlockPos ringPos = new BlockPos(pos.getX() + vec.x, pos.getY(), pos.getZ() + vec.z);
               if (canCapReplace(level.getBlockState(ringPos))) {
                  BlockState placeCapState = this.getStateForAge(
                     this.properties,
                     step,
                     new Vec2i(-vec.x, -vec.z),
                     yMoved,
                     negFactor,
                     this.properties.isPartOfCap(level.getBlockState(ringPos.above())),
                     lastRing
                  );
                  level.setBlock(ringPos, placeCapState, 2);
                  if (step <= 8 && step > 1) {
                     this.placeExtraWart(level, ringPos.above(), placeCapState, true, WartyCapProperties.this.shroomlightUpChance);
                     this.placeExtraWart(level, ringPos.below(), placeCapState, false, WartyCapProperties.this.shroomlightDownChance);
                  }

                  placed++;
               } else {
                  notPlaced++;
               }
            }

            return placed >= notPlaced;
         }

         private void placeExtraWart(LevelAccessor level, BlockPos ringPos, BlockState placeCapState, boolean checkAround, float shroomlightChance) {
            if (level.getRandom().nextFloat() < WartyCapProperties.this.extraWartChance && canCapReplace(level.getBlockState(ringPos))) {
               if (!WartyCapProperties.this.shroomlightRequireSupport && level.getRandom().nextFloat() < shroomlightChance) {
                  level.setBlock(ringPos, WartyCapProperties.this.shroomlightBlock.defaultBlockState(), 2);
                  return;
               }

               boolean canPlace = !checkAround;
               if (checkAround) {
                  for (Direction dir : Plane.HORIZONTAL) {
                     if (this.properties.isPartOfCap(level.getBlockState(ringPos.offset(dir.getNormal())))) {
                        canPlace = true;
                        break;
                     }
                  }
               }

               if (canPlace) {
                  BlockState place = placeCapState;
                  if (level.getRandom().nextFloat() < shroomlightChance) {
                     place = WartyCapProperties.this.shroomlightBlock.defaultBlockState();
                  }

                  level.setBlock(ringPos, place, 2);
               }
            }
         }

         @Nonnull
         private BlockState getStateForAge(
            CapProperties properties, int age, Vec2i centerDirection, boolean yMoved, boolean negativeFactor, boolean topIsCap, boolean lastRing
         ) {
            boolean[] dirs = new boolean[]{lastRing, !topIsCap, true, true, true, true};
            if (yMoved || age == 1) {
               for (Direction dir : Plane.HORIZONTAL) {
                  float dot = (float)(dir.getNormal().getX() * centerDirection.x + dir.getNormal().getZ() * centerDirection.z);
                  if (dot >= 0.0F) {
                     dirs[negativeFactor ? dir.getOpposite().ordinal() : dir.ordinal()] = false;
                  }
               }
            }

            return properties.getDynamicCapState(age, dirs);
         }
      };
   }
}
