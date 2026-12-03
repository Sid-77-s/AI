import java.util.Random;

/*
 * ============================================================================
 * AI Practical 50: Tourist Route Recommendation using ACO
 * ============================================================================
 * Problem Statement:
 *   A tourist visits 8 attractions starting and ending at the hotel (0).
 *   Minimize total travelling distance using Ant Colony Optimization.
 * ============================================================================
 */

public class P50_TouristRouteACO {

    static final int N = 9, ANTS = 15, ITERS = 40;
    static Random rand = new Random(50);

    static String[] names = { "Hotel", "Fort", "Museum", "Lake", "Garden", "Temple", "Palace", "Market", "Zoo" };
    static double[][] dist = new double[N][N];
    static double[][] pher = new double[N][N];

    static void init() {
        double[] x = { 0, 10, 20, 35, 50, 45, 25, 15, 5 };
        double[] y = { 0, 15, 5,  20, 10, 35, 40, 30, 20 };
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                dist[i][j] = Math.hypot(x[i] - x[j], y[i] - y[j]);
                pher[i][j] = 1.0;
            }
        }
    }

    public static void main(String[] args) {
        init();
        int[] bestTour = new int[N];
        double bestDist = 1e9;

        for (int it = 1; it <= ITERS; it++) {
            int[][] tours = new int[ANTS][N];
            double[] dArr = new double[ANTS];

            for (int k = 0; k < ANTS; k++) {
                boolean[] vis = new boolean[N];
                int curr = 0;
                tours[k][0] = 0; vis[0] = true;
                double d = 0;
                for (int s = 1; s < N; s++) {
                    double[] p = new double[N];
                    double sum = 0;
                    for (int j = 0; j < N; j++) {
                        if (!vis[j]) { p[j] = pher[curr][j] / (dist[curr][j] * dist[curr][j]); sum += p[j]; }
                    }
                    double r = rand.nextDouble() * sum, acc = 0;
                    int nxt = -1;
                    for (int j = 0; j < N; j++) if (!vis[j]) { acc += p[j]; if (acc >= r) { nxt = j; break; } }
                    if (nxt == -1) for (int j = 0; j < N; j++) if (!vis[j]) { nxt = j; break; }
                    d += dist[curr][nxt];
                    curr = nxt; tours[k][s] = curr; vis[curr] = true;
                }
                d += dist[curr][0];
                dArr[k] = d;
                if (d < bestDist) { bestDist = d; bestTour = tours[k].clone(); }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.5;
            for (int k = 0; k < ANTS; k++) {
                double dep = 100.0 / dArr[k];
                for (int s = 0; s < N - 1; s++) pher[tours[k][s]][tours[k][s + 1]] += dep;
                pher[tours[k][N - 1]][0] += dep;
            }
        }

        System.out.println("=== Tourist Route Recommendation (ACO) ===");
        System.out.print("Optimized Itinerary: ");
        for (int idx : bestTour) System.out.print(names[idx] + " -> ");
        System.out.printf("Hotel%nTotal Travelling Distance: %.2f%n", bestDist);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 9 locations.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2 + K * N)
 * ============================================================================
 */
