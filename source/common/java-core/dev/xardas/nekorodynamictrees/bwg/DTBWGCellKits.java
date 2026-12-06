// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.cell.Cell;
import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.api.cell.CellNull;
import com.dtteam.dynamictrees.api.cell.CellSolver;
import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.api.voxmap.SimpleVoxmap;
import com.dtteam.dynamictrees.systems.cell.AcaciaLeafCell;
import com.dtteam.dynamictrees.systems.cell.ConiferTopBranchCell;
import com.dtteam.dynamictrees.systems.cell.LeafClusters;
import com.dtteam.dynamictrees.systems.cell.NormalCell;
import com.dtteam.dynamictrees.systems.cell.PalmFrondCell;
import com.dtteam.dynamictrees.systems.cell.CellKits.BasicSolver;
import net.minecraft.core.Direction;

public class DTBWGCellKits {
   public static final CellKit PALM = new CellKit(BWG.id("palm")) {
      private final Cell palmBranch = new Cell() {
         public int getValue() {
            return 5;
         }

         public int getValueFromSide(Direction side) {
            return side == Direction.UP ? this.getValue() : 0;
         }
      };
      private final Cell[] palmFrondCells = new Cell[]{
         CellNull.NULL_CELL,
         new PalmFrondCell(1),
         new PalmFrondCell(2),
         new PalmFrondCell(3),
         new PalmFrondCell(4),
         new PalmFrondCell(5),
         new PalmFrondCell(6),
         new PalmFrondCell(7)
      };
      private final BasicSolver palmSolver = new BasicSolver(new short[]{1300, 1043, 786, 545});

      public Cell getCellForLeaves(int hydro) {
         return this.palmFrondCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 3 ? this.palmBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return LeafClusters.PALM;
      }

      public CellSolver getCellSolver() {
         return this.palmSolver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit SPARSE = new CellKit(BWG.id("sparse")) {
      private final Cell sparseBranch = new SparseBranchCell();
      private final Cell sparseLeaves = new NormalCell(1);
      private final CellSolver solver = new BasicSolver(new short[]{529});

      public Cell getCellForLeaves(int hydro) {
         return (Cell)(hydro > 0 ? this.sparseLeaves : CellNull.NULL_CELL);
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 1 ? this.sparseBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.SPARSE;
      }

      public CellSolver getCellSolver() {
         return this.solver;
      }

      public int getDefaultHydration() {
         return 1;
      }
   };
   public static final CellKit POPLAR = new CellKit(BWG.id("poplar")) {
      private final Cell poplarBranch = new PoplarBranchCell();
      private final Cell poplarTopBranch = new PoplarTopBranchCell();
      private final Cell poplarUpperTrunk = new NormalCell(4);
      private final Cell[] poplarLeaves = new Cell[]{
         CellNull.NULL_CELL, new PoplarLeafCell(1), new PoplarLeafCell(2), new PoplarLeafCell(3), new PoplarLeafCell(4)
      };
      private final CellSolver solver = new BasicSolver(new short[]{1042, 785, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.poplarLeaves[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         if (meta == 1) {
            return this.poplarTopBranch;
         } else if (radius == 1) {
            return this.poplarBranch;
         } else {
            return (Cell)(radius < 4 ? this.poplarUpperTrunk : CellNull.NULL_CELL);
         }
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.POPLAR;
      }

      public CellSolver getCellSolver() {
         return this.solver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit SMALL_DECIDUOUS = new CellKit(BWG.id("small_deciduous")) {
      private final Cell sparseBranch = new NormalCell(4);
      private final Cell sparseLeaves = new NormalCell(1);
      private final CellSolver solver = new BasicSolver(new short[]{529});

      public Cell getCellForLeaves(int hydro) {
         return (Cell)(hydro > 0 ? this.sparseLeaves : CellNull.NULL_CELL);
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 1 ? this.sparseBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.SPARSE;
      }

      public CellSolver getCellSolver() {
         return this.solver;
      }

      public int getDefaultHydration() {
         return 1;
      }
   };
   public static final CellKit WILLOW = new CellKit(BWG.id("willow")) {
      private final Cell branch = new WillowBranchCell();
      private final Cell[] willowLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new WillowLeafCell(1),
         new WillowLeafCell(2),
         new WillowLeafCell(3),
         new WillowLeafCell(4),
         new WillowLeafCell(5),
         new WillowLeafCell(6),
         new WillowLeafCell(7)
      };
      private final BasicSolver solver = new BasicSolver(new short[]{2071, 1830, 1573, 1812, 1556, 1300, 1043, 786, 529});

      public Cell getCellForLeaves(int distance) {
         return this.willowLeafCells[distance];
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 1 ? this.branch : CellNull.NULL_CELL);
      }

      public CellSolver getCellSolver() {
         return this.solver;
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.WILLOW;
      }

      public int getDefaultHydration() {
         return 7;
      }
   };
   public static final CellKit ROUND_CONIFER = new CellKit(BWG.id("round_conifer")) {
      private final Cell coniferBranch = new NormalCell(3);
      private final Cell coniferTopBranch = new ConiferTopBranchCell();
      private final Cell[] coniferLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new ConiferLeafCell2(1),
         new ConiferLeafCell2(2),
         new ConiferLeafCell2(3),
         new ConiferLeafCell2(4),
         new ConiferLeafCell2(5),
         new ConiferLeafCell2(6),
         new ConiferLeafCell2(7)
      };
      private final BasicSolver coniferSolver = new BasicSolver(new short[]{1300, 1043, 786, 545});

      public Cell getCellForLeaves(int hydro) {
         return this.coniferLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         if (meta == 1) {
            return this.coniferTopBranch;
         } else {
            return (Cell)(radius == 1 ? this.coniferBranch : CellNull.NULL_CELL);
         }
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.ROUND_CONIFER;
      }

      public CellSolver getCellSolver() {
         return this.coniferSolver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit BUSHY = new CellKit(BWG.id("bushy")) {
      private final Cell branchCell = new BushyBranchCell();
      private final Cell coniferTopBranch = new ConiferTopBranchCell();
      private final Cell[] coniferLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new BushyLeafCell(1),
         new BushyLeafCell(2),
         new BushyLeafCell(3),
         new BushyLeafCell(4),
         new BushyLeafCell(5),
         new BushyLeafCell(6),
         new BushyLeafCell(7)
      };
      private final BasicSolver solver = new BasicSolver(new short[]{1556, 1299, 1059, 802, 1041, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.coniferLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         if (meta == 1) {
            return this.coniferTopBranch;
         } else {
            return (Cell)(radius == 1 ? this.branchCell : CellNull.NULL_CELL);
         }
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.BUSHY;
      }

      public CellSolver getCellSolver() {
         return this.solver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit SYTHIAN_FUNGUS = new CellKit(BWG.id("sythian_fungus")) {
      private final Cell sythianBranch = new SythianWartCell(3);
      private final Cell sythianTopBranch = new SythianWartCell(4);
      private final Cell[] sythianLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new SythianWartCell(1),
         new SythianWartCell(2),
         new SythianWartCell(3),
         new SythianWartCell(4),
         new SythianWartCell(5),
         new SythianWartCell(6),
         new SythianWartCell(7)
      };
      private final BasicSolver sythianSolver = new BasicSolver(new short[]{1041, 786, 545});

      public Cell getCellForLeaves(int hydro) {
         return this.sythianLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         if (meta == 1) {
            return this.sythianTopBranch;
         } else {
            return (Cell)(radius == 3 ? this.sythianBranch : CellNull.NULL_CELL);
         }
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.SYTHIAN_FUNGUS;
      }

      public CellSolver getCellSolver() {
         return this.sythianSolver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit LAMENT = new CellKit(BWG.id("lament")) {
      private final Cell lamentBranch = new Cell() {
         final int[] map = new int[]{0, 2, 4, 4, 4, 4};

         public int getValue() {
            return 5;
         }

         public int getValueFromSide(Direction side) {
            return this.map[side.ordinal()];
         }
      };
      private final Cell[] lamentLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new LamentLeafCell(1),
         new LamentLeafCell(2),
         new LamentLeafCell(3),
         new LamentLeafCell(4),
         new LamentLeafCell(5),
         new LamentLeafCell(6),
         new LamentLeafCell(7)
      };
      private final BasicSolver lamentSolver = new BasicSolver(new short[]{1043, 802, 785, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.lamentLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 1 ? this.lamentBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.LAMENT;
      }

      public CellSolver getCellSolver() {
         return this.lamentSolver;
      }

      public int getDefaultHydration() {
         return 3;
      }
   };
   public static final CellKit SKYRIS = new CellKit(BWG.id("skyris")) {
      private final Cell skyrisBranch = new Cell() {
         final int[] map = new int[]{0, 3, 5, 5, 5, 5};

         public int getValue() {
            return 5;
         }

         public int getValueFromSide(Direction side) {
            return this.map[side.ordinal()];
         }
      };
      private final Cell coniferTopBranch = new ConiferTopBranchCell();
      private final Cell[] skyrisLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new AcaciaLeafCell(1),
         new AcaciaLeafCell(2),
         new AcaciaLeafCell(3),
         new AcaciaLeafCell(4),
         new AcaciaLeafCell(5),
         new AcaciaLeafCell(6),
         new AcaciaLeafCell(7)
      };
      private final BasicSolver skyrisSolver = new BasicSolver(new short[]{1300, 1059, 1042, 786, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.skyrisLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         if (meta == 1) {
            return this.coniferTopBranch;
         } else {
            return (Cell)(radius == 1 ? this.skyrisBranch : CellNull.NULL_CELL);
         }
      }

      public SimpleVoxmap getLeafCluster() {
         return LeafClusters.ACACIA;
      }

      public CellSolver getCellSolver() {
         return this.skyrisSolver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit ALLIUM = new CellKit(BWG.id("allium")) {
      private final Cell alliumBranch = new NormalCell(4);
      private final Cell[] alliumLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new AlliumLeafCell(1),
         new AlliumLeafCell(2),
         new AlliumLeafCell(3),
         new AlliumLeafCell(4),
         new AlliumLeafCell(5),
         new AlliumLeafCell(6),
         new AlliumLeafCell(7)
      };
      private final BasicSolver alliumSolver = new BasicSolver(new short[]{1043, 802, 785, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.alliumLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 3 ? this.alliumBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.ALLIUM;
      }

      public CellSolver getCellSolver() {
         return this.alliumSolver;
      }

      public int getDefaultHydration() {
         return 4;
      }
   };
   public static final CellKit ROSE = new CellKit(BWG.id("rose")) {
      private final Cell roseBranch = new Cell() {
         final int[] map = new int[]{0, 3, 8, 8, 8, 8};

         public int getValue() {
            return 8;
         }

         public int getValueFromSide(Direction side) {
            return this.map[side.ordinal()];
         }
      };
      private final Cell[] roseLeafCells = new Cell[]{
         CellNull.NULL_CELL,
         new RoseLeafCell(1),
         new RoseLeafCell(2),
         new RoseLeafCell(3),
         new RoseLeafCell(4),
         new RoseLeafCell(5),
         new RoseLeafCell(6),
         new RoseLeafCell(7)
      };
      private final BasicSolver roseSolver = new BasicSolver(new short[]{2071, 1830, 1813, 1300, 1555, 785, 1042, 529});

      public Cell getCellForLeaves(int hydro) {
         return this.roseLeafCells[hydro];
      }

      public Cell getCellForBranch(int radius, int meta) {
         return (Cell)(radius == 3 ? this.roseBranch : CellNull.NULL_CELL);
      }

      public SimpleVoxmap getLeafCluster() {
         return DTBWGLeafClusters.ROSE;
      }

      public CellSolver getCellSolver() {
         return this.roseSolver;
      }

      public int getDefaultHydration() {
         return 7;
      }
   };

   public static void register(Registry<CellKit> registry) {
      registry.registerAll(new CellKit[]{PALM, SPARSE, POPLAR, SMALL_DECIDUOUS, WILLOW, ROUND_CONIFER, SYTHIAN_FUNGUS, LAMENT, SKYRIS, ALLIUM, ROSE});
   }
}
