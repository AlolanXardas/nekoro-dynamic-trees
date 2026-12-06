package dev.xardas.nekorodynamictrees;

import com.dtteam.dynamictrees.api.DynamicTreesAddonEntrypoint;
import com.dtteam.dynamictrees.api.resource.TreeResourceManager;
import com.dtteam.dynamictrees.api.resource.loading.StagedApplierResourceLoader;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.registry.FabricRegistryHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.xardas.nekorodynamictrees.bwg.SideBranchPlaceEventHandler;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.Nullable;

/**
 * Fabric: "main" registers the sound, the load condition and events; "dynamictrees" hands what the shared code
 * collects in Setup to Dynamic Trees while it starts, and adds the built-in packs.
 */
public final class NekoroDynamicTreesFabric implements ModInitializer, DynamicTreesAddonEntrypoint {
    /**
     * Runs when Dynamic Trees starts (held back until every mod registered its blocks, see DeferredDynamicTrees),
     * which is still before any world or resource loading.
     */
    @Override
    public void onDynamicTreesPreSetup() {
        // before the parts: their blocks (RegistryHandler.addBlock) need this mod's handler
        FabricRegistryHandler.setup(NekoroDynamicTrees.MOD_ID);
        NekoroDynamicTrees.setup();
        Setup.ENTRIES.forEach(NekoroDynamicTreesFabric::apply);
        Setup.TYPES.forEach(NekoroDynamicTreesFabric::apply);
        Setup.JSON_DESERIALIZERS.forEach(Runnable::run);
        var container = FabricLoader.getInstance().getModContainer(NekoroDynamicTrees.MOD_ID).orElseThrow();
        for (Setup.BuiltInPack pack : Setup.PACKS) {
            ResourceManagerHelper.registerBuiltinResourcePack(NekoroDynamicTrees.id(pack.name()), container,
                    Component.literal("Nekoro Dynamic Trees: " + pack.title()), ResourcePackActivationType.ALWAYS_ENABLED);
        }
        if (!Setup.REMOVED_FEATURES.isEmpty()) {
            BiomeModifications.create(NekoroDynamicTrees.id("remove_replaced_trees")).add(ModificationPhase.REMOVALS,
                    BiomeSelectors.all(), context -> Setup.REMOVED_FEATURES.forEach(feature ->
                            context.getGenerationSettings().removeFeature(
                                    ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.parse(feature)))));
        }
    }

    private static <V extends com.dtteam.dynamictrees.api.registry.RegistryEntry<V>> void apply(Setup.Entries<V> entries) {
        entries.action().accept(entries.registry());
    }

    private static <V extends com.dtteam.dynamictrees.api.registry.RegistryEntry<V>> void apply(Setup.Types<V> types) {
        types.action().accept(types.registry());
    }

    /** Called by a mixin after Dynamic Trees has read the tree packs. */
    public static void afterTrees() {
        CactusThicknessLogic.REGISTRY.lock();
        MushroomShapeKit.REGISTRY.lock();
        CapProperties.REGISTRY.lock();
        Setup.AFTER_TREES.forEach(Runnable::run);
        Setup.COMMON.forEach(Runnable::run);
    }

    @Override
    public void onAddResourceLoaders(TreeResourceManager resourceManager) {
        Setup.RESOURCE_LOADERS.forEach(action -> action.accept(resourceManager));
    }

    @Override
    public <O, I> void onRegisterStagedApplier(StagedApplierResourceLoader.ApplierStage stage,
            PropertyAppliers<O, I> appliers, String identifier) {
        Setup.APPLIERS.forEach(a -> a.register(stage, appliers, identifier));
    }

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, NekoroDynamicTrees.FRUIT_BONK.getLocation(),
                NekoroDynamicTrees.FRUIT_BONK);
        ResourceConditions.register(PartCondition.TYPE);
        if (Parts.active("bwg")) {
            UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
                InteractionResult result = SideBranchPlaceEventHandler.onUse(player, level, hand, hit);
                return result.consumesAction() ? result : InteractionResult.PASS;
            });
        }
    }

    /** {"condition": "nekorodynamictrees:part", "part": "bop"} in loot tables and recipes of a part. */
    public record PartCondition(String part) implements ResourceCondition {
        public static final MapCodec<PartCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("part").forGetter(PartCondition::part)).apply(i, PartCondition::new));
        public static final ResourceConditionType<PartCondition> TYPE =
                ResourceConditionType.create(NekoroDynamicTrees.id("part"), CODEC);

        @Override
        public ResourceConditionType<?> getType() {
            return TYPE;
        }

        @Override
        public boolean test(@Nullable HolderLookup.Provider registryLookup) {
            return Parts.active(part);
        }
    }
}
