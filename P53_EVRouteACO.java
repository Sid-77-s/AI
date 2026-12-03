import java.util.Random;

/*
 * ============================================================================
 * AI Practical 53: EV Route Planning with Charging Stations using ACO
 * ============================================================================
 * Problem Statement:
 *   An EV travels from Start (0) to Destination (5) with limited battery
 *   capacity (60 units). Some nodes have charging stations that recharge to 60.
 *   Find an energy-feasible minimum-distance route using ACO.
 * ============================================================================
 */

public class P53_EVRouteACO {

    static final int N = 6, SRC = 0, DEST = 5, MAX_BAT = 60, ANTS = 15, ITERS = 35;
    static Random rand = new Random(53);

    static boolean[] hasCharger = { false, true, false, true, false, false };
    static int[][] dist = {
        { 0, 35, 50, 0,  0,  0 },
        { 35, 0, 20, 40, 0,  0 },
        { 50, 20, 0, 30, 45, 0 },
        { 0, 40, 30, 0,  25, 45 },
        { 0,  0, 45, 25, 0,  20 },
        { 0,  0,  0, 45, 20, 0 }
    };
    static double[][] pher = new double[N][N];

    public static void main(String[] args) {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        int[] bestPath = null;
        int bestDist = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                boolean[] vis = new boolean[N];
                int[] path = new int[N];
                int len = 0, curr = SRC, bat = MAX_BAT, totalD = 0;
                path[len++] = curr; vis[curr] = true;

                while (curr != DEST && len < N) {
                    double[] p = new double[N];
                    double sum = 0;
                    for (int v = 0; v < N; v++) {
                        // Only move to reachable nodes within remaining battery.
                        if (dist[curr][v] > 0 && !vis[v] && dist[curr][v] <= bat) {
                            p[v] = pher[curr][v] / dist[curr][v];
                            sum += p[v];
                        }
                    }
                    if (sum == 0) break;
                    double r = rand.nextDouble() * sum, acc = 0;
                    int nxt = -1;
                    for (int v = 0; v < N; v++) if (p[v] > 0) { acc += p[v]; if (acc >= r) { nxt = v; break; } }
                    if (nxt == -1) break;
                    bat -= dist[curr][nxt];
                    totalD += dist[curr][nxt];
                    curr = nxt;
                    if (hasCharger[curr]) bat = MAX_BAT; // Recharge at charging station
                    path[len++] = curr; vis[curr] = true;
                }

                if (curr == DEST) {
                    if (totalD < bestDist) {
                        bestDist = totalD;
                        bestPath = new int[len];
                        for (int i = 0; i < len; i++) bestPath[i] = path[i];
                    }
                    double dep = 100.0 / totalD;
                    for (int i = 0; i < len - 1; i++) pher[path[i]][path[i + 1]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.6;
        }

        System.out.println("=== EV Route Planning with Charging Stations (ACO) ===");
        System.out.print("Optimized EV Route: ");
        for (int i = 0; i < bestPath.length; i++) {
            System.out.print(bestPath[i] + (hasCharger[bestPath[i]] ? "(Charge)" : ""));
            if (i < bestPath.length - 1) System.out.print(" -> ");
        }
        System.out.println("\nMinimum Travelling Distance: " + bestDist);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 6 locations.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
