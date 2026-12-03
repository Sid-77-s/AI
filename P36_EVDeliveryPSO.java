import java.util.Random;

/*
 * ============================================================================
 * AI Practical 36: Electric Vehicle Delivery Fleet using PSO
 * ============================================================================
 * Problem Statement:
 *   10 EVs deliver packages to 30 customers. Minimize total energy consumption
 *   while respecting vehicle battery capacity using PSO.
 * ============================================================================
 */

public class P36_EVDeliveryPSO {

    static final int EVS = 10, CUSTOMERS = 30, CAP = 100, SWARM = 25, ITERS = 60;
    static Random rand = new Random(36);
    static int[] energy = new int[CUSTOMERS];

    static double fitness(double[] pos) {
        int[] load = new int[EVS];
        double total = 0;
        for (int c = 0; c < CUSTOMERS; c++) {
            int ev = Math.max(0, Math.min(EVS - 1, (int) Math.round(pos[c])));
            load[ev] += energy[c];
            total += energy[c];
        }
        for (int e = 0; e < EVS; e++) {
            if (load[e] > CAP) total += (load[e] - CAP) * 50.0;
        }
        return total;
    }

    public static void main(String[] args) {
        for (int c = 0; c < CUSTOMERS; c++) energy[c] = 10 + rand.nextInt(15);

        double[][] pos = new double[SWARM][CUSTOMERS];
        double[][] vel = new double[SWARM][CUSTOMERS];
        double[][] pBest = new double[SWARM][CUSTOMERS];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[CUSTOMERS];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int c = 0; c < CUSTOMERS; c++) {
                pos[i][c] = rand.nextDouble() * (EVS - 1);
                vel[i][c] = (rand.nextDouble() - 0.5) * 2.0;
                pBest[i][c] = pos[i][c];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int c = 0; c < CUSTOMERS; c++) {
                    vel[i][c] = 0.7 * vel[i][c] + 1.5 * rand.nextDouble() * (pBest[i][c] - pos[i][c])
                            + 1.5 * rand.nextDouble() * (gBest[c] - pos[i][c]);
                    pos[i][c] = Math.max(0, Math.min(EVS - 1, pos[i][c] + vel[i][c]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== EV Delivery Fleet Optimization (PSO) ===");
        int[] load = new int[EVS];
        for (int c = 0; c < CUSTOMERS; c++) load[Math.max(0, Math.min(EVS - 1, (int) Math.round(gBest[c])))] += energy[c];
        for (int e = 0; e < EVS; e++) System.out.println("  EV " + (e + 1) + " -> Energy: " + load[e] + " / " + CAP);
        System.out.println("Total Fleet Energy Score: " + gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, C = 30 customers, E = 10 EVs.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (C + E))
 * 2. Space Complexity                  : O(S * C)
 * ============================================================================
 */
