package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.data.DTDataProvider;
import com.dtteam.dynamictrees.data.Generator;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;

/** Blockstate generators of the mushroom caps; java-fabric has a class of the same name. */
public final class CapGenerators {
    private CapGenerators() { }

    public static Generator<DTDataProvider.BlockState, CapProperties> cap() {
        return new CapStateGenerator();
    }

    public static Generator<DTDataProvider.BlockState, CapProperties> center() {
        return new CapCenterStateGenerator();
    }
}
