import java.util.Random;

/*
 * ============================================================================
 * AI Practical 29: Traffic Signal Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   4 interconnected traffic signals. Optimize green signal durations (15-60s)
 *   to minimize average waiting time of vehicles.
 * ============================================================================
 */

public class P29_TrafficSignalGA {

    static final int SIGNALS = 4;
    static final int MIN_GREEN = 15, MAX_GREEN = 60;
    static final int POP_SIZE = 30, GENERATIONS = 60;
    static Random rand = new Random(29);

    static double[] trafficVolume = { 45.0, 30.0, 60.0, 25.0 }; // vehicles/min

    static double avgWaitTime(int[] green) {
        int cycle = 0;
        for (int g : green) cycle += g;
        double wait = 0;
        for (int i = 0; i < SIGNALS; i++) {
            double redRatio = (double) (cycle - green[i]) / cycle;
            wait += redRatio * trafficVolume[i];
        }
        return wait / SIGNALS;
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][SIGNALS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int s = 0; s < SIGNALS; s++) {
                pop[i][s] = MIN_GREEN + rand.nextInt(MAX_GREEN - MIN_GREEN + 1);
            }
        }

        int[] best = pop[0].clone();
        double bestWait = avgWaitTime(best);
        System.out.printf("Initial Waiting Score: %.2f%n", bestWait);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][SIGNALS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (avgWaitTime(pop[a]) <= avgWaitTime(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (avgWaitTime(pop[a]) <= avgWaitTime(pop[b])) ? pop[a] : pop[b];

                int[] child = new int[SIGNALS];
                for (int s = 0; s < SIGNALS; s++) {
                    child[s] = (rand.nextBoolean()) ? p1[s] : p2[s];
                    if (rand.nextDouble() < 0.2) {
                        child[s] = MIN_GREEN + rand.nextInt(MAX_GREEN - MIN_GREEN + 1);
                    }
                }
                next[i] = child;
                double w = avgWaitTime(child);
                if (w < bestWait) { bestWait = w; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Traffic Signal Timing Optimization (GA) ===");
        for (int s = 0; s < SIGNALS; s++) {
            System.out.println("  Signal " + (s + 1) + " Green Duration: " + best[s] + " sec");
        }
        System.out.printf("Optimized Average Waiting Score: %.2f%n", bestWait);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 4 signals.
 * 1. Best/Average/Worst Time Complexity: O(G * P * S)
 * 2. Space Complexity                  : O(P * S)
 * ============================================================================
 */
