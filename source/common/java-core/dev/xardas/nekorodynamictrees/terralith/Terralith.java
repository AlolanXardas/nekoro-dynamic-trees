package dev.xardas.nekorodynamictrees.terralith;


import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.species.Species;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import net.minecraft.server.packs.PackType;

/**
 * Terralith's trees (tree pack trees_terralith): the poplar species, growth logic, cell kits and the stripped
 * branches feature, plus a built-in datapack (datapacks/terralith_fixes) that takes out tree features of a few
 * Terralith biomes which Dynamic Trees' feature cancellers cannot reach. Only set up when Terralith is loaded.
 */
public final class Terralith {
    private Terralith() { }

    public static void register() {
        Setup.entries(CellKit.REGISTRY, DTTerralithCellKits::register);
        Setup.entries(GrowthLogicKit.REGISTRY, DTTGrowthLogicKits::register);
        Setup.entries(GenFeature.REGISTRY, DTTerralithGenFeatures::register);
        Setup.types(Species.REGISTRY, r -> r.registerType(NekoroDynamicTrees.id("poplar"), PoplarSpecies.TYPE));
        Setup.pack(PackType.SERVER_DATA, "terralith_fixes", "Terralith");
    }
}
