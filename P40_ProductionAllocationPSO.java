import java.util.Random;

/*
 * ============================================================================
 * AI Practical 40: Manufacturing Production Allocation using PSO
 * ============================================================================
 * Problem Statement:
 *   Allocate 5 products across 3 machines to minimize total production cost
 *   and processing time while respecting machine capacities.
 * ============================================================================
 */

public class P40_ProductionAllocationPSO {

    static final int PRODUCTS = 5, MACHINES = 3, SWARM = 20, ITERS = 50;
    static Random rand = new Random(40);

    static int[] procTime = { 4, 6, 3, 5, 4 };
    static int[] machineCap = { 8, 9, 8 };
    static double[] machineCostRate = { 10.0, 12.0, 9.0 };

    static double fitness(double[] pos) {
        int[] used = new int[MACHINES];
        double cost = 0;
        for (int p = 0; p < PRODUCTS; p++) {
            int m = Math.max(0, Math.min(MACHINES - 1, (int) Math.round(pos[p])));
            used[m] += procTime[p];
            cost += procTime[p] * machineCostRate[m];
        }
        int maxTime = 0;
        double penalty = 0;
        for (int m = 0; m < MACHINES; m++) {
            if (used[m] > maxTime) maxTime = used[m];
            if (used[m] > machineCap[m]) penalty += (used[m] - machineCap[m]) * 100.0;
        }
        return cost + maxTime * 5.0 + penalty;
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][PRODUCTS];
        double[][] vel = new double[SWARM][PRODUCTS];
        double[][] pBest = new double[SWARM][PRODUCTS];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[PRODUCTS];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int p = 0; p < PRODUCTS; p++) {
                pos[i][p] = rand.nextDouble() * (MACHINES - 1);
                vel[i][p] = (rand.nextDouble() - 0.5);
                pBest[i][p] = pos[i][p];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int p = 0; p < PRODUCTS; p++) {
                    vel[i][p] = 0.7 * vel[i][p] + 1.5 * rand.nextDouble() * (pBest[i][p] - pos[i][p])
                            + 1.5 * rand.nextDouble() * (gBest[p] - pos[i][p]);
                    pos[i][p] = Math.max(0, Math.min(MACHINES - 1, pos[i][p] + vel[i][p]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Manufacturing Production Allocation (PSO) ===");
        for (int p = 0; p < PRODUCTS; p++) {
            int m = Math.max(0, Math.min(MACHINES - 1, (int) Math.round(gBest[p])));
            System.out.println("  Product " + (p + 1) + " (Time " + procTime[p] + ") -> Machine " + (m + 1));
        }
        System.out.printf("Optimized Cost+Time Score: %.2f%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, P = 5 products, M = 3 machines.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (P + M))
 * 2. Space Complexity                  : O(S * P)
 * ============================================================================
 */
