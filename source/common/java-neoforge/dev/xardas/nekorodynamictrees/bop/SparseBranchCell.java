// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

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
