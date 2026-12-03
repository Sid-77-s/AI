import java.util.Random;

/*
 * ============================================================================
 * AI Practical 47: Logistics Shortest Delivery Route using ACO (TSP)
 * ============================================================================
 * Problem Statement:
 *   Central warehouse (0) and 10 customer locations (1..10). Visit every
 *   customer once and return to warehouse with minimum distance using ACO.
 * ============================================================================
 */

public class P47_DeliveryRouteACO {

    static final int N = 11, ANTS = 15, ITERS = 40;
    static final double ALPHA = 1.0, BETA = 2.0, EVAP = 0.5, Q = 100.0;
    static Random rand = new Random(47);

    static double[][] dist = new double[N][N];
    static double[][] pher = new double[N][N];

    static void init() {
        double[] x = { 50, 10, 25, 40, 80, 90, 70, 30, 15, 60, 85 };
        double[] y = { 50, 20, 80, 15, 75, 30, 10, 45, 60, 90, 55 };
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                dist[i][j] = Math.hypot(x[i] - x[j], y[i] - y[j]);
                pher[i][j] = 1.0;
            }
        }
    }

    static int selectNext(int curr, boolean[] vis) {
        double[] probs = new double[N];
        double sum = 0;
        for (int j = 0; j < N; j++) {
            if (!vis[j] && dist[curr][j] > 0) {
                probs[j] = Math.pow(pher[curr][j], ALPHA) * Math.pow(1.0 / dist[curr][j], BETA);
                sum += probs[j];
            }
        }
        double r = rand.nextDouble() * sum, acc = 0;
        for (int j = 0; j < N; j++) {
            if (!vis[j]) {
                acc += probs[j];
                if (acc >= r) return j;
            }
        }
        for (int j = 0; j < N; j++) if (!vis[j]) return j;
        return 0;
    }

    public static void main(String[] args) {
        init();
        int[] bestTour = new int[N];
        double bestDist = 1e9;

        for (int it = 1; it <= ITERS; it++) {
            int[][] tours = new int[ANTS][N];
            double[] tourDists = new double[ANTS];

            for (int k = 0; k < ANTS; k++) {
                boolean[] vis = new boolean[N];
                int curr = 0;
                tours[k][0] = curr;
                vis[curr] = true;
                double d = 0;
                for (int step = 1; step < N; step++) {
                    int nxt = selectNext(curr, vis);
                    d += dist[curr][nxt];
                    curr = nxt;
                    tours[k][step] = curr;
                    vis[curr] = true;
                }
                d += dist[curr][0];
                tourDists[k] = d;
                if (d < bestDist) { bestDist = d; bestTour = tours[k].clone(); }
            }

            // Pheromone evaporation & deposition
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= (1.0 - EVAP);
            for (int k = 0; k < ANTS; k++) {
                double dep = Q / tourDists[k];
                for (int s = 0; s < N - 1; s++) {
                    int u = tours[k][s], v = tours[k][s + 1];
                    pher[u][v] += dep; pher[v][u] += dep;
                }
                pher[tours[k][N - 1]][0] += dep; pher[0][tours[k][N - 1]] += dep;
            }
        }

        System.out.println("=== Logistics Delivery Route (ACO) ===");
        System.out.print("Optimal Route: ");
        for (int node : bestTour) System.out.print(node + " -> ");
        System.out.printf("0%nMinimum Total Distance: %.2f%n", bestDist);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 11 locations.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2 + K * N)
 * ============================================================================
 */
