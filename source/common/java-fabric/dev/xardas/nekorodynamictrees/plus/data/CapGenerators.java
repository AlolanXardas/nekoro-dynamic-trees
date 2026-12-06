package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.data.DTDataProvider;
import com.dtteam.dynamictrees.data.Generator;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;

/** Blockstate generators of the mushroom caps; java-neoforge has a class of the same name. */
public final class CapGenerators {
    private CapGenerators() { }

    public static Generator<DTDataProvider.BlockState, CapProperties> cap() {
        return NONE;
    }

    public static Generator<DTDataProvider.BlockState, CapProperties> center() {
        return NONE;
    }

    /** The blockstates come from the NeoForge data run; Fabric has none. */
    private static final Generator<DTDataProvider.BlockState, CapProperties> NONE = new Generator<>() {
        @Override
        public void generate(DTDataProvider.BlockState provider, CapProperties input, Dependencies dependencies) { }

        @Override
        public Dependencies gatherDependencies(CapProperties input) {
            return new Dependencies();
        }
    };
}
