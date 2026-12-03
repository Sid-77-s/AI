import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 59 (and 6B): Warehouse Robot 6x6 Grid Navigation (A* Search)
 * ============================================================================
 * Problem Statement:
 *   An autonomous robot must transport a package from a storage location (S)
 *   to a dispatch station (G) on a 6x6 warehouse grid while avoiding obstacles:
 *     - '0' represents a free cell.
 *     - '1' represents an obstacle.
 *     - 'S' represents the starting position.
 *     - 'G' represents the goal position.
 *   The robot can move in four directions: up, down, left, and right.
 *   Implement A* Search to find a path from S to G, show Open and Closed
 *   lists after each iteration, and display the grid with the optimal path.
 *
 * Step-by-Step Algorithm (A* on 2D Grid):
 *   1. Read the 6x6 grid (`char[6][6]`) and locate `S(sr, sc)` and `G(gr, gc)`.
 *   2. Use Manhattan distance as the admissible heuristic:
 *        `h(r, c) = |r - gr| + |c - gc|`.
 *   3. Initialize `g[sr][sc] = 0`, `f[sr][sc] = h(sr, sc)`, and put `(sr, sc)`
 *      into the Open List.
 *   4. In each iteration:
 *        a. Pick cell `(r, c)` in Open List with the minimum `f[r][c]`.
 *        b. Move `(r, c)` to Closed List.
 *        c. If `(r, c) == (gr, gc)`, print lists and reconstruct the path.
 *        d. Check the 4 neighbors (up, down, left, right):
 *             - Skip if out of bounds, an obstacle ('1'), or in Closed List.
 *             - `newG = g[r][c] + 1`.
 *             - If neighbor not in Open List or `newG < g[nr][nc]`, update
 *               `parentR`, `parentC`, `g`, `f`, and add to Open List.
 *        e. Print Open and Closed lists after each iteration.
 *   5. Mark the optimal path on the grid with '*' and print it.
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

public class P59_WarehouseGridAStar {

    static final int N = 6;
    static final int INF = 999999;

    // 4 movement directions: Up, Down, Left, Right.
    static int[] dRow = { -1, 1, 0, 0 };
    static int[] dCol = { 0, 0, -1, 1 };

    // Prints Open and Closed lists of grid coordinates after each iteration.
    public static void printOpenClosed(boolean[][] inOpen, boolean[][] inClosed, int[][] f, int iter) {
        System.out.println("Iteration " + iter + ":");
        System.out.print("  Open List   : ");
        boolean anyOpen = false;
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (inOpen[r][c]) {
                    System.out.print("(" + r + "," + c + ",f=" + f[r][c] + ") ");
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

    public static void solveGridAStar(char[][] grid, int sr, int sc, int gr, int gc) {
        int[][] g = new int[N][N];
        int[][] f = new int[N][N];
        int[][] parentR = new int[N][N];
        int[][] parentC = new int[N][N];
        boolean[][] inOpen = new boolean[N][N];
        boolean[][] inClosed = new boolean[N][N];

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                g[r][c] = INF;
                f[r][c] = INF;
                parentR[r][c] = -1;
                parentC[r][c] = -1;
            }
        }

        g[sr][sc] = 0;
        f[sr][sc] = Math.abs(sr - gr) + Math.abs(sc - gc);
        inOpen[sr][sc] = true;

        int iter = 0;
        boolean found = false;

        while (true) {
            // Find cell (ur, uc) in Open List with minimum f value.
            int ur = -1, uc = -1, minF = INF;
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    if (inOpen[r][c] && f[r][c] < minF) {
                        minF = f[r][c];
                        ur = r;
                        uc = c;
                    }
                }
            }

            if (ur == -1) break;

            inOpen[ur][uc] = false;
            inClosed[ur][uc] = true;
            iter++;

            if (ur == gr && uc == gc) {
                printOpenClosed(inOpen, inClosed, f, iter);
                found = true;
                break;
            }

            // Explore 4 neighbors (Up, Down, Left, Right).
            for (int d = 0; d < 4; d++) {
                int nr = ur + dRow[d];
                int nc = uc + dCol[d];

                // Check grid bounds, obstacle ('1'), and Closed List.
                if (nr >= 0 && nr < N && nc >= 0 && nc < N
                        && grid[nr][nc] != '1' && !inClosed[nr][nc]) {
                    int newG = g[ur][uc] + 1;
                    int h = Math.abs(nr - gr) + Math.abs(nc - gc);
                    if (!inOpen[nr][nc] || newG < g[nr][nc]) {
                        parentR[nr][nc] = ur;
                        parentC[nr][nc] = uc;
                        g[nr][nc] = newG;
                        f[nr][nc] = newG + h;
                        inOpen[nr][nc] = true;
                    }
                }
            }

            printOpenClosed(inOpen, inClosed, f, iter);
        }

        if (!found) {
            System.out.println("\nNo collision-free path exists from S to G.");
            return;
        }

        // Reconstruct and mark the optimal path on a copy of the grid.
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

        System.out.print("\nOptimal Path (A*): ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print("(" + pathR[i] + "," + pathC[i] + ")");
            if (i > 0) System.out.print(" -> ");
        }
        System.out.println("\nTotal Steps: " + g[gr][gc]);

        System.out.println("\nWarehouse Grid with Optimal Path (*):");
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

        System.out.println("\n--- Warehouse Robot A* Search ---");
        solveGridAStar(grid, sr, scCol, gr, gc);
        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let R x C be the grid size (here 6 x 6 = 36 cells, V = R * C).
 *
 * 1. Best-case Time Complexity: O(V) (O(1) for fixed 6x6 grid)
 *    Explanation: If the Manhattan heuristic guides directly along a clear
 *    straight path to G, only O(R + C) cells are expanded, each scanning the
 *    grid array in O(V) time.
 *
 * 2. Average-case Time Complexity: O(V^2) (O(1) for fixed 6x6 grid)
 *    Explanation: Each iteration scans up to V cells to find the minimum `f`
 *    and checks 4 neighbors in O(1) time.
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: At most all V free cells are expanded once, taking O(V^2)
 *    total time with array-based Open List lookup.
 *
 * 4. Space Complexity: O(V) = O(R * C)
 *    Explanation: All arrays (`grid`, `g`, `f`, `parentR`, `parentC`, `inOpen`,
 *    `inClosed`) are of size R x C.
 * ============================================================================
 */
