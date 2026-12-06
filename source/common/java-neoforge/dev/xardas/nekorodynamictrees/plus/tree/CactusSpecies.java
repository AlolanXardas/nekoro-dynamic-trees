package dev.xardas.nekorodynamictrees.plus.tree;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.network.NodeInspector;
import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.api.season.ClimateZoneType;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.item.Seed;
import com.dtteam.dynamictrees.platform.Services;
import com.dtteam.dynamictrees.systems.GrowSignal;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.ResourceLocationUtils;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import com.dtteam.dynamictrees.worldgen.JoCode;

import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock;
import dev.xardas.nekorodynamictrees.plus.PlusSettings;
import dev.xardas.nekorodynamictrees.plus.init.DTPRegistries;
import dev.xardas.nekorodynamictrees.plus.items.FoodSeed;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public class CactusSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(CactusSpecies::new);
   private CactusThicknessLogic thicknessLogic;
   private boolean isSeedEdible = false;

   public CactusSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public Species setPreReloadDefaults() {
      this.setPreferredClimate(ClimateZoneType.ARID);
      return this.setSaplingShape(DTPRegistries.MEDIUM_CACTUS_SAPLING_SHAPE)
         .setSaplingSound(SoundType.WOOL)
         .setDefaultGrowingParameters()
         .setGrowthLogicKit(DTPRegistries.STRAIGHT_LOGIC);
   }

   public Species setPostReloadDefaults() {
      if (this.thicknessLogic == null) {
         this.thicknessLogic = (CactusThicknessLogic)CactusThicknessLogic.REGISTRY.get(this.getRegistryName());
      }

      return super.setPostReloadDefaults();
   }

   public void setThicknessLogic(CactusThicknessLogic thicknessLogic) {
      this.thicknessLogic = thicknessLogic;
   }

   public CactusBranchBlock.CactusThickness thicknessAfterGrowthSignal(
      Level level, BlockPos pos, GrowSignal signal, CactusBranchBlock.CactusThickness currentThickness
   ) {
      return this.thicknessLogic.thicknessAfterGrowthSignal(level, pos, signal, currentThickness);
   }

   public CactusBranchBlock.CactusThickness thicknessForBranchPlaced(LevelAccessor level, BlockPos pos, boolean isLast) {
      return this.thicknessLogic.thicknessForBranchPlaced(level, pos, isLast);
   }

   protected void setStandardSoils() {
      this.addAcceptableSoils(new String[]{"sand_like"});
   }

   public JoCode getJoCode(String joCodeString) {
      return new CactusSpecies.JoCodeCactus(joCodeString);
   }

   public boolean handleRot(LevelAccessor level, List<BlockPos> ends, BlockPos rootPos, BlockPos treePos, int fertility, boolean worldGen) {
      return false;
   }

   protected boolean transitionToTree(Level level, BlockPos pos, Family family) {
      this.placeRootyDirtBlock(level, pos.below(), 15);
      family.getBranch()
         .ifPresent(
            branch -> level.setBlockAndUpdate(
                  pos, (BlockState)branch.defaultBlockState().setValue(CactusBranchBlock.TRUNK_TYPE, this.thicknessForBranchPlaced(level, pos, false))
               )
         );
      return true;
   }

   public boolean canBoneMealTree() {
      return PlusSettings.CAN_BONE_MEAL_CACTUS;
   }

   public ResourceLocation getSaplingSmartModelLocation() {
      return Plus.location("block/smart_model/" + this.thicknessLogic.getRegistryName().getPath() + "_cactus");
   }

   public void addSaplingTextures(
      BiConsumer<String, ResourceLocation> textureConsumer, ResourceLocation leavesTextureLocation, ResourceLocation barkTextureLocation
   ) {
      ResourceLocation sideLoc = this.getFamily().getTexturePath("branch").orElse(ResourceLocationUtils.suffix(barkTextureLocation, "_side"));
      ResourceLocation topLoc = this.getFamily().getTexturePath("branch_top").orElse(ResourceLocationUtils.suffix(barkTextureLocation, "_top"));
      ResourceLocation botLoc = this.getFamily().getTexturePath("branch_bottom").orElse(ResourceLocationUtils.suffix(barkTextureLocation, "_bottom"));
      textureConsumer.accept("side", sideLoc);
      textureConsumer.accept("top", topLoc);
      textureConsumer.accept("bottom", botLoc);
   }

   public boolean shouldGenerateVoluntaryDrops() {
      return false;
   }

   public Species generateSeed() {
      return (Species)(this.shouldGenerateSeed() && this.seed == null ? this.setSeed(RegistryHandler.addItem(this.getSeedName(), this::createSeedItem)) : this);
   }

   public Seed createSeedItem() {
      return (Seed)(this.isSeedEdible ? new FoodSeed(this) : new Seed(this));
   }

   public void setSeedEdible(boolean edible) {
      this.isSeedEdible = edible;
   }

   private static class JoCodeCactus extends JoCode {
      public JoCodeCactus(String code) {
         super(code);
      }

      public void generate(DynamicTreeGenerationContext context) {
         LevelAccessor level = context.level();
         MutableBlockPos rootPos = context.rootPos();
         BlockState initialDirtState = level.getBlockState(rootPos);
         context.species().placeRootyDirtBlock(level, rootPos, 0);
         int radius = Mth.clamp(context.radius(), 2, 8);
         BlockPos treePos = rootPos.above();
         this.setFacing(context.facing());
         this.generateFork(level, context.species(), 0, rootPos, false);
         BranchBlock branch = TreeHelper.getBranch(level.getBlockState(treePos));
         if (branch != null) {
            FindEndsNode endFinder = new FindEndsNode();
            MapSignal signal = new MapSignal(new NodeInspector[]{endFinder});
            branch.analyse(level.getBlockState(treePos), level, treePos, Direction.DOWN, signal);
            List<BlockPos> endPoints = endFinder.getEnds();
            PostGenerationContext pgContext = new PostGenerationContext(context, endPoints, initialDirtState);
            context.species().postGeneration(pgContext);
            Services.EVENT.postSpeciesPostGenerationEvent(pgContext);
         } else {
            level.setBlock(rootPos, initialDirtState, this.careful ? 3 : 2);
         }
      }

      public boolean setBlockForGeneration(LevelAccessor level, Species species, BlockPos pos, Direction dir, boolean careful, boolean isLast) {
         Optional<BranchBlock> branch = species.getFamily().getBranch();
         if (species instanceof CactusSpecies && !branch.isEmpty()) {
            BlockState defaultBranchState = branch.get().defaultBlockState();
            BlockState replaceState = level.getBlockState(pos);
            boolean replace = replaceState.isAir()
               || replaceState.is(BlockTags.LEAVES)
               || replaceState.is(Blocks.GRASS_BLOCK)
               || replaceState.is(BlockTags.DIRT)
               || replaceState.is(BlockTags.LOGS)
               || replaceState.is(BlockTags.SAPLINGS)
               || replaceState.is(Blocks.VINE);
            if (replace && (!careful || this.isClearOfNearbyBranches(level, pos, dir.getOpposite()))) {
               CactusBranchBlock.CactusThickness trunk = ((CactusSpecies)species).thicknessForBranchPlaced(level, pos, isLast);
               return !level.setBlock(
                  pos,
                  (BlockState)((BlockState)defaultBranchState.setValue(CactusBranchBlock.TRUNK_TYPE, trunk))
                     .setValue(CactusBranchBlock.ORIGIN, dir.getOpposite()),
                  careful ? 3 : 2
               );
            } else {
               return true;
            }
         } else {
            return false;
         }
      }
   }
}
