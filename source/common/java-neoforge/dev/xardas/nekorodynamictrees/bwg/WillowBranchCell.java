// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.cell.Cell;
import net.minecraft.core.Direction;

public final class WillowBranchCell implements Cell {
   private static final int[] MAP = new int[]{7, 6, 7, 7, 7, 7};

   public int getValue() {
      return 4;
   }

   public int getValueFromSide(Direction side) {
      return MAP[side.ordinal()];
   }
}
