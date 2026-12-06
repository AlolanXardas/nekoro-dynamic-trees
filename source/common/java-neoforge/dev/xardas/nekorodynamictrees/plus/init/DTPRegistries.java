package dev.xardas.nekorodynamictrees.plus.init;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.event.AddResourceLoadersEvent.Pre;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;

import dev.xardas.nekorodynamictrees.plus.block.CactusFruit;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.resources.CapPropertiesResourceLoader;
import dev.xardas.nekorodynamictrees.plus.systems.featuregen.DynamicTreesPlusGenFeatures;
import dev.xardas.nekorodynamictrees.plus.systems.growthlogic.MegaCactusLogic;
import dev.xardas.nekorodynamictrees.plus.systems.growthlogic.SaguaroCactusLogic;
import dev.xardas.nekorodynamictrees.plus.systems.growthlogic.StraightLogic;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKits;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogicKits;
import dev.xardas.nekorodynamictrees.plus.tree.CactusFamily;
import dev.xardas.nekorodynamictrees.plus.tree.CactusSpecies;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomFamily;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import dev.xardas.nekorodynamictrees.plus.worldgen.canceller.CactusFeatureCanceller;
import dev.xardas.nekorodynamictrees.plus.worldgen.canceller.MushroomFeatureCanceller;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

public class DTPRegistries {
   public static final StraightLogic STRAIGHT_LOGIC = new StraightLogic(Plus.location("straight"));
   public static final SaguaroCactusLogic SAGUARO_CACTUS_LOGIC = new SaguaroCactusLogic(Plus.location("saguaro_cactus"));
   public static final MegaCactusLogic MEGA_CACTUS_LOGIC = new MegaCactusLogic(Plus.location("mega_cactus"));
   public static VoxelShape TALL_CACTUS_SAPLING_SHAPE = Shapes.create(new AABB(0.375, 0.0, 0.375, 0.625, 0.6875, 0.625));
   public static VoxelShape MEDIUM_CACTUS_SAPLING_SHAPE = Shapes.create(new AABB(0.375, 0.0, 0.375, 0.625, 0.5625, 0.625));
   public static VoxelShape SHORT_CACTUS_SAPLING_SHAPE = Shapes.create(new AABB(0.375, 0.0, 0.375, 0.625, 0.4375, 0.625));

   public static void setup() {
      CommonVoxelShapes.SHAPES.put(Plus.location("tall_cactus").toString(), TALL_CACTUS_SAPLING_SHAPE);
      CommonVoxelShapes.SHAPES.put(Plus.location("medium_cactus").toString(), MEDIUM_CACTUS_SAPLING_SHAPE);
      CommonVoxelShapes.SHAPES.put(Plus.location("short_cactus").toString(), SHORT_CACTUS_SAPLING_SHAPE);
   }

   @SubscribeEvent
   public static void registerGrowthLogic(RegistryEvent<GrowthLogicKit> event) {
      if (event.isEntryOfType(GrowthLogicKit.class)) {
         event.getRegistry().registerAll(new GrowthLogicKit[]{STRAIGHT_LOGIC, SAGUARO_CACTUS_LOGIC, MEGA_CACTUS_LOGIC});
      }
   }

   @SubscribeEvent
   public static void registerCactusThicknessLogic(RegistryEvent<CactusThicknessLogic> event) {
      if (event.isEntryOfType(CactusThicknessLogic.class)) {
         event.getRegistry()
            .registerAll(
               new CactusThicknessLogic[]{
                  CactusThicknessLogicKits.PILLAR, CactusThicknessLogicKits.PIPE, CactusThicknessLogicKits.SAGUARO, CactusThicknessLogicKits.MEGA
               }
            );
      }
   }

   @SubscribeEvent
   public static void registerGenFeature(RegistryEvent<GenFeature> event) {
      if (event.isEntryOfType(GenFeature.class)) {
         DynamicTreesPlusGenFeatures.registerGenFeatures(event);
      }
   }

   @SubscribeEvent
   public static void registerFruitType(TypeRegistryEvent<Fruit> event) {
      if (event.isEntryOfType(Fruit.class)) {
         event.registerType(Plus.location("cactus_fruit"), CactusFruit.TYPE);
      }
   }

   @SubscribeEvent
   public static void registerFamilyType(TypeRegistryEvent<Family> event) {
      if (event.isEntryOfType(Family.class)) {
         event.registerType(Plus.CACTUS, CactusFamily.TYPE);
         event.registerType(Plus.MUSHROOM, HugeMushroomFamily.TYPE);
      }
   }

   @SubscribeEvent
   public static void registerSpeciesType(TypeRegistryEvent<Species> event) {
      if (event.isEntryOfType(Species.class)) {
         event.registerType(Plus.CACTUS, CactusSpecies.TYPE);
         event.registerType(Plus.MUSHROOM, HugeMushroomSpecies.TYPE);
      }
   }

   @SubscribeEvent
   public static void onFeatureCancellerRegistry(RegistryEvent<FeatureCanceller> event) {
      if (event.isEntryOfType(FeatureCanceller.class)) {
         event.getRegistry().registerAll(new FeatureCanceller[]{new CactusFeatureCanceller(Plus.location("cactus"), CactusBlock.class)});
         event.getRegistry()
            .registerAll(new FeatureCanceller[]{new MushroomFeatureCanceller(Plus.location("mushroom"), HugeMushroomFeatureConfiguration.class)});
      }
   }

   @SubscribeEvent
   public static void onMushroomShapeKitRegistry(RegistryEvent<MushroomShapeKit> event) {
      if (event.isEntryOfType(MushroomShapeKit.class)) {
         MushroomShapeKits.register(event.getRegistry());
      }
   }

   @SubscribeEvent
   public static void addResourceLoaders(Pre event) {
      event.getResourceManager().addLoader(CapPropertiesResourceLoader.CAP_PROPERTIES_LOADER);
      event.getResourceManager().addLoader(CapPropertiesResourceLoader.MUSHROOM_SHAPE_KIT_TEMPLATE_LOADER);
   }

   @SubscribeEvent
   public static void newRegistry(NewRegistryEvent event) {
      CactusThicknessLogic.REGISTRY.postRegistryEvent();
      MushroomShapeKit.REGISTRY.postRegistryEvent();
      CapProperties.REGISTRY.postRegistryEvent();
   }

   @SubscribeEvent
   public static void loadResources(RegisterEvent event) {
      if (event.getRegistryKey() == BuiltInRegistries.BLOCK.key()) {
         CactusThicknessLogic.REGISTRY.lock();
         MushroomShapeKit.REGISTRY.lock();
         CapProperties.REGISTRY.lock();
      }
   }
}
