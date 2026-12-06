// Ported from Dynamic Trees for Terralith by Max Hyper and DJS (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.terralith;

import com.dtteam.dynamictrees.systems.cell.MatrixCell;

public class WideDarkOakLeafCell extends MatrixCell {
   static final byte[] valMap = new byte[]{
      0, 0, 0, 0, 0, 5, 6, 6, 0, 0, 0, 3, 0, 5, 6, 6, 0, 1, 2, 3, 4, 5, 6, 7, 0, 1, 2, 3, 4, 5, 6, 7, 0, 1, 2, 3, 4, 5, 6, 7, 0, 1, 2, 3, 4, 5, 6, 7
   };

   public WideDarkOakLeafCell(int value) {
      super(value, valMap);
   }
}
