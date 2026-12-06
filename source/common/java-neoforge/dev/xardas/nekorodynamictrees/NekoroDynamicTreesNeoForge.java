package dev.xardas.nekorodynamictrees;

import java.nio.file.Path;
import java.util.Optional;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.api.registry.RegistryEntry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.resource.loading.StagedApplierResourceLoader.ApplierStage;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import com.dtteam.dynamictrees.data.GatherDataHelper;
import com.dtteam.dynamictrees.data.builder.BranchLoaderBuilder;
import com.dtteam.dynamictrees.event.AddResourceLoadersEvent;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent;
import com.dtteam.dynamictrees.event.JsonDeserializerRegistryEvent;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.registry.NeoForgeRegistryHandler;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.xardas.nekorodynamictrees.bwg.SideBranchPlaceEventHandler;
import dev.xardas.nekorodynamictrees.cobblemon.CobblemonTrees;
import dev.xardas.nekorodynamictrees.plus.Plus;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.data.DTPLootTableGen;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge: hands what the shared code collects in Setup to Dynamic Trees' events. */
@Mod(NekoroDynamicTrees.MOD_ID)
public final class NekoroDynamicTreesNeoForge {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT,
            NekoroDynamicTrees.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, NekoroDynamicTrees.MOD_ID);

    static {
        SOUNDS.register("falling_fruit.bonk", () -> NekoroDynamicTrees.FRUIT_BONK);
        CONDITIONS.register("part", () -> PartCondition.CODEC);
    }

    public NekoroDynamicTreesNeoForge(IEventBus bus) {
        SOUNDS.register(bus);
        CONDITIONS.register(bus);
        // before the parts: their blocks (RegistryHandler.addBlock) need this mod's handler
        NeoForgeRegistryHandler.setup(NekoroDynamicTrees.MOD_ID, bus);
        NekoroDynamicTrees.setup();

        bus.addListener(NekoroDynamicTreesNeoForge::registerEntries);
        bus.addListener(NekoroDynamicTreesNeoForge::registerTypes);
        bus.addListener(NekoroDynamicTreesNeoForge::registerAppliers);
        bus.addListener(AddResourceLoadersEvent.Pre.class, event ->
                Setup.RESOURCE_LOADERS.forEach(action -> action.accept(event.getResourceManager())));
        bus.addListener(JsonDeserializerRegistryEvent.class, event -> Setup.JSON_DESERIALIZERS.forEach(Runnable::run));
        bus.addListener(EventPriority.LOWEST, NewRegistryEvent.class, event -> {
            // Dynamic Trees fills its pack list in this event, which reaches this mod after it (load order), and
            // reads the packs later
            TreePacks.add();
            CactusThicknessLogic.REGISTRY.postRegistryEvent();
            MushroomShapeKit.REGISTRY.postRegistryEvent();
            CapProperties.REGISTRY.postRegistryEvent();
        });
        bus.addListener(RegisterEvent.class, event -> {
            if (event.getRegistryKey() == BuiltInRegistries.BLOCK.key()) {
                CactusThicknessLogic.REGISTRY.lock();
                MushroomShapeKit.REGISTRY.lock();
                CapProperties.REGISTRY.lock();
            } else if (event.getRegistryKey() == BuiltInRegistries.ITEM.key()) {
                Setup.AFTER_TREES.forEach(Runnable::run);
            }
        });
        bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> Setup.COMMON.forEach(Runnable::run)));
        bus.addListener(AddPackFindersEvent.class, NekoroDynamicTreesNeoForge::addPacks);
        bus.addListener(NekoroDynamicTreesNeoForge::gatherData);
        bus.register(DTPLootTableGen.class);
        if (LoaderPlatform.isClient()) {
            Client.register(bus);
        }

        if (Parts.active("bwg")) {
            NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, event -> {
                var result = SideBranchPlaceEventHandler.onUse(event.getEntity(), event.getLevel(), event.getHand(),
                        event.getHitVec());
                if (result.consumesAction()) {
                    event.setCancellationResult(result);
                    event.setCanceled(true);
                }
            });
        }
        if (Parts.active("cobblemon")) {
            NeoForge.EVENT_BUS.addListener(ProjectileImpactEvent.class, event ->
                    CobblemonTrees.projectileHit(event.getProjectile(), event.getRayTraceResult()));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntries(RegistryEvent<?> event) {
        for (Setup.Entries<?> entries : Setup.ENTRIES) {
            if (event.getRegistry() == entries.registry()) {
                ((Setup.Entries) entries).action().accept(event.getRegistry());
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerTypes(TypeRegistryEvent<?> event) {
        for (Setup.Types<?> types : Setup.TYPES) {
            if (event.isEntryOfType(types.registry().getType())) {
                ((Setup.Types) types).action().accept(types.registry());
            }
        }
    }

    private static void registerAppliers(ApplierRegistryEvent<?, ?> event) {
        ApplierStage stage = event instanceof ApplierRegistryEvent.Load<?, ?> ? ApplierStage.LOAD
                : event instanceof ApplierRegistryEvent.Reload<?, ?> ? ApplierStage.RELOAD
                : event instanceof ApplierRegistryEvent.GatherData<?, ?> ? ApplierStage.GATHER_DATA
                : event instanceof ApplierRegistryEvent.Setup<?, ?> ? ApplierStage.SETUP
                : event instanceof ApplierRegistryEvent.Common<?, ?> ? ApplierStage.COMMON : null;
        if (stage != null) {
            Setup.APPLIERS.forEach(a -> a.register(stage, event.getAppliers(), event.getIdentifier()));
        }
    }

    /** Packs inside this jar that are always on while their part runs: datapacks/<name>, resourcepacks/<name>. */
    private static void addPacks(AddPackFindersEvent event) {
        for (Setup.BuiltInPack builtIn : Setup.PACKS) {
            if (event.getPackType() != builtIn.type()) {
                continue;
            }
            String folder = builtIn.type() == PackType.SERVER_DATA ? "datapacks" : "resourcepacks";
            Path path = LoaderPlatform.resource(folder, builtIn.name());
            PackLocationInfo info = new PackLocationInfo(NekoroDynamicTrees.MOD_ID + "/" + builtIn.name(),
                    Component.literal("Nekoro Dynamic Trees: " + builtIn.title()), PackSource.BUILT_IN, Optional.empty());
            Pack pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(path), builtIn.type(),
                    new PackSelectionConfig(true, Pack.Position.TOP, false));
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        }
    }

    private static void gatherData(GatherDataEvent event) {
        BranchLoaderBuilder.branchBuilders.put(Plus.CACTUS,
                (parent, existingFileHelper) -> new BranchLoaderBuilder(Plus.CACTUS, parent, existingFileHelper));
        GatherDataHelper.gatherAllData(NekoroDynamicTrees.MOD_ID, event, new ExtraLang(), SoilProperties.REGISTRY,
                Family.REGISTRY, Species.REGISTRY, LeavesProperties.REGISTRY, Fruit.REGISTRY, Pod.REGISTRY,
                CapProperties.REGISTRY);
    }

    /** {"type": "nekorodynamictrees:part", "part": "bop"} in loot tables and recipes of a part. */
    public record PartCondition(String part) implements ICondition {
        public static final MapCodec<PartCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("part").forGetter(PartCondition::part)).apply(i, PartCondition::new));

        @Override
        public boolean test(IContext context) {
            return Parts.active(part);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    /** Kept apart so a server never loads the client classes. */
    private static final class Client {
        static void register(IEventBus bus) {
            bus.register(dev.xardas.nekorodynamictrees.plus.event.BakedModelEventHandler.class);
            bus.addListener(FMLClientSetupEvent.class, event -> Setup.CUTOUT.forEach(cutout ->
                    ItemBlockRenderTypes.setRenderLayer(cutout.block().get(),
                            cutout.mipped() ? RenderType.cutoutMipped() : RenderType.cutout())));
        }
    }
}
