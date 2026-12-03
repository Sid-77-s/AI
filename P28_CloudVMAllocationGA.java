import java.util.Random;

/*
 * ============================================================================
 * AI Practical 28: Cloud VM Task Allocation using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 Virtual Machines and 20 incoming tasks (CPU & Memory requirements).
 *   Allocate tasks to VMs to minimize load imbalance and penalize overloads.
 * ============================================================================
 */

public class P28_CloudVMAllocationGA {

    static final int VMS = 10;
    static final int TASKS = 20;
    static final int VM_CPU_CAP = 100;
    static final int POP_SIZE = 40;
    static final int GENERATIONS = 80;
    static Random rand = new Random(28);

    static int[] taskCpu = new int[TASKS];

    static double evaluate(int[] alloc) {
        int[] cpuUsed = new int[VMS];
        for (int t = 0; t < TASKS; t++) cpuUsed[alloc[t]] += taskCpu[t];

        double avg = 0, penalty = 0;
        for (int v = 0; v < VMS; v++) {
            avg += cpuUsed[v];
            if (cpuUsed[v] > VM_CPU_CAP) penalty += (cpuUsed[v] - VM_CPU_CAP) * 100.0;
        }
        avg /= VMS;

        double imbalance = 0;
        for (int v = 0; v < VMS; v++) imbalance += Math.abs(cpuUsed[v] - avg);
        return imbalance + penalty;
    }

    public static void main(String[] args) {
        for (int t = 0; t < TASKS; t++) taskCpu[t] = 15 + rand.nextInt(25);

        int[][] pop = new int[POP_SIZE][TASKS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int t = 0; t < TASKS; t++) pop[i][t] = rand.nextInt(VMS);
        }

        int[] best = pop[0].clone();
        double bestScore = evaluate(best);
        System.out.printf("Initial Random Imbalance Score: %.2f%n", bestScore);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][TASKS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (evaluate(pop[a]) <= evaluate(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (evaluate(pop[a]) <= evaluate(pop[b])) ? pop[a] : pop[b];

                int pt = rand.nextInt(TASKS);
                int[] child = new int[TASKS];
                for (int t = 0; t < TASKS; t++) {
                    child[t] = (t < pt) ? p1[t] : p2[t];
                    if (rand.nextDouble() < 0.1) child[t] = rand.nextInt(VMS);
                }
                next[i] = child;
                double sc = evaluate(child);
                if (sc < bestScore) { bestScore = sc; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Cloud VM Task Allocation (Genetic Algorithm) ===");
        int[] cpuUsed = new int[VMS];
        for (int t = 0; t < TASKS; t++) cpuUsed[best[t]] += taskCpu[t];
        for (int v = 0; v < VMS; v++) {
            System.out.println("  VM " + (v + 1) + " -> CPU Load: " + cpuUsed[v] + " / " + VM_CPU_CAP);
        }
        System.out.printf("Optimized Imbalance Score: %.2f%n", bestScore);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, T = 20 tasks, V = 10 VMs.
 * 1. Best/Average/Worst Time Complexity: O(G * P * (T + V))
 * 2. Space Complexity                  : O(P * T)
 * ============================================================================
 */
