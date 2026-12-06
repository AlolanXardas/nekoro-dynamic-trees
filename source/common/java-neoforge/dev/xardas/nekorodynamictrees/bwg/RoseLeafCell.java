// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.systems.cell.MatrixCell;

public class RoseLeafCell extends MatrixCell {
   static final byte[] valMap = new byte[]{
      0, 1, 0, 3, 0, 0, 0, 3, 0, 1, 2, 3, 4, 5, 6, 0, 0, 1, 0, 3, 0, 0, 0, 7, 0, 1, 0, 3, 0, 0, 0, 7, 0, 1, 0, 3, 0, 0, 0, 7, 0, 1, 0, 3, 0, 0, 0, 7
   };

   public RoseLeafCell(int value) {
      super(value, valMap);
   }
}
