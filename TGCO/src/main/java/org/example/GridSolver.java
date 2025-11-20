import java.util.*;
import java.util.stream.Collectors;

public class GridSolver {
    static final int SIZE = 5;
    static final int[][] grid = new int[SIZE][SIZE];
    static final boolean[] used = new boolean[26]; // 1-25
    static final int[][] primeCells = {
            {0, 1}, {0, 3}, {1, 0}, {1, 2}, {2, 1}, {2, 3}, {3, 0}, {3, 2}, {4, 1}, {4, 3}
    };

    public static void main(String[] args) {
        // Fixed center cell
        grid[2][2] = 13;
        used[13] = true;

        // Fixed first row based on valid solution
        int[] firstRow = {1, 7, 14, 19, 25};
        for (int col = 0; col < SIZE; col++) {
            grid[0][col] = firstRow[col];
            used[firstRow[col]] = true;
        }

        // Start solving from second row
        if (solve(1, 0)) {
            printGrid();
        } else {
            System.out.println("No solution found.");
        }
    }

    static boolean solve(int row, int col) {
        if (row == SIZE) {
            return checkPrimeSumEven() && checkMedian();
        }

        int nextRow = (col == SIZE - 1) ? row + 1 : row;
        int nextCol = (col == SIZE - 1) ? 0 : col + 1;

        // Skip fixed center cell
        if (row == 2 && col == 2) return solve(nextRow, nextCol);

        for (int num = 1; num <= 25; num++) {
            if (!used[num] && isValid(row, col, num)) {
                grid[row][col] = num;
                used[num] = true;
                if (solve(nextRow, nextCol)) return true;
                grid[row][col] = 0;
                used[num] = false;
            }
        }
        return false;
    }

    static boolean isValid(int r, int c, int num) {
        // Check orthogonal neighbors
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            int nr = r + dr[i], nc = c + dc[i];
            if (inBounds(nr, nc) && grid[nr][nc] != 0) {
                if (Math.abs(grid[nr][nc] - num) == 1) return false;
            }
        }

        // Check diagonal neighbors
        int[] drd = {-1, -1, 1, 1};
        int[] dcd = {-1, 1, -1, 1};
        for (int i = 0; i < 4; i++) {
            int nr = r + drd[i], nc = c + dcd[i];
            if (inBounds(nr, nc) && grid[nr][nc] != 0) {
                if (Math.abs(grid[nr][nc] - num) == 2) return false;
            }
        }
        return true;
    }

    static boolean inBounds(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    static boolean checkMedian() {
        int[] topRow = Arrays.copyOf(grid[0], SIZE);
        Arrays.sort(topRow);
        return topRow[2] == 14;
    }

    static boolean checkPrimeSumEven() {
        int sum = 0;
        for (int[] cell : primeCells) {
            sum += grid[cell[0]][cell[1]];
        }
        return sum % 2 == 0;
    }

    static void printGrid() {
        for (int[] row : grid) {
            for (int val : row) {
                System.out.printf("%3d ", val);
            }
            System.out.println();
        }

        System.out.println("\nComma-separated:");
        System.out.println(Arrays.stream(grid)
                .flatMapToInt(Arrays::stream)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(",")));
    }
}