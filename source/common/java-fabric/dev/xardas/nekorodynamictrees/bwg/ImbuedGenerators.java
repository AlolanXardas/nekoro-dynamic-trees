package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.data.DTDataProvider.BlockState;
import com.dtteam.dynamictrees.data.Generator;
import com.dtteam.dynamictrees.tree.family.Family;

/** The imbued branch blockstates come from the NeoForge data run; java-neoforge has a class of the same name. */
public final class ImbuedGenerators {
   private ImbuedGenerators() { }

   public static Generator<BlockState, Family> branch() {
      return new Generator<>() {
         @Override
         public void generate(BlockState provider, Family input, Dependencies dependencies) { }

         @Override
         public Dependencies gatherDependencies(Family input) {
            return new Dependencies();
         }
      };
   }
}
