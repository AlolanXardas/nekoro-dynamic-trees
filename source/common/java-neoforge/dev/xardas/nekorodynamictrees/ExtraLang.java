package dev.xardas.nekorodynamictrees;

import com.dtteam.dynamictrees.data.DTDataProvider;
import com.dtteam.dynamictrees.data.Generator;
import com.dtteam.dynamictrees.data.provider.DTLangProvider;

/** Lang lines the data run cannot make from the tree files, written into the same en_us.json. */
final class ExtraLang implements Generator<DTDataProvider.Language, String> {
    @Override
    public void generate(DTDataProvider.Language language, String modId, Dependencies dependencies) {
        if (language instanceof DTLangProvider lang) {
            lang.add("death.attack." + NekoroDynamicTrees.MOD_ID + ".falling_fruit.coconut",
                    "%1$s was hit on the head by a falling Coconut");
            lang.add("death.attack." + NekoroDynamicTrees.MOD_ID + ".falling_fruit.croptopia_coconut",
                    "%1$s was hit on the head by a falling Coconut");
            lang.add("death.attack." + NekoroDynamicTrees.MOD_ID + ".falling_fruit.apricorn",
                    "%1$s was hit on the head by a falling Apricorn");
        }
    }

    @Override
    public Dependencies gatherDependencies(String modId) {
        return new Dependencies();
    }
}
