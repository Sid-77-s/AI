import java.util.Random;

/*
 * ============================================================================
 * AI Practical 49: Communication Network Routing using ACO
 * ============================================================================
 * Problem Statement:
 *   10 routers connected through communication links. Identify the minimum
 *   routing cost path from Router 0 to Router 9 using ACO.
 * ============================================================================
 */

public class P49_NetworkRoutingACO {

    static final int N = 10, SRC = 0, DEST = 9, ANTS = 15, ITERS = 35;
    static Random rand = new Random(49);

    static int[][] cost = {
        { 0, 4, 3, 0, 0, 0, 0, 0, 0, 0 },
        { 4, 0, 2, 5, 0, 0, 0, 0, 0, 0 },
        { 3, 2, 0, 3, 6, 0, 0, 0, 0, 0 },
        { 0, 5, 3, 0, 2, 4, 0, 0, 0, 0 },
        { 0, 0, 6, 2, 0, 3, 5, 0, 0, 0 },
        { 0, 0, 0, 4, 3, 0, 2, 6, 0, 0 },
        { 0, 0, 0, 0, 5, 2, 0, 3, 4, 0 },
        { 0, 0, 0, 0, 0, 6, 3, 0, 2, 4 },
        { 0, 0, 0, 0, 0, 0, 4, 2, 0, 3 },
        { 0, 0, 0, 0, 0, 0, 0, 4, 3, 0 }
    };
    static double[][] pher = new double[N][N];

    public static void main(String[] args) {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        int[] bestPath = null;
        int bestCost = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                boolean[] vis = new boolean[N];
                int[] path = new int[N];
                int len = 0, curr = SRC, total = 0;
                path[len++] = curr; vis[curr] = true;

                while (curr != DEST && len < N) {
                    double[] probs = new double[N];
                    double sum = 0;
                    for (int v = 0; v < N; v++) {
                        if (cost[curr][v] > 0 && !vis[v]) {
                            probs[v] = pher[curr][v] / cost[curr][v];
                            sum += probs[v];
                        }
                    }
                    if (sum == 0) break;
                    double r = rand.nextDouble() * sum, acc = 0;
                    int nxt = -1;
                    for (int v = 0; v < N; v++) {
                        if (probs[v] > 0) { acc += probs[v]; if (acc >= r) { nxt = v; break; } }
                    }
                    if (nxt == -1) break;
                    total += cost[curr][nxt];
                    curr = nxt; path[len++] = curr; vis[curr] = true;
                }

                if (curr == DEST) {
                    if (total < bestCost) {
                        bestCost = total;
                        bestPath = new int[len];
                        for (int i = 0; i < len; i++) bestPath[i] = path[i];
                    }
                    double dep = 50.0 / total;
                    for (int i = 0; i < len - 1; i++) pher[path[i]][path[i + 1]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.6;
        }

        System.out.println("=== Communication Network Routing (ACO) ===");
        System.out.print("Optimized Path: ");
        for (int i = 0; i < bestPath.length; i++) System.out.print("R" + bestPath[i] + (i < bestPath.length - 1 ? " -> " : ""));
        System.out.println("\nMinimum Routing Cost: " + bestCost);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 10 routers.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
