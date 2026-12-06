package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.data.DTDataProvider.BlockState;
import com.dtteam.dynamictrees.data.Generator;
import com.dtteam.dynamictrees.data.generator.BranchStateGenerator;
import com.dtteam.dynamictrees.tree.family.Family;
import org.jetbrains.annotations.NotNull;

/** Blockstate generator of the imbued branches for the data run; java-fabric has a class of the same name. */
public final class ImbuedGenerators {
   private ImbuedGenerators() { }

   public static Generator<BlockState, Family> branch() {
      return new ImbuedBranchStateGenerator();
   }

   public static class ImbuedBranchStateGenerator extends BranchStateGenerator {
      public Dependencies gatherDependencies(@NotNull Family input) {
         return input instanceof ImbuedLogFamily castedInput
            ? new Dependencies().append(BRANCH, castedInput.getImbuedBranch()).append(PRIMITIVE_LOG, castedInput.getPrimitiveImbuedLog())
            : super.gatherDependencies(input);
      }
   }
}
