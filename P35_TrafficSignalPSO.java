import java.util.Random;

/*
 * ============================================================================
 * AI Practical 35: Traffic Signal Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   4 interconnected traffic signals. Optimize green signal durations (15-60s)
 *   to minimize average vehicle waiting time using Particle Swarm Optimization.
 * ============================================================================
 */

public class P35_TrafficSignalPSO {

    static final int DIM = 4, SWARM = 20, ITERS = 50;
    static final double W = 0.7, C1 = 1.5, C2 = 1.5;
    static final double MIN_G = 15, MAX_G = 60;
    static Random rand = new Random(35);

    static double[] volume = { 45.0, 30.0, 60.0, 25.0 };

    static double fitness(double[] pos) {
        double cycle = 0;
        for (double p : pos) cycle += p;
        double wait = 0;
        for (int i = 0; i < DIM; i++) wait += ((cycle - pos[i]) / cycle) * volume[i];
        return wait / DIM;
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][DIM];
        double[][] vel = new double[SWARM][DIM];
        double[][] pBest = new double[SWARM][DIM];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[DIM];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int d = 0; d < DIM; d++) {
                pos[i][d] = MIN_G + rand.nextDouble() * (MAX_G - MIN_G);
                vel[i][d] = (rand.nextDouble() - 0.5) * 5.0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    double r1 = rand.nextDouble(), r2 = rand.nextDouble();
                    vel[i][d] = W * vel[i][d] + C1 * r1 * (pBest[i][d] - pos[i][d]) + C2 * r2 * (gBest[d] - pos[i][d]);
                    pos[i][d] = Math.max(MIN_G, Math.min(MAX_G, pos[i][d] + vel[i][d]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Traffic Signal Optimization (PSO) ===");
        for (int d = 0; d < DIM; d++) System.out.printf("  Signal %d Green Duration: %.2f sec%n", d + 1, gBest[d]);
        System.out.printf("Minimum Average Waiting Score: %.2f%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, D = 4 signals.
 * 1. Best/Average/Worst Time Complexity: O(T * S * D)
 * 2. Space Complexity                  : O(S * D)
 * ============================================================================
 */
