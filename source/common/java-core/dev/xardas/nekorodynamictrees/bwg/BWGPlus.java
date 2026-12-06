package dev.xardas.nekorodynamictrees.bwg;

import dev.xardas.nekorodynamictrees.Setup;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;


/**
 * The BWG huge mushrooms (huge mushrooms of the plus package). Only set up when BWG is loaded. Based on Dynamic
 * Trees BWG by Max Hyper (MIT).
 */
public final class BWGPlus {
    private BWGPlus() { }

    public static void register() {
        Setup.entries(MushroomShapeKit.REGISTRY, BWGMushroomShapeKits::register);
        Setup.entries(GenFeature.REGISTRY, r -> r.register(new MushroomVinesGenFeature(BWG.id("mushroom_vines"))));
        Setup.types(Species.REGISTRY, r -> r.registerType(BWG.id("woody_mushroom"), WoodyHugeMushroomSpecies.TYPE));
        Setup.types(Family.REGISTRY, r -> r.registerType(BWG.id("warty_mushroom"), WartyMushroomFamily.TYPE));
        Setup.types(CapProperties.REGISTRY, caps -> {
            caps.registerType(BWG.id("warty_cap"), WartyCapProperties.TYPE);
            caps.registerType(BWG.id("weeping_milkcap_cap"), WeepingMilkcapCapProperties.TYPE);
            caps.registerType(BWG.id("embur_gel_cap"), EmburGelCapProperties.TYPE);
        });
    }
}
