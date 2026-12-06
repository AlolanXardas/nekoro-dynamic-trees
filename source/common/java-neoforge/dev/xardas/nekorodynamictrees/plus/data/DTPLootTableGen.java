package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.event.DataGenerationStreamEvent;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import java.util.Map;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Loot tables of the mushroom caps for the data run (NeoForge only). */
public class DTPLootTableGen {
   @SubscribeEvent
   public static void onLootTableProviderGenerate(DataGenerationStreamEvent event) {
      CapProperties.REGISTRY.dataGenerationStream(event.getModId()).forEach(capProperties -> {
         addCapBlockTable(capProperties, event.getFileHelper(), event.getMap(), event.getRegistries());
         addCapTable(capProperties, event.getFileHelper(), event.getMap(), event.getRegistries());
      });
   }

   private static void addCapBlockTable(
      CapProperties capProperties, ExistingFileHelper existingFileHelper, Map<ResourceKey<LootTable>, Builder> map, Provider registries
   ) {
      if (capProperties.shouldGenerateBlockDrops()) {
         ResourceLocation capBlockTablePath = capProperties.getBlockLootTableName();
         if (!existingFileHelper.exists(capBlockTablePath, PackType.SERVER_DATA)) {
            map.put(ResourceKey.create(Registries.LOOT_TABLE, capBlockTablePath), capProperties.createBlockDrops(registries));
         }
      }
   }

   private static void addCapTable(
      CapProperties capProperties, ExistingFileHelper existingFileHelper, Map<ResourceKey<LootTable>, Builder> map, Provider registries
   ) {
      if (capProperties.shouldGenerateDrops()) {
         ResourceLocation capTablePath = capProperties.getLootTableName();
         if (!existingFileHelper.exists(capTablePath, PackType.SERVER_DATA)) {
            map.put(ResourceKey.create(Registries.LOOT_TABLE, capTablePath), capProperties.createDrops(registries));
         }
      }
   }

}
