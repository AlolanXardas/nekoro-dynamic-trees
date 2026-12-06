package dev.xardas.nekorodynamictrees.terralith;


import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.species.Species;

import dev.xardas.nekorodynamictrees.BuiltInPacks;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.IEventBus;

/**
 * Terralith's trees (tree pack trees_terralith): the poplar species, growth logic, cell kits and the stripped
 * branches feature, plus a built-in datapack (datapacks/terralith_fixes) that takes out tree features of a few
 * Terralith biomes which Dynamic Trees' feature cancellers cannot reach. Only set up when Terralith is loaded.
 */
public final class Terralith {
    private Terralith() { }

    public static void register(IEventBus bus) {
        bus.addListener(Terralith::registerKits);
        bus.addListener(Terralith::registerTypes);
        BuiltInPacks.add(bus, PackType.SERVER_DATA, "terralith_fixes", "Terralith");
    }

    @SuppressWarnings("unchecked")
    private static void registerKits(RegistryEvent<?> event) {
        if (event.isEntryOfType(CellKit.class)) {
            DTTerralithCellKits.register(((RegistryEvent<CellKit>) event).getRegistry());
        } else if (event.isEntryOfType(GrowthLogicKit.class)) {
            DTTGrowthLogicKits.register(((RegistryEvent<GrowthLogicKit>) event).getRegistry());
        } else if (event.isEntryOfType(GenFeature.class)) {
            DTTerralithGenFeatures.register(((RegistryEvent<GenFeature>) event).getRegistry());
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Species.class)) {
            ((TypeRegistryEvent<Species>) event).registerType(NekoroDynamicTrees.id("poplar"), PoplarSpecies.TYPE);
        }
    }
}
