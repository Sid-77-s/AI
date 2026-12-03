import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 60: Warehouse Robot 6x6 Grid Navigation (Greedy Best-First Search)
 * ============================================================================
 * Problem Statement:
 *   An autonomous robot must transport a package from a storage location (S)
 *   to a dispatch station (G) on a 6x6 warehouse grid while avoiding obstacles:
 *     - '0' represents a free cell.
 *     - '1' represents an obstacle.
 *     - 'S' represents the starting position.
 *     - 'G' represents the goal position.
 *   The robot can move in four directions: up, down, left, and right.
 *   Implement Greedy Best-First Search to find a path from S to G.
 *
 * Step-by-Step Algorithm (Greedy Best-First Search on 2D Grid):
 *   1. Read the 6x6 grid and locate S(sr, sc) and G(gr, gc).
 *   2. Compute Manhattan distance heuristic `h(r, c) = |r - gr| + |c - gc|`.
 *   3. Place `(sr, sc)` in the Open List.
 *   4. In each iteration:
 *        a. Pick cell `(r, c)` in Open List with the minimum `h(r, c)` ONLY.
 *        b. Move `(r, c)` to Closed List.
 *        c. If `(r, c) == (gr, gc)`, reconstruct and print the path on the grid.
 *        d. Add valid, unvisited 4-directional neighbors to the Open List.
 *        e. Print Open and Closed lists after each iteration.
 *
 * Sample Input (6x6 grid):
 *   S 0 0 1 0 0
 *   1 1 0 1 0 1
 *   0 0 0 0 0 0
 *   0 1 1 1 1 0
 *   0 0 0 1 0 0
 *   1 1 0 0 0 G
 * ============================================================================
 */

public class P60_WarehouseGridGreedyBFS {

    static final int N = 6;
    static final int INF = 999999;

    static int[] dRow = { -1, 1, 0, 0 };
    static int[] dCol = { 0, 0, -1, 1 };

    public static void printOpenClosed(boolean[][] inOpen, boolean[][] inClosed, int gr, int gc, int iter) {
        System.out.println("Iteration " + iter + ":");
        System.out.print("  Open List   : ");
        boolean anyOpen = false;
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (inOpen[r][c]) {
                    int h = Math.abs(r - gr) + Math.abs(c - gc);
                    System.out.print("(" + r + "," + c + ",h=" + h + ") ");
                    anyOpen = true;
                }
            }
        }
        if (!anyOpen) System.out.print("Empty");
        System.out.println();

        System.out.print("  Closed List : ");
        boolean anyClosed = false;
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (inClosed[r][c]) {
                    System.out.print("(" + r + "," + c + ") ");
                    anyClosed = true;
                }
            }
        }
        if (!anyClosed) System.out.print("Empty");
        System.out.println();
    }

    public static void solveGridGreedyBFS(char[][] grid, int sr, int sc, int gr, int gc) {
        int[][] steps = new int[N][N];
        int[][] parentR = new int[N][N];
        int[][] parentC = new int[N][N];
        boolean[][] inOpen = new boolean[N][N];
        boolean[][] inClosed = new boolean[N][N];

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                parentR[r][c] = -1;
                parentC[r][c] = -1;
            }
        }

        steps[sr][sc] = 0;
        inOpen[sr][sc] = true;

        int iter = 0;
        boolean found = false;

        while (true) {
            // Greedy choice: pick cell in Open List with smallest Manhattan distance h.
            int ur = -1, uc = -1, minH = INF;
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    if (inOpen[r][c]) {
                        int h = Math.abs(r - gr) + Math.abs(c - gc);
                        if (h < minH) {
                            minH = h;
                            ur = r;
                            uc = c;
                        }
                    }
                }
            }

            if (ur == -1) break;

            inOpen[ur][uc] = false;
            inClosed[ur][uc] = true;
            iter++;

            if (ur == gr && uc == gc) {
                printOpenClosed(inOpen, inClosed, gr, gc, iter);
                found = true;
                break;
            }

            // Add valid unvisited 4-directional neighbors to Open List.
            for (int d = 0; d < 4; d++) {
                int nr = ur + dRow[d];
                int nc = uc + dCol[d];

                if (nr >= 0 && nr < N && nc >= 0 && nc < N
                        && grid[nr][nc] != '1' && !inClosed[nr][nc] && !inOpen[nr][nc]) {
                    parentR[nr][nc] = ur;
                    parentC[nr][nc] = uc;
                    steps[nr][nc] = steps[ur][uc] + 1;
                    inOpen[nr][nc] = true;
                }
            }

            printOpenClosed(inOpen, inClosed, gr, gc, iter);
        }

        if (!found) {
            System.out.println("\nNo collision-free path exists from S to G.");
            return;
        }

        char[][] display = new char[N][N];
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                display[r][c] = grid[r][c];
            }
        }

        int[] pathR = new int[N * N];
        int[] pathC = new int[N * N];
        int len = 0;
        int cr = gr, cc = gc;
        while (cr != -1 && cc != -1) {
            pathR[len] = cr;
            pathC[len] = cc;
            len++;
            if (!(cr == sr && cc == sc) && !(cr == gr && cc == gc)) {
                display[cr][cc] = '*';
            }
            int pr = parentR[cr][cc];
            int pc = parentC[cr][cc];
            cr = pr;
            cc = pc;
        }

        System.out.print("\nPath Found (Greedy BFS): ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print("(" + pathR[i] + "," + pathC[i] + ")");
            if (i > 0) System.out.print(" -> ");
        }
        System.out.println("\nTotal Steps: " + steps[gr][gc]);

        System.out.println("\nWarehouse Grid with Path (*):");
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                System.out.print(display[r][c] + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[][] grid = new char[N][N];
        int sr = -1, scCol = -1, gr = -1, gc = -1;

        System.out.println("Enter the 6x6 warehouse grid (0=free, 1=obstacle, S=start, G=goal):");
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                grid[r][c] = sc.next().charAt(0);
                if (grid[r][c] == 'S') {
                    sr = r;
                    scCol = c;
                } else if (grid[r][c] == 'G') {
                    gr = r;
                    gc = c;
                }
            }
        }

        if (sr == -1 || gr == -1) {
            System.out.println("Grid must contain both S and G.");
            sc.close();
            return;
        }

        System.out.println("\n--- Warehouse Robot Greedy Best-First Search ---");
        solveGridGreedyBFS(grid, sr, scCol, gr, gc);
        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let R x C be the grid size (here 6 x 6 = 36 cells, V = R * C).
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: When there are no blocking obstacles along the Manhattan
 *    gradient, the robot steps straight toward G in O(R + C) iterations.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Each iteration scans up to V cells in the Open List to find
 *    the minimum `h` value.
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: In the worst case (e.g., dead-end obstacles misleading the
 *    heuristic), all V cells are explored before reaching G.
 *
 * 4. Space Complexity: O(V) = O(R * C)
 *    Explanation: The grid and tracking arrays (`steps`, `parentR`, `parentC`,
 *    `inOpen`, `inClosed`) all use O(R * C) space.
 * ============================================================================
 */
