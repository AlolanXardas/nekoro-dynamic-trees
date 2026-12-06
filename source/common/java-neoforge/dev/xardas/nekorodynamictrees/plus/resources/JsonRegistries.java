package dev.xardas.nekorodynamictrees.plus.resources;

import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.event.JsonDeserializerRegistryEvent;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent.Common;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent.GatherData;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent.Load;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent.Reload;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.utility.ResourceLocationUtils;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.MushroomShapeConfiguration;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import dev.xardas.nekorodynamictrees.plus.tree.CactusSpecies;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomFamily;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class JsonRegistries {
   private static final Logger LOGGER = LogManager.getLogger();

   private static void logError(ResourceLocation name, String error, String registryName) {
      LOGGER.error("Error whilst loading type \"" + registryName + "\" with name \"" + name + "\": {}", error);
   }

   private static void logWarning(ResourceLocation name, String warning, String registryName) {
      LOGGER.warn("Warning whilst loading type \"" + registryName + "\" with name \"" + name + "\": {}", warning);
   }

   @SubscribeEvent
   public static void registerFamilyCommonAppliers(Common<Family, JsonElement> event) {
      registerMushroomCommonApplier(event.getAppliers());
   }

   public static void registerMushroomCommonApplier(PropertyAppliers<Family, JsonElement> appliers) {
      appliers.register(
         "common_cap",
         HugeMushroomFamily.class,
         ResourceLocation.class,
         (family, registryName) -> {
            ResourceLocation processedRegName = ResourceLocationUtils.parseDTLocation(registryName);
            CapProperties.REGISTRY
               .runOnNextLock(
                  CapProperties.REGISTRY
                     .generateIfValidRunnable(
                        processedRegName,
                        family::setCommonCap,
                        () -> logWarning(
                              family.getRegistryName(),
                              "Could not set common cap for family with name \"" + family + "\" as cap \"" + processedRegName + "\" was not found.",
                              Family.REGISTRY.getName()
                           )
                     )
               );
         }
      );
   }

   @SubscribeEvent
   public static void registerSpeciesLoadAppliers(Load<Species, JsonElement> event) {
      registerCactusLoadApplier(event.getAppliers());
   }

   @SubscribeEvent
   public static void registerSpeciesReloadAppliers(Reload<Species, JsonElement> event) {
      registerMushroomReloadApplier(event.getAppliers());
      registerCactusReloadApplier(event.getAppliers());
   }

   @SubscribeEvent
   public static void registerSpeciesDataAppliers(GatherData<Species, JsonElement> event) {
      registerCactusReloadApplier(event.getAppliers());
   }

   public static void registerCactusLoadApplier(PropertyAppliers<Species, JsonElement> appliers) {
      appliers.register("is_seed_edible", CactusSpecies.class, Boolean.class, CactusSpecies::setSeedEdible);
   }

   public static void registerMushroomReloadApplier(PropertyAppliers<Species, JsonElement> appliers) {
      appliers.register("cap_properties", HugeMushroomSpecies.class, CapProperties.class, HugeMushroomSpecies::setCapProperties)
         .register("mushroom_shape_kit", HugeMushroomSpecies.class, MushroomShapeConfiguration.class, HugeMushroomSpecies::setMushroomShapeConfiguration)
         .register("accept_any_soil", HugeMushroomSpecies.class, Boolean.class, HugeMushroomSpecies::setAcceptAnySoil)
         .register("max_light_for_planting", HugeMushroomSpecies.class, Integer.class, HugeMushroomSpecies::setMaxLightForPlanting);
   }

   public static void registerCactusReloadApplier(PropertyAppliers<Species, JsonElement> appliers) {
      appliers.register("cactus_thickness_logic", CactusSpecies.class, CactusThicknessLogic.class, CactusSpecies::setThicknessLogic);
   }

   @SubscribeEvent
   public static void registerJsonDeserializers(JsonDeserializerRegistryEvent event) {
      DTPJsonDeserializers.register();
   }
}
