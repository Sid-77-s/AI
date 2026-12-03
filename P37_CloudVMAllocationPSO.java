import java.util.Random;

/*
 * ============================================================================
 * AI Practical 37: Cloud VM Resource Allocation using PSO
 * ============================================================================
 * Problem Statement:
 *   10 VMs and 20 tasks. Distribute tasks to minimize load imbalance and
 *   respect VM CPU capacities using PSO.
 * ============================================================================
 */

public class P37_CloudVMAllocationPSO {

    static final int VMS = 10, TASKS = 20, CAP = 100, SWARM = 25, ITERS = 60;
    static Random rand = new Random(37);
    static int[] taskCpu = new int[TASKS];

    static double fitness(double[] pos) {
        int[] used = new int[VMS];
        for (int t = 0; t < TASKS; t++) {
            int vm = Math.max(0, Math.min(VMS - 1, (int) Math.round(pos[t])));
            used[vm] += taskCpu[t];
        }
        double avg = 0, penalty = 0;
        for (int v = 0; v < VMS; v++) {
            avg += used[v];
            if (used[v] > CAP) penalty += (used[v] - CAP) * 100.0;
        }
        avg /= VMS;
        double imb = 0;
        for (int v = 0; v < VMS; v++) imb += Math.abs(used[v] - avg);
        return imb + penalty;
    }

    public static void main(String[] args) {
        for (int t = 0; t < TASKS; t++) taskCpu[t] = 15 + rand.nextInt(25);

        double[][] pos = new double[SWARM][TASKS];
        double[][] vel = new double[SWARM][TASKS];
        double[][] pBest = new double[SWARM][TASKS];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[TASKS];
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int t = 0; t < TASKS; t++) {
                pos[i][t] = rand.nextDouble() * (VMS - 1);
                vel[i][t] = (rand.nextDouble() - 0.5) * 2.0;
                pBest[i][t] = pos[i][t];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int t = 0; t < TASKS; t++) {
                    vel[i][t] = 0.7 * vel[i][t] + 1.5 * rand.nextDouble() * (pBest[i][t] - pos[i][t])
                            + 1.5 * rand.nextDouble() * (gBest[t] - pos[i][t]);
                    pos[i][t] = Math.max(0, Math.min(VMS - 1, pos[i][t] + vel[i][t]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Cloud VM Resource Allocation (PSO) ===");
        int[] used = new int[VMS];
        for (int t = 0; t < TASKS; t++) used[Math.max(0, Math.min(VMS - 1, (int) Math.round(gBest[t])))] += taskCpu[t];
        for (int v = 0; v < VMS; v++) System.out.println("  VM " + (v + 1) + " -> CPU Load: " + used[v] + " / " + CAP);
        System.out.printf("Optimized Imbalance Score: %.2f%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, K = 20 tasks, V = 10 VMs.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (K + V))
 * 2. Space Complexity                  : O(S * K)
 * ============================================================================
 */
