// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.api.cell.Cell;
import net.minecraft.core.Direction;

public class SparseBranchCell implements Cell {
   static final int[] map = new int[]{0, 2, 2, 2, 2, 2};

   public int getValue() {
      return 2;
   }

   public int getValueFromSide(Direction side) {
      return map[side.ordinal()];
   }
}
