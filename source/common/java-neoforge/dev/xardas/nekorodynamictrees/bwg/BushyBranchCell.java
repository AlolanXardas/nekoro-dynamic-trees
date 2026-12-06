// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.cell.Cell;
import net.minecraft.core.Direction;

public final class BushyBranchCell implements Cell {
   private static final int[] MAP = new int[]{6, 5, 6, 6, 6, 6};

   public int getValue() {
      return 5;
   }

   public int getValueFromSide(Direction side) {
      return MAP[side.ordinal()];
   }
}
