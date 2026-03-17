package skymacro.peststracker;

import net.minecraft.util.math.BlockPos;

public class PlotGridCalculator {

    // Ľavý horný roh Plot 1 (severozápad)
    private static final int ORIGIN_X = -239;
    private static final int ORIGIN_Z = -239;
    private static final int PLOT_SIZE = 96;
    private static final int Y = 67;

    // Grid 5x5, stred (index 2,2) je barn
    // Mapuje číslo plotu → {row, col}
    // row 0 = vrch, col 0 = ľavo
    //
    //  col:  0    1     2    3    4
    // row 0: 21   13    9   14   22
    // row 1: 15    5    1    6   16
    // row 2: 10    2  barn   3   11
    // row 3: 17    7    4    8   18
    // row 4: 23   19   12   20   24

    private static final int[][] PLOT_POSITIONS = new int[25][2]; // [plotNumber] = {row, col}

    static {
        int[][] grid = {
                {21, 13,  9, 14, 22},
                {15,  5,  1,  6, 16},
                {10,  2, -1,  3, 11},  // -1 = barn
                {17,  7,  4,  8, 18},
                {23, 19, 12, 20, 24}
        };

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                int plot = grid[row][col];
                if (plot == -1) continue; // barn
                PLOT_POSITIONS[plot] = new int[]{row, col};
            }
        }
    }

    public static BlockPos getPlotCenter(int plotNumber) {
        if (plotNumber < 1 || plotNumber > 24) return null;

        int row = PLOT_POSITIONS[plotNumber][0];
        int col = PLOT_POSITIONS[plotNumber][1];

        int x = ORIGIN_X + col * PLOT_SIZE + PLOT_SIZE / 2;
        int z = ORIGIN_Z + row * PLOT_SIZE + PLOT_SIZE / 2;

        return new BlockPos(x, Y, z);
    }
}