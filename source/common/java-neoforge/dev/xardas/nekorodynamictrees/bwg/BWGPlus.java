package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;

import net.neoforged.bus.api.IEventBus;

/**
 * The BWG huge mushrooms (huge mushrooms of the plus package). Only set up when BWG is loaded. Based on Dynamic
 * Trees BWG by Max Hyper (MIT).
 */
public final class BWGPlus {
    private BWGPlus() { }

    public static void register(IEventBus bus) {
        bus.addListener(BWGPlus::registerKits);
        bus.addListener(BWGPlus::registerTypes);
    }

    @SuppressWarnings("unchecked")
    private static void registerKits(RegistryEvent<?> event) {
        if (event.isEntryOfType(MushroomShapeKit.class)) {
            BWGMushroomShapeKits.register(((RegistryEvent<MushroomShapeKit>) event).getRegistry());
        } else if (event.isEntryOfType(GenFeature.class)) {
            ((RegistryEvent<GenFeature>) event).getRegistry().register(new MushroomVinesGenFeature(BWG.id("mushroom_vines")));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Species.class)) {
            ((TypeRegistryEvent<Species>) event).registerType(BWG.id("woody_mushroom"), WoodyHugeMushroomSpecies.TYPE);
        } else if (event.isEntryOfType(Family.class)) {
            ((TypeRegistryEvent<Family>) event).registerType(BWG.id("warty_mushroom"), WartyMushroomFamily.TYPE);
        } else if (event.isEntryOfType(CapProperties.class)) {
            TypeRegistryEvent<CapProperties> caps = (TypeRegistryEvent<CapProperties>) event;
            caps.registerType(BWG.id("warty_cap"), WartyCapProperties.TYPE);
            caps.registerType(BWG.id("weeping_milkcap_cap"), WeepingMilkcapCapProperties.TYPE);
            caps.registerType(BWG.id("embur_gel_cap"), EmburGelCapProperties.TYPE);
        }
    }
}
