package dev.xardas.nekorodynamictrees.plus.init;

import dev.xardas.nekorodynamictrees.Setup;
import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;

import dev.xardas.nekorodynamictrees.plus.block.CactusFruit;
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
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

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

   /** Registered through Setup, handed to Dynamic Trees by the loader code. */
   public static void register() {
      Setup.entries(GrowthLogicKit.REGISTRY, r -> r.registerAll(STRAIGHT_LOGIC, SAGUARO_CACTUS_LOGIC, MEGA_CACTUS_LOGIC));
      Setup.entries(CactusThicknessLogic.REGISTRY, r -> r.registerAll(
            CactusThicknessLogicKits.PILLAR, CactusThicknessLogicKits.PIPE, CactusThicknessLogicKits.SAGUARO, CactusThicknessLogicKits.MEGA));
      Setup.entries(GenFeature.REGISTRY, DynamicTreesPlusGenFeatures::registerGenFeatures);
      Setup.types(Fruit.REGISTRY, r -> r.registerType(Plus.location("cactus_fruit"), CactusFruit.TYPE));
      Setup.types(Family.REGISTRY, r -> {
         r.registerType(Plus.CACTUS, CactusFamily.TYPE);
         r.registerType(Plus.MUSHROOM, HugeMushroomFamily.TYPE);
      });
      Setup.types(Species.REGISTRY, r -> {
         r.registerType(Plus.CACTUS, CactusSpecies.TYPE);
         r.registerType(Plus.MUSHROOM, HugeMushroomSpecies.TYPE);
      });
      Setup.entries(FeatureCanceller.REGISTRY, r -> {
         r.register(new CactusFeatureCanceller(Plus.location("cactus"), CactusBlock.class));
         r.register(new MushroomFeatureCanceller(Plus.location("mushroom"), HugeMushroomFeatureConfiguration.class));
      });
      Setup.entries(MushroomShapeKit.REGISTRY, MushroomShapeKits::register);
      Setup.resourceLoaders(manager -> {
         manager.addLoader(CapPropertiesResourceLoader.CAP_PROPERTIES_LOADER);
         manager.addLoader(CapPropertiesResourceLoader.MUSHROOM_SHAPE_KIT_TEMPLATE_LOADER);
      });
   }
}
