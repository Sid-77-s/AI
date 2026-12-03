import java.util.Random;

/*
 * ============================================================================
 * AI Practical 54: Water Distribution Pipeline Network using ACO
 * ============================================================================
 * Problem Statement:
 *   Connect a central reservoir (0) to 5 residential areas (1..5) with
 *   minimum total pipeline installation cost using ACO.
 * ============================================================================
 */

public class P54_WaterPipelineACO {

    static final int N = 6, ANTS = 15, ITERS = 30;
    static Random rand = new Random(54);

    static int[][] installCost = {
        { 0, 12, 18, 0,  0,  0 },
        { 12, 0, 10, 15, 0,  0 },
        { 18, 10, 0, 8,  14, 0 },
        { 0, 15, 8,  0,  9, 11 },
        { 0,  0, 14, 9,  0,  7 },
        { 0,  0,  0, 11, 7,  0 }
    };
    static double[][] pher = new double[N][N];

    public static void main(String[] args) {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        int[] bestU = new int[N - 1], bestV = new int[N - 1];
        int bestCost = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                boolean[] inTree = new boolean[N];
                inTree[0] = true;
                int[] eU = new int[N - 1], eV = new int[N - 1];
                int total = 0, edges = 0;

                // Ant grows a connected spanning tree starting from Reservoir 0.
                while (edges < N - 1) {
                    int[] candU = new int[N * N], candV = new int[N * N];
                    double[] w = new double[N * N];
                    int cnt = 0; double sum = 0;
                    for (int u = 0; u < N; u++) {
                        if (!inTree[u]) continue;
                        for (int v = 0; v < N; v++) {
                            if (!inTree[v] && installCost[u][v] > 0) {
                                candU[cnt] = u; candV[cnt] = v;
                                w[cnt] = pher[u][v] / installCost[u][v];
                                sum += w[cnt]; cnt++;
                            }
                        }
                    }
                    if (cnt == 0) break;
                    double r = rand.nextDouble() * sum, acc = 0;
                    int pick = cnt - 1;
                    for (int c = 0; c < cnt; c++) { acc += w[c]; if (acc >= r) { pick = c; break; } }
                    eU[edges] = candU[pick]; eV[edges] = candV[pick];
                    total += installCost[candU[pick]][candV[pick]];
                    inTree[candV[pick]] = true;
                    edges++;
                }

                if (edges == N - 1) {
                    if (total < bestCost) { bestCost = total; bestU = eU.clone(); bestV = eV.clone(); }
                    double dep = 50.0 / total;
                    for (int i = 0; i < N - 1; i++) pher[eU[i]][eV[i]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.6;
        }

        System.out.println("=== Water Distribution Pipeline Network (ACO) ===");
        for (int i = 0; i < N - 1; i++) {
            System.out.println("  Pipeline " + bestU[i] + " - " + bestV[i]
                    + " (Cost: " + installCost[bestU[i]][bestV[i]] + ")");
        }
        System.out.println("Total Installation Cost: " + bestCost);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 6 water points.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^3)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
