import java.util.Random;

/*
 * ============================================================================
 * AI Practical 52: Warehouse Robot 2D Grid Pathfinding using ACO
 * ============================================================================
 * Problem Statement:
 *   An automated robot navigates a 6x6 warehouse 2D grid from (0,0) to (5,5)
 *   avoiding obstacles ('1') using Ant Colony Optimization.
 * ============================================================================
 */

public class P52_WarehouseGridACO {

    static final int N = 6, ANTS = 20, ITERS = 40;
    static Random rand = new Random(52);
    static int[] dr = { -1, 1, 0, 0 }, dc = { 0, 0, -1, 1 };

    static int[][] grid = {
        { 0, 0, 0, 1, 0, 0 },
        { 1, 1, 0, 1, 0, 1 },
        { 0, 0, 0, 0, 0, 0 },
        { 0, 1, 1, 1, 1, 0 },
        { 0, 0, 0, 1, 0, 0 },
        { 1, 1, 0, 0, 0, 0 }
    };

    public static void main(String[] args) {
        double[][] pher = new double[N][N];
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) pher[r][c] = 1.0;

        int[] bestR = null, bestC = null;
        int bestLen = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                boolean[][] vis = new boolean[N][N];
                int[] pR = new int[N * N], pC = new int[N * N];
                int len = 0, r = 0, c = 0;
                pR[len] = r; pC[len] = c; len++; vis[r][c] = true;

                while (!(r == N - 1 && c == N - 1) && len < N * N) {
                    double[] w = new double[4];
                    double sum = 0;
                    for (int d = 0; d < 4; d++) {
                        int nr = r + dr[d], nc = c + dc[d];
                        if (nr >= 0 && nr < N && nc >= 0 && nc < N && grid[nr][nc] == 0 && !vis[nr][nc]) {
                            int distGoal = Math.abs(nr - (N - 1)) + Math.abs(nc - (N - 1)) + 1;
                            w[d] = pher[nr][nc] * (1.0 / distGoal);
                            sum += w[d];
                        }
                    }
                    if (sum == 0) break;
                    double rnd = rand.nextDouble() * sum, acc = 0;
                    int chosen = -1;
                    for (int d = 0; d < 4; d++) if (w[d] > 0) { acc += w[d]; if (acc >= rnd) { chosen = d; break; } }
                    if (chosen == -1) break;
                    r += dr[chosen]; c += dc[chosen];
                    pR[len] = r; pC[len] = c; len++; vis[r][c] = true;
                }

                if (r == N - 1 && c == N - 1) {
                    if (len < bestLen) {
                        bestLen = len;
                        bestR = new int[len]; bestC = new int[len];
                        for (int i = 0; i < len; i++) { bestR[i] = pR[i]; bestC[i] = pC[i]; }
                    }
                    double dep = 20.0 / len;
                    for (int i = 0; i < len; i++) pher[pR[i]][pC[i]] += dep;
                }
            }
            for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) pher[r][c] *= 0.7;
        }

        System.out.println("=== Warehouse Robot Grid Pathfinding (ACO) ===");
        System.out.print("Optimal Path: ");
        for (int i = 0; i < bestLen; i++) System.out.print("(" + bestR[i] + "," + bestC[i] + ")" + (i < bestLen - 1 ? " -> " : ""));
        System.out.println("\nTotal Steps: " + (bestLen - 1));
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, V = N*N = 36 grid cells.
 * 1. Best/Average/Worst Time Complexity: O(T * K * V)
 * 2. Space Complexity                  : O(V)
 * ============================================================================
 */
