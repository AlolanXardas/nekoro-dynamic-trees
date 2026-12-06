package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.event.DataGenerationStreamEvent;
import com.dtteam.dynamictrees.loot.DTLootParameterSets;
import com.dtteam.dynamictrees.loot.function.MultiplyByLogsCount;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds.Ints;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class DTPLootTableHandler {
   protected static net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder hasSilkTouch(Provider registries) {
      RegistryLookup<Enchantment> registrylookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
      return MatchTool.toolMatches(
         net.minecraft.advancements.critereon.ItemPredicate.Builder.item()
            .withSubPredicate(
               ItemSubPredicates.ENCHANTMENTS,
               ItemEnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(registrylookup.getOrThrow(Enchantments.SILK_TOUCH), Ints.atLeast(1))))
            )
      );
   }

   protected static Holder<Enchantment> getFortune(Provider registries) {
      RegistryLookup<Enchantment> registrylookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
      return registrylookup.getOrThrow(Enchantments.SILK_TOUCH);
   }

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

   public static Builder createMushroomBranchDrops(Block primitiveLogBlock, Provider registries) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  LootItem.lootTableItem(primitiveLogBlock)
                     .apply(MultiplyByLogsCount.multiplyByLogsCount())
                     .apply(ApplyExplosionDecay.explosionDecay())
                     .when(hasSilkTouch(registries))
               )
         )
         .setParamSet(DTLootParameterSets.BRANCHES);
   }

   public static Builder createCapBlockDrops(Block primitiveCapBlock, Item primitiveSapling, int countMin, int countMax, Provider registries) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        LootItem.lootTableItem(primitiveCapBlock).when(hasSilkTouch(registries)),
                        LootItem.lootTableItem(primitiveSapling)
                           .apply(SetItemCountFunction.setCount(UniformGenerator.between((float)countMin, (float)countMax), false))
                           .apply(LimitCount.limitCount(IntRange.lowerBound(0)))
                           .apply(ApplyExplosionDecay.explosionDecay())
                     }
                  )
               )
         )
         .setParamSet(LootContextParamSets.BLOCK);
   }

   public static Builder createCapDrops(Block primitiveCapBlock, Item primitiveSapling, LootContextParamSet parameterSet, Provider registries) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        LootItem.lootTableItem(primitiveCapBlock).when(hasSilkTouch(registries)), LootItem.lootTableItem(primitiveSapling)
                     }
                  )
               )
               .apply(ApplyExplosionDecay.explosionDecay())
               .when(BonusLevelTableCondition.bonusLevelFlatChance(getFortune(registries), new float[]{0.2F, 0.2333333F, 0.2666666F, 0.3F}))
         )
         .setParamSet(parameterSet);
   }
}
