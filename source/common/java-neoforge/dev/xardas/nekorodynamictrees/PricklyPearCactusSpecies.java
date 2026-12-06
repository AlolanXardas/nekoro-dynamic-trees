package dev.xardas.nekorodynamictrees;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.systems.thicknesslogic.CactusThicknessLogic;
import dev.xardas.nekorodynamictrees.plus.tree.CactusSpecies;

import dev.xardas.nekorodynamictrees.logic.PricklyPearThicknessLogic;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

/**
 * Ecologics' prickly pear as a cactus of the plus package: flat pads that branch sideways. Its own sapling model
 * (models/block/prickly_pear_cactus_sapling). Ported from DynamicTrees-Ecologics 1.20.1 by MaxHyper (MIT).
 */
public class PricklyPearCactusSpecies extends CactusSpecies {
    public static final TypedRegistry.EntryType<Species> TYPE = createDefaultType(PricklyPearCactusSpecies::new);

    public PricklyPearCactusSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
        super(name, family, leavesProperties);
    }

    @Override
    public int getProbabilityForCurrentDir() {
        return 2;
    }

    @Override
    public ResourceLocation getSaplingSmartModelLocation() {
        return NekoroDynamicTrees.id("block/" + getRegistryName().getPath() + "_sapling");
    }

    static void register(IEventBus bus) {
        bus.addListener(PricklyPearCactusSpecies::registerType);
        bus.addListener(PricklyPearCactusSpecies::registerThickness);
    }

    @SuppressWarnings("unchecked")
    private static void registerThickness(RegistryEvent<?> event) {
        if (event.isEntryOfType(CactusThicknessLogic.class)) {
            ((RegistryEvent<CactusThicknessLogic>) event).getRegistry().register(
                    new PricklyPearThicknessLogic(NekoroDynamicTrees.id("prickly_pear")));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerType(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Species.class)) {
            ((TypeRegistryEvent<Species>) event).registerType(NekoroDynamicTrees.id("prickly_pear_cactus"), TYPE);
        }
    }
}
