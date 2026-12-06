package dev.xardas.nekorodynamictrees;

import dev.xardas.nekorodynamictrees.bop.BOP;
import dev.xardas.nekorodynamictrees.bop.BOPPlus;
import dev.xardas.nekorodynamictrees.bwg.BWG;
import dev.xardas.nekorodynamictrees.bwg.BWGPlus;
import dev.xardas.nekorodynamictrees.cobblemon.CobblemonTrees;
import dev.xardas.nekorodynamictrees.croptopia.Croptopia;
import dev.xardas.nekorodynamictrees.logic.FallingPod;
import dev.xardas.nekorodynamictrees.logic.MapleLogic;
import dev.xardas.nekorodynamictrees.logic.PalmFruitGenFeature;
import dev.xardas.nekorodynamictrees.logic.PricklyPearLogic;
import dev.xardas.nekorodynamictrees.plus.Plus;
import dev.xardas.nekorodynamictrees.terralith.Terralith;
import dev.xardas.nekorodynamictrees.vinery.Vinery;

import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The trees are data: tree packs trees_<mod> in the resources (see TreePacks), added only while their part runs
 * (see Parts: its mod is loaded, and the original Dynamic Trees addon for it is not).
 * Dynamic Trees reads them and registers their branch, leaves, sapling and seed blocks under this mod's id. Needs only
 * Dynamic Trees itself; the growth logic, pods and features the trees use are in the logic package, cacti and huge
 * mushrooms in the plus package. The loader code (NekoroDynamicTreesNeoForge, NekoroDynamicTreesFabric) calls
 * setup() and hands what it collects in Setup to Dynamic Trees.
 */
public final class NekoroDynamicTrees {
    public static final String MOD_ID = "nekorodynamictrees";

    /** A falling coconut or apricorn hitting someone; registered by the loader code. */
    public static final SoundEvent FRUIT_BONK = SoundEvent.createVariableRangeEvent(id("falling_fruit.bonk"));

    private NekoroDynamicTrees() { }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Called once, before Dynamic Trees asks for registrations (its blocks need this mod's registry handler first). */
    public static void setup() {
        // growth logic and features the tree files name as nekorodynamictrees:<name>
        Setup.entries(GrowthLogicKit.REGISTRY, r -> r.registerAll(
                new MapleLogic(id("maple")), new PricklyPearLogic(id("prickly_pear"))));
        Setup.entries(GenFeature.REGISTRY, r -> r.register(new PalmFruitGenFeature(id("palm_fruit"))));
        Setup.types(Pod.REGISTRY, r -> r.registerType(id("falling"), FallingPod.TYPE));
        Plus.register();
        if (Parts.active("terralith")) {
            Terralith.register();
        }
        if (Parts.active("bop")) {
            BOP.register();
            BOPPlus.register();
        }
        if (Parts.active("bwg")) {
            BWG.register();
            BWGPlus.register();
        }
        if (Parts.active("croptopia")) {
            Croptopia.register();
        }
        if (Parts.active("vinery")) {
            Vinery.register();
        }
        if (Parts.active("cobblemon")) {
            CobblemonTrees.register();
        }
        PricklyPearCactusSpecies.register();
    }
}
