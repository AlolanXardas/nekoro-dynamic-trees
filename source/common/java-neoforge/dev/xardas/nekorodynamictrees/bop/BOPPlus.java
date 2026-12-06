package dev.xardas.nekorodynamictrees.bop;

import biomesoplenty.worldgen.feature.misc.GiantGlowshroomFeature;
import biomesoplenty.worldgen.feature.misc.HugeGlowshroomFeature;
import biomesoplenty.worldgen.feature.misc.HugeToadstoolFeature;
import biomesoplenty.worldgen.feature.misc.MediumGlowshroomFeature;
import biomesoplenty.worldgen.feature.misc.SmallBrownMushroomFeature;
import biomesoplenty.worldgen.feature.misc.SmallGlowshroomFeature;
import biomesoplenty.worldgen.feature.misc.SmallRedMushroomFeature;
import biomesoplenty.worldgen.feature.misc.SmallToadstoolFeature;
import com.dtteam.dynamictrees.api.worldgen.BiomePropertySelectors.NormalFeatureCancellation;
import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.featurecancellation.MushroomFeatureCanceller;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;

import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;

/**
 * The Biomes O' Plenty glowshrooms and toadstools (huge mushrooms of the plus package), and the
 * canceller bop_mushroom for BOP's own huge mushrooms. Based on Dynamic Trees for Biomes O' Plenty (MIT).
 */
public final class BOPPlus {
    private BOPPlus() { }

    public static void register(IEventBus bus) {
        bus.addListener(BOPPlus::registerCanceller);
        bus.addListener(BOPPlus::registerTypes);
    }

    @SuppressWarnings("unchecked")
    private static void registerCanceller(RegistryEvent<?> event) {
        if (event.isEntryOfType(FeatureCanceller.class)) {
            ((RegistryEvent<FeatureCanceller>) event).getRegistry().register(
                    new MushroomFeatureCanceller<>(BOP.id("mushroom"), HugeMushroomFeatureConfiguration.class) {
                        @Override
                        public boolean shouldCancel(ConfiguredFeature<?, ?> feature, NormalFeatureCancellation cancellations) {
                            if (feature.config() instanceof HugeMushroomFeatureConfiguration) {
                                return true;
                            }
                            Feature<?> f = feature.feature();
                            return f instanceof SmallRedMushroomFeature || f instanceof HugeToadstoolFeature
                                    || f instanceof SmallToadstoolFeature || f instanceof SmallGlowshroomFeature
                                    || f instanceof MediumGlowshroomFeature || f instanceof HugeGlowshroomFeature
                                    || f instanceof GiantGlowshroomFeature || f instanceof SmallBrownMushroomFeature;
                        }
                    });
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(CapProperties.class)) {
            ((TypeRegistryEvent<CapProperties>) event).registerType(BOP.id("glowshroom"), GlowShroomCapProperties.TYPE);
        } else if (event.isEntryOfType(Species.class)) {
            ((TypeRegistryEvent<Species>) event).registerType(BOP.id("glowshroom"), GlowshroomSpecies.TYPE);
        }
    }
}
