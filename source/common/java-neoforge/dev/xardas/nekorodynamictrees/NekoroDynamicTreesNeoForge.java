package dev.xardas.nekorodynamictrees;

import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import com.dtteam.dynamictrees.data.GatherDataHelper;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.registry.NeoForgeRegistryHandler;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;

import java.util.function.Supplier;

import dev.xardas.nekorodynamictrees.plus.Plus;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.bop.BOP;
import dev.xardas.nekorodynamictrees.bop.BOPPlus;
import dev.xardas.nekorodynamictrees.bwg.BWG;
import dev.xardas.nekorodynamictrees.bwg.BWGPlus;
import dev.xardas.nekorodynamictrees.cobblemon.CobblemonTrees;
import dev.xardas.nekorodynamictrees.croptopia.Croptopia;
import dev.xardas.nekorodynamictrees.vinery.Vinery;
import dev.xardas.nekorodynamictrees.logic.FallingPod;
import dev.xardas.nekorodynamictrees.logic.MapleLogic;
import dev.xardas.nekorodynamictrees.logic.PalmFruitGenFeature;
import dev.xardas.nekorodynamictrees.logic.PricklyPearLogic;
import dev.xardas.nekorodynamictrees.terralith.Terralith;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The trees are data: tree packs trees_<mod> in the resources (see TreePacks), added only while their part runs
 * (see Parts: its mod is loaded, and the original Dynamic Trees addon for it is not).
 * Dynamic Trees reads them and registers their branch, leaves, sapling and seed blocks under this mod's id. Needs only
 * Dynamic Trees itself; the growth logic, pods and features the trees use are in the logic package, cacti and huge
 * mushrooms in the plus package.
 */
@Mod(NekoroDynamicTrees.MOD_ID)
public final class NekoroDynamicTreesNeoForge {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT,
            NekoroDynamicTrees.MOD_ID);
    /** A falling coconut hitting someone. */
    public static final Supplier<SoundEvent> FRUIT_BONK = SOUNDS.register("falling_fruit.bonk",
            () -> SoundEvent.createVariableRangeEvent(NekoroDynamicTrees.id("falling_fruit.bonk")));

    public NekoroDynamicTreesNeoForge(IEventBus bus) {
        SOUNDS.register(bus);
        Parts.register(bus);
        bus.addListener(this::gatherData);
        bus.addListener(NekoroDynamicTreesNeoForge::registerKits);
        bus.addListener(NekoroDynamicTreesNeoForge::registerTypes);
        bus.addListener(EventPriority.LOWEST, NewRegistryEvent.class, event -> TreePacks.add());
        // before the addon parts: their blocks (RegistryHandler.addBlock) need this mod's handler
        NeoForgeRegistryHandler.setup(NekoroDynamicTrees.MOD_ID, bus);
        Plus.register(bus);
        if (Parts.active("terralith")) {
            Terralith.register(bus);
        }
        if (Parts.active("bop")) {
            BOP.register(bus);
            BOPPlus.register(bus);
        }
        if (Parts.active("bwg")) {
            BWG.register(bus);
            BWGPlus.register(bus);
        }
        if (Parts.active("croptopia")) {
            Croptopia.register(bus);
        }
        if (Parts.active("vinery")) {
            Vinery.register(bus);
        }
        if (Parts.active("cobblemon")) {
            CobblemonTrees.register(bus);
        }
        PricklyPearCactusSpecies.register(bus);
    }

    /** Growth logic and features the tree files name as nekorodynamictrees:<name>. */
    @SuppressWarnings("unchecked")
    private static void registerKits(RegistryEvent<?> event) {
        if (event.isEntryOfType(GrowthLogicKit.class)) {
            ((RegistryEvent<GrowthLogicKit>) event).getRegistry().registerAll(
                    new MapleLogic(NekoroDynamicTrees.id("maple")),
                    new PricklyPearLogic(NekoroDynamicTrees.id("prickly_pear")));
        } else if (event.isEntryOfType(GenFeature.class)) {
            ((RegistryEvent<GenFeature>) event).getRegistry().register(
                    new PalmFruitGenFeature(NekoroDynamicTrees.id("palm_fruit")));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Pod.class)) {
            ((TypeRegistryEvent<Pod>) event).registerType(NekoroDynamicTrees.id("falling"), FallingPod.TYPE);
        }
    }

    private void gatherData(GatherDataEvent event) {
        GatherDataHelper.gatherAllData(NekoroDynamicTrees.MOD_ID, event, new ExtraLang(), SoilProperties.REGISTRY,
                Family.REGISTRY, Species.REGISTRY, LeavesProperties.REGISTRY, Fruit.REGISTRY, Pod.REGISTRY,
                CapProperties.REGISTRY);
    }
}
