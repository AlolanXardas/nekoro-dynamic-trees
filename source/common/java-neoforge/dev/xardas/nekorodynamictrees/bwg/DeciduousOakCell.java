// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.cell.MatrixCell;

public class DeciduousOakCell extends MatrixCell {
   private static final byte[] MAPPING = new byte[]{
      0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 4, 0, 0, 0, 0, 1, 2, 2, 3, 0, 0, 0, 0, 1, 2, 2, 3, 0, 0, 0, 0, 1, 2, 2, 3, 0, 0, 0, 0, 1, 2, 2, 3, 0, 0, 0
   };

   public DeciduousOakCell(int value) {
      super(value, MAPPING);
   }
}
