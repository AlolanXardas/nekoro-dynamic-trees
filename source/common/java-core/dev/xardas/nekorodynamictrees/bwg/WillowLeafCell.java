// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.cell.MatrixCell;

public final class WillowLeafCell extends MatrixCell {
   private static final byte[] VAL_MAP = new byte[]{
      0, 1, 2, 3, 4, 5, 6, 7, 0, 0, 0, 0, 4, 5, 5, 6, 0, 0, 0, 0, 4, 5, 5, 6, 0, 0, 0, 0, 4, 5, 5, 6, 0, 0, 0, 0, 4, 5, 5, 6, 0, 0, 0, 0, 4, 5, 5, 6
   };

   public WillowLeafCell(int value) {
      super(value, VAL_MAP);
   }
}
