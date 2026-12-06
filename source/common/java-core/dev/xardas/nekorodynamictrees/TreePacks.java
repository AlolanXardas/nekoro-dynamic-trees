package dev.xardas.nekorodynamictrees;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.dtteam.dynamictrees.treepack.Resources;
import com.dtteam.dynamictrees.treepack.TreePackResources;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.repository.PackSource;

/**
 * The trees of each mod are a tree pack of their own (a trees_<name> folder in this jar), added only while its part
 * runs (Parts). A plain "trees" folder would always load: Dynamic Trees cannot skip a file that replaces one of
 * its own (the azalea), and its species files take only one mod in "only_if_loaded".
 */
public final class TreePacks {
    /** A pack loads while its part runs (no part: always) and none of the mods in without is loaded. */
    private record Pack(String folder, String part, List<String> without) {
        Pack(String folder, String part) {
            this(folder, part, List.of());
        }
    }

    /** Later packs override earlier ones. */
    private static final List<Pack> PACKS = List.of(
            // cacti and huge mushrooms; other packs use their families. The original Dynamic Trees Plus brings its
            // own world gen for them.
            new Pack("trees_vanilla", null),
            new Pack("trees_vanilla_worldgen", null, List.of("dynamictreesplus")),
            new Pack("trees_ecologics", "ecologics"),
            new Pack("trees_terralith", "terralith"),
            new Pack("trees_bwg", "bwg"),
            new Pack("trees_bop", "bop"),
            new Pack("trees_croptopia", "croptopia"),
            new Pack("trees_vinery", "vinery"),
            new Pack("trees_cobblemon", "cobblemon"));

    private TreePacks() { }

    /**
     * Runs after Dynamic Trees has added its own packs (these override some of its files) and before it reads them.
     * NeoForge: NewRegistryEvent at the lowest priority; Fabric: a mixin in Resources.setupTreesResourceManager.
     */
    public static void add() {
        for (Pack pack : PACKS) {
            if ((pack.part() != null && !Parts.active(pack.part()))
                    || pack.without().stream().anyMatch(LoaderPlatform::isLoaded)) {
                continue;
            }
            Path path = LoaderPlatform.resource(pack.folder());
            if (path == null || !Files.exists(path)) {
                continue;
            }
            String id = NekoroDynamicTrees.MOD_ID + "_" + pack.folder();
            Resources.MANAGER.addPack(new TreePackResources(
                    new PackLocationInfo(id, Component.literal("Nekoro Dynamic Trees: " + pack.folder()),
                            PackSource.WORLD, Optional.empty()),
                    path.toAbsolutePath()));
        }
    }
}
