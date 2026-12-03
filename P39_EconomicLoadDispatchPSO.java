import java.util.Random;

/*
 * ============================================================================
 * AI Practical 39: Economic Load Dispatch using PSO
 * ============================================================================
 * Problem Statement:
 *   5 generators with min/max capacities and operating costs. Meet 300 MW
 *   electricity demand while minimizing total generation cost using PSO.
 * ============================================================================
 */

public class P39_EconomicLoadDispatchPSO {

    static final int GENS = 5, SWARM = 25, ITERS = 80;
    static final double DEMAND = 300.0;
    static Random rand = new Random(39);

    static double[] minCap = { 20, 30, 25, 40, 20 };
    static double[] maxCap = { 100, 120, 90, 130, 80 };
    static double[] costPerMW = { 12.0, 10.5, 14.0, 9.8, 13.0 };

    static double fitness(double[] p) {
        double sum = 0, cost = 0;
        for (int g = 0; g < GENS; g++) { sum += p[g]; cost += p[g] * costPerMW[g]; }
        return cost + Math.abs(sum - DEMAND) * 100.0;
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][GENS];
        double[][] vel = new double[SWARM][GENS];
        double[][] pBest = new double[SWARM][GENS];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[GENS];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int g = 0; g < GENS; g++) {
                pos[i][g] = minCap[g] + rand.nextDouble() * (maxCap[g] - minCap[g]);
                vel[i][g] = (rand.nextDouble() - 0.5) * 10.0;
                pBest[i][g] = pos[i][g];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int g = 0; g < GENS; g++) {
                    vel[i][g] = 0.7 * vel[i][g] + 1.5 * rand.nextDouble() * (pBest[i][g] - pos[i][g])
                            + 1.5 * rand.nextDouble() * (gBest[g] - pos[i][g]);
                    pos[i][g] = Math.max(minCap[g], Math.min(maxCap[g], pos[i][g] + vel[i][g]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Economic Load Dispatch (PSO) ===");
        double total = 0, rawCost = 0;
        for (int g = 0; g < GENS; g++) {
            total += gBest[g]; rawCost += gBest[g] * costPerMW[g];
            System.out.printf("  Generator %d -> %.2f MW%n", g + 1, gBest[g]);
        }
        System.out.printf("Total: %.2f MW (Demand: %.2f MW) | Cost: %.2f%n", total, DEMAND, rawCost);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, G = 5 generators.
 * 1. Best/Average/Worst Time Complexity: O(T * S * G)
 * 2. Space Complexity                  : O(S * G)
 * ============================================================================
 */
