// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.systems.cell.MatrixCell;

public class MahoganyLeafCell extends MatrixCell {
   static final byte[] valMap = new byte[]{
      0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 0, 0, 0, 0, 1, 2, 3, 4, 0, 0, 0, 0, 1, 2, 3, 4, 0, 0, 0, 0, 1, 2, 3, 4, 0, 0, 0, 0, 1, 2, 3, 4, 0, 0, 0
   };

   public MahoganyLeafCell(int value) {
      super(value, valMap);
   }
}
