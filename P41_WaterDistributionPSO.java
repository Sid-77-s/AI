import java.util.Random;

/*
 * ============================================================================
 * AI Practical 41: Municipal Water Distribution using PSO
 * ============================================================================
 * Problem Statement:
 *   Supply water to 5 residential areas through pipelines/pumps. Minimize
 *   pumping energy while satisfying minimum water demand and pipe capacities.
 * ============================================================================
 */

public class P41_WaterDistributionPSO {

    static final int AREAS = 5, SWARM = 25, ITERS = 60;
    static Random rand = new Random(41);

    static double[] minDemand = { 20, 35, 25, 40, 30 };
    static double[] maxPipeCap = { 50, 60, 45, 70, 55 };
    static double[] energyFactor = { 1.2, 1.5, 1.1, 1.8, 1.3 };

    static double fitness(double[] flow) {
        double energy = 0, penalty = 0;
        for (int a = 0; a < AREAS; a++) {
            energy += flow[a] * energyFactor[a];
            if (flow[a] < minDemand[a]) penalty += (minDemand[a] - flow[a]) * 100.0;
        }
        return energy + penalty;
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][AREAS];
        double[][] vel = new double[SWARM][AREAS];
        double[][] pBest = new double[SWARM][AREAS];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[AREAS];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int a = 0; a < AREAS; a++) {
                pos[i][a] = minDemand[a] + rand.nextDouble() * (maxPipeCap[a] - minDemand[a]);
                vel[i][a] = (rand.nextDouble() - 0.5) * 4.0;
                pBest[i][a] = pos[i][a];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int a = 0; a < AREAS; a++) {
                    vel[i][a] = 0.7 * vel[i][a] + 1.5 * rand.nextDouble() * (pBest[i][a] - pos[i][a])
                            + 1.5 * rand.nextDouble() * (gBest[a] - pos[i][a]);
                    pos[i][a] = Math.max(0.0, Math.min(maxPipeCap[a], pos[i][a] + vel[i][a]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Municipal Water Distribution (PSO) ===");
        for (int a = 0; a < AREAS; a++) {
            System.out.printf("  Area %d -> Flow: %.2f (Min Demand: %.0f, Max Cap: %.0f)%n",
                    a + 1, gBest[a], minDemand[a], maxPipeCap[a]);
        }
        System.out.printf("Minimum Pumping Energy: %.2f%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, A = 5 residential areas.
 * 1. Best/Average/Worst Time Complexity: O(T * S * A)
 * 2. Space Complexity                  : O(S * A)
 * ============================================================================
 */
