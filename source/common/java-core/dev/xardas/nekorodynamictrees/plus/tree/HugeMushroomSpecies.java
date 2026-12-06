package dev.xardas.nekorodynamictrees.plus.tree;

import com.dtteam.dynamictrees.DynamicTrees;
import com.dtteam.dynamictrees.DynamicTrees.DestroyMode;
import com.dtteam.dynamictrees.api.network.BranchDestructionData;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.api.registry.RegistryEntry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.api.season.ClimateZoneType;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap.VoxmapCell;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.block.soil.SoilHelper;
import com.dtteam.dynamictrees.block.soil.SpeciesBlockEntity;
import com.dtteam.dynamictrees.data.tags.DTBlockTags;
import com.dtteam.dynamictrees.data.tags.DTItemTags;
import com.dtteam.dynamictrees.platform.Services;
import com.dtteam.dynamictrees.registry.DTRegistries;
import com.dtteam.dynamictrees.systems.cell.LeafClusters;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostRotContext;
import com.dtteam.dynamictrees.systems.nodemapper.CollectorNode;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.systems.nodemapper.NetVolumeNode.Volume;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.tree.species.Species.LogsAndSticks;
import com.dtteam.dynamictrees.utility.Optionals;
import com.dtteam.dynamictrees.utility.ResourceLocationUtils;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import com.dtteam.dynamictrees.worldgen.JoCode;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapBlock;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import dev.xardas.nekorodynamictrees.plus.PlusSettings;
import dev.xardas.nekorodynamictrees.plus.init.DTPRegistries;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.MushroomShapeConfiguration;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.systems.nodemapper.MushroomInflatorNode;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import oshi.util.tuples.Pair;

public class HugeMushroomSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultMushroomType(HugeMushroomSpecies::new);
   protected CapProperties capProperties = CapProperties.NULL;
   protected MushroomShapeConfiguration mushroomShapeKit;
   protected boolean acceptAnySoil = true;
   protected int maxLightForPlanting = 12;

   public static EntryType<Species> createDefaultMushroomType(Function3<ResourceLocation, Family, CapProperties, Species> constructor) {
      return TypedRegistry.newType(createDefaultMushroomCodec(constructor));
   }

   public static Codec<Species> createDefaultMushroomCodec(Function3<ResourceLocation, Family, CapProperties, Species> constructor) {
      return RecordCodecBuilder.create(
         instance -> instance.group(
                  ResourceLocation.CODEC.fieldOf(TypedRegistry.RESOURCE_LOCATION.toString()).forGetter(RegistryEntry::getRegistryName),
                  Family.REGISTRY.getGetterCodec().fieldOf("family").forGetter(Species::getFamily),
                  CapProperties.REGISTRY
                     .getGetterCodec()
                     .optionalFieldOf("cap_properties", CapProperties.NULL)
                     .forGetter(species -> species instanceof HugeMushroomSpecies ? ((HugeMushroomSpecies)species).getCapProperties() : CapProperties.NULL)
               )
               .apply(instance, constructor)
      );
   }

   public HugeMushroomSpecies(ResourceLocation name, Family family, CapProperties capProperties) {
      this(name, family, MushroomShapeConfiguration.getDefault(), capProperties);
   }

   public HugeMushroomSpecies(ResourceLocation name, Family family, MushroomShapeConfiguration shapeKit, CapProperties capProperties) {
      super(name, family, LeavesProperties.NULL);
      this.setCapProperties(
         capProperties.isValid() ? capProperties : (family instanceof HugeMushroomFamily ? ((HugeMushroomFamily)family).getCommonCap() : CapProperties.NULL)
      );
      this.mushroomShapeKit = shapeKit;
   }

   public Species setPreReloadDefaults() {
      this.setPreferredClimate(ClimateZoneType.ARID);
      return this.setSaplingShape(CommonVoxelShapes.ROUND_MUSHROOM)
         .setDefaultGrowingParameters()
         .setCanSaplingGrowNaturally(false)
         .setGrowthLogicKit(DTPRegistries.STRAIGHT_LOGIC);
   }

   public void setAcceptAnySoil(boolean acceptAnySoil) {
      this.acceptAnySoil = acceptAnySoil;
   }

   public void setMaxLightForPlanting(int maxLightForPlanting) {
      this.maxLightForPlanting = maxLightForPlanting;
   }

   public int getMaxLightForPlanting() {
      return this.maxLightForPlanting;
   }

   protected boolean transitionToTree(Level level, BlockPos pos, Family family) {
      family.getBranch().ifPresent(branch -> branch.setRadius(level, pos, family.getPrimaryThickness(), null));
      level.setBlockAndUpdate(pos.above(), this.getCapProperties().getDynamicCapState(true, 0));
      this.placeRootyDirtBlock(level, pos.below(), 15);
      if (this.doesRequireTileEntity(level, pos)) {
         SpeciesBlockEntity speciesBlockEntity = (SpeciesBlockEntity)((BlockEntityType)DTRegistries.SPECIES_BLOCK_ENTITY.get())
            .create(pos.below(), level.getBlockState(pos.below()));

         assert speciesBlockEntity != null;

         level.setBlockEntity(speciesBlockEntity);
         speciesBlockEntity.setSpecies(this);
      }

      return true;
   }

   public LogsAndSticks getLogsAndSticks(Volume volume, boolean silkTouch, int fortuneLevel) {
      return silkTouch ? super.getLogsAndSticks(volume, true, fortuneLevel) : new LogsAndSticks(new LinkedList(), 0);
   }

   public Species setCapProperties(CapProperties capProperties) {
      this.capProperties = capProperties;
      capProperties.setFamily(this.getFamily());
      return this;
   }

   public CapProperties getCapProperties() {
      return this.capProperties;
   }

   public MushroomShapeConfiguration getMushroomShapeKit() {
      return this.mushroomShapeKit;
   }

   public void setMushroomShapeConfiguration(MushroomShapeConfiguration mushroomShapeKit) {
      this.mushroomShapeKit = mushroomShapeKit;
   }

   public Optional<DynamicCapCenterBlock> getCapCenterBlock() {
      return this.capProperties.getDynamicCapCenterBlock();
   }

   public Optional<DynamicCapBlock> getCapBlock() {
      return this.capProperties.getDynamicCapBlock();
   }

   public Optional<Block> getPrimitiveCap() {
      return Optionals.ofBlock(this.capProperties.getPrimitiveCap().getBlock());
   }

   public List<TagKey<Block>> defaultSaplingTags() {
      return Collections.singletonList(DTBlockTags.FUNGUS_CAPS);
   }

   public List<TagKey<Item>> defaultSeedTags() {
      return Collections.singletonList(DTItemTags.FUNGUS_CAPS);
   }

   public ResourceLocation getSaplingSmartModelLocation() {
      return DynamicTrees.location("block/smartmodel/mushroom_" + (this.getSaplingShape() == CommonVoxelShapes.FLAT_MUSHROOM ? "flat" : "round"));
   }

   public boolean shouldReplaceSaplingWhenPlaced(BlockState originalSapling) {
      return PlusSettings.REPLACE_MUSHROOM_SAPLING_ON_PLACEMENT ? super.shouldReplaceSaplingWhenPlaced(originalSapling) : false;
   }

   public boolean shouldReplaceSaplingWhenGrown(BlockState originalSapling) {
      return PlusSettings.REPLACE_MUSHROOM_SAPLING_ON_GROWTH ? super.shouldReplaceSaplingWhenGrown(originalSapling) : false;
   }

   public boolean isAcceptableSoil(LevelReader level, BlockPos pos, BlockState soilBlockState) {
      return (SoilHelper.isSoilAcceptable(soilBlockState, this.soilTypeFlags) || level.getRawBrightness(pos.above(), 0) <= this.getMaxLightForPlanting())
         && super.isAcceptableSoil(level, pos, soilBlockState);
   }

   public boolean isAcceptableSoil(BlockState soilBlockState) {
      if (!this.acceptAnySoil) {
         return super.isAcceptableSoil(soilBlockState);
      } else {
         Block soilBlock = soilBlockState.getBlock();
         return (soilBlock instanceof SoilBlock || SoilHelper.isSoilRegistered(soilBlock)) && !this.isWater(soilBlockState);
      }
   }

   public boolean isAcceptableSoilForWorldgen(LevelAccessor level, BlockPos pos, BlockState soilBlockState) {
      if (!this.acceptAnySoil) {
         return super.isAcceptableSoilForWorldgen(level, pos, soilBlockState);
      } else {
         Block soilBlock = soilBlockState.getBlock();
         return (soilBlock instanceof SoilBlock || SoilHelper.isSoilRegistered(soilBlock)) && !this.isWater(soilBlockState);
      }
   }

   public void addSaplingTextures(
      BiConsumer<String, ResourceLocation> textureConsumer, ResourceLocation leavesTextureLocation, ResourceLocation barkTextureLocation
   ) {
      ResourceLocation capLocation = ResourceLocationUtils.surround(this.getRegistryName(), "block/", "_cap");
      textureConsumer.accept("stem", barkTextureLocation);
      textureConsumer.accept("cap", capLocation);
   }

   public float getChanceToAge() {
      return this.mushroomShapeKit.getChanceToAge();
   }

   public boolean leavesAreSolid() {
      return true;
   }

   public boolean canEncodeLeavesBlocks(BlockPos pos, BlockState state, Block block, BranchDestructionData data) {
      return this.capProperties.isPartOfCap(state);
   }

   public int encodeLeavesPos(BlockPos pos, BlockState state, Block block, BranchDestructionData data) {
      return (state.getBlock() instanceof DynamicCapCenterBlock ? 0 : (Integer)state.getValue(DynamicCapBlock.DISTANCE) << 24)
         | BranchDestructionData.encodeRelBlockPos(pos);
   }

   public int encodeLeavesBlocks(BlockPos pos, BlockState state, Block block, BranchDestructionData data) {
      if (block instanceof DynamicCapBlock) {
         boolean[] dirValues = DynamicCapBlock.getDirectionValues(state);
         int code = 0;

         for (int i = 0; i < 6; i++) {
            if (dirValues[i]) {
               code |= 1 << i + 1;
            }
         }

         return code;
      } else if (block instanceof DynamicCapCenterBlock) {
         int age = (Integer)state.getValue(DynamicCapCenterBlock.AGE);
         int code = 1;
         return code | age << 1;
      } else {
         return 0;
      }
   }

   @Nullable
   public HashMap<BlockPos, BlockState> getFellingLeavesClusters(BranchDestructionData destructionData) {
      HashMap<BlockPos, BlockState> map = new HashMap<>();

      for (int j = 0; j < destructionData.getNumLeaves(); j++) {
         int posCoded = destructionData.destroyedLeaves[j];
         int blockCoded = destructionData.destroyedLeavesBlockIndex[j];
         boolean isCenter = (blockCoded & 1) == 1;
         BlockState state = this.capProperties.getDynamicCapState(isCenter);
         if (isCenter) {
            int age = blockCoded >> 1;
            state = (BlockState)state.setValue(DynamicCapCenterBlock.AGE, age);
         } else {
            boolean[] sides = new boolean[6];

            for (int i = 0; i < 6; i++) {
               sides[i] = (blockCoded >> i + 1 & 1) == 1;
            }

            state = DynamicCapBlock.setDirectionValues(state, sides);
         }

         BlockPos pos = BranchDestructionData.decodeRelPos(posCoded);
         map.put(pos, state);
      }

      return map;
   }

   public float falloverParticleFlingMultiplier() {
      return 0.0F;
   }

   public MushroomInflatorNode getNodeInflator(List<Pair<BlockPos, Integer>> capAges, int radius, BlockPos rootPos) {
      return new MushroomInflatorNode(this, capAges, radius, rootPos);
   }

   public JoCode getJoCode(String joCodeString) {
      return new JoCode(joCodeString) {
         public void generate(DynamicTreeGenerationContext context) {
            LevelAccessor level = context.level();
            if (context.species() instanceof HugeMushroomSpecies species) {
               int var17 = context.radius();
               boolean worldGen = context.isWorldGen();
               this.setFacing(context.facing());
               BlockPos rootPos = species.preGeneration(level, context.rootPos(), var17, context.facing(), context.isWorldGen(), this);
               if (rootPos != BlockPos.ZERO) {
                  BlockState initialDirtState = level.getBlockState(rootPos);
                  species.placeRootyDirtBlock(level, rootPos, 0);
                  this.generateFork(level, species, 0, rootPos, false);
                  BlockPos treePos = rootPos.above();
                  BlockState treeState = level.getBlockState(treePos);
                  BranchBlock firstBranch = TreeHelper.getBranch(treeState);
                  if (firstBranch == null) {
                     level.setBlock(rootPos, initialDirtState, this.careful ? 3 : 2);
                  } else {
                     List<Pair<BlockPos, Integer>> capAges = new LinkedList<>();
                     MushroomInflatorNode inflator = species.getNodeInflator(capAges, var17, rootPos);
                     FindEndsNode endFinder = new FindEndsNode();
                     MapSignal signal = new MapSignal(new NodeInspector[]{inflator, endFinder});
                     signal.destroyLoopedNodes = this.careful;
                     firstBranch.analyse(treeState, level, treePos, Direction.DOWN, signal);
                     if (!signal.foundRoot && !signal.overflow) {
                        List<BlockPos> endPoints = endFinder.getEnds();
                        this.generateMushroomCap(context, species, capAges);
                        if (!species.handleRot(level, endPoints, rootPos, treePos, 0, context.isWorldGen())) {
                           PostGenerationContext pgContext = new PostGenerationContext(context, endPoints, initialDirtState);
                           species.postGeneration(pgContext);
                           Services.EVENT.postSpeciesPostGenerationEvent(pgContext);
                        }
                     } else {
                        this.tryGenerateAgain(context, worldGen, treePos, treeState, endFinder);
                     }
                  }
               }
            }
         }

         private void generateMushroomCap(DynamicTreeGenerationContext context, HugeMushroomSpecies species, List<Pair<BlockPos, Integer>> capAges) {
            LevelAccessor level = context.level();

            for (Pair<BlockPos, Integer> posAge : capAges) {
               int age = Math.min((Integer)posAge.getB(), species.getMushroomShapeKit().getMaxCapAge());
               BlockPos centerPos = (BlockPos)posAge.getA();
               level.setBlock(centerPos, HugeMushroomSpecies.this.capProperties.getDynamicCapState(true, age), 2);
               species.getMushroomShapeKit().generateMushroomCap(new MushroomCapContext(level, centerPos, species, age));
            }
         }

         protected void cleanupFrankentree(LevelAccessor level, BlockPos treePos, BlockState treeState, List<BlockPos> endPoints, boolean worldGen) {
            Set<BlockPos> blocksToDestroy = new HashSet<>();
            BranchBlock branch = TreeHelper.getBranch(treeState);
            MapSignal signal = new MapSignal(new NodeInspector[]{new CollectorNode(blocksToDestroy)});
            signal.destroyLoopedNodes = false;
            signal.trackVisited = true;

            assert branch != null;

            branch.analyse(treeState, level, treePos, null, signal);
            BranchBlock.destroyMode = DestroyMode.IGNORE;

            for (BlockPos pos : blocksToDestroy) {
               BlockState branchState = level.getBlockState(pos);
               Optional<BranchBlock> branchBlock = TreeHelper.getBranchOpt(branchState);
               if (!branchBlock.isEmpty()) {
                  int radius = branchBlock.get().getRadius(branchState);
                  Family family = branchBlock.get().getFamily();
                  Species species = family.getCommonSpecies();
                  if (family.getPrimaryThickness() == radius) {
                     species.getLeavesProperties().ifValid(leavesProperties -> {
                        SimpleVoxmap leafCluster = leavesProperties.getCellKit().getLeafCluster();
                        if (leafCluster != LeafClusters.NULL_MAP) {
                           for (VoxmapCell cell : leafCluster.getAllNonZeroCells()) {
                              BlockPos delPos = pos.offset(cell.getPos());
                              BlockState leavesState = level.getBlockState(delPos);
                              if (TreeHelper.isLeaves(leavesState)) {
                                 DynamicLeavesBlock leavesBlock = (DynamicLeavesBlock)leavesState.getBlock();
                                 if (leavesProperties.getFamily() == leavesBlock.getLeavesProperties().getFamily()) {
                                    level.setBlock(delPos, Blocks.AIR.defaultBlockState(), 2);
                                 }
                              }
                           }
                        }
                     });
                  }

                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }

            BranchBlock.destroyMode = DestroyMode.HARVEST;
         }
      };
   }

   public boolean rot(LevelAccessor level, BlockPos pos, int neighborCount, int radius, int fertility, RandomSource random, boolean rapid, boolean growLeaves) {
      Integer configValue = Services.CONFIG.getIntConfig("maxBranchRotRadius");
      int maxBranchRotRadius = configValue != null ? configValue : 0;
      if (rapid || maxBranchRotRadius != 0 && radius <= maxBranchRotRadius) {
         BranchBlock branch = TreeHelper.getBranch(level.getBlockState(pos));
         if (branch != null) {
            branch.rot(level, pos);
         }

         this.postRot(new PostRotContext(level, pos, this, radius, neighborCount, fertility, rapid));
         return true;
      } else {
         return false;
      }
   }

   public SoundEvent getFallingTreeStartSound(float treeVolume, boolean hasLeaves) {
      return (SoundEvent)DTRegistries.FALLING_TREE_FUNGUS_START.get();
   }

   public SoundEvent getFallingTreeEndSound(float treeVolume, boolean hasLeaves) {
      return (SoundEvent)DTRegistries.FALLING_TREE_FUNGUS_END.get();
   }

   public SoundEvent getFallingBranchEndSound(float treeVolume, boolean hasLeaves, boolean fellOnWater) {
      return hasLeaves ? (SoundEvent)DTRegistries.FALLING_TREE_FUNGUS_SMALL_END.get() : (SoundEvent)DTRegistries.FALLING_TREE_SMALL_END_BARE.get();
   }

   public float getFallingTreePitch(float treeVolume) {
      return 2.0F / (1.0F + treeVolume * 0.1F);
   }
}
