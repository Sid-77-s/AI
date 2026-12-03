import java.util.Random;

/*
 * ============================================================================
 * AI Practical 34: Wireless Sensor Network Placement using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   Place 5 sensor nodes (radius 3.0) in a 10x10 area to maximize coverage
 *   percentage while minimizing overlap.
 * ============================================================================
 */

public class P34_SensorPlacementGA {

    static final int SENSORS = 5;
    static final int GRID = 10;
    static final double RADIUS = 3.0;
    static final int POP_SIZE = 30, GENERATIONS = 60;
    static Random rand = new Random(34);

    static double coveragePercent(double[] pos) {
        int covered = 0;
        for (int gx = 0; gx < GRID; gx++) {
            for (int gy = 0; gy < GRID; gy++) {
                boolean hit = false;
                for (int s = 0; s < SENSORS; s++) {
                    double dx = gx - pos[2 * s];
                    double dy = gy - pos[2 * s + 1];
                    if (Math.hypot(dx, dy) <= RADIUS) { hit = true; break; }
                }
                if (hit) covered++;
            }
        }
        return (covered * 100.0) / (GRID * GRID);
    }

    public static void main(String[] args) {
        double[][] pop = new double[POP_SIZE][2 * SENSORS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int j = 0; j < 2 * SENSORS; j++) pop[i][j] = rand.nextDouble() * (GRID - 1);
        }

        double[] best = pop[0].clone();
        double bestCov = coveragePercent(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            double[][] next = new double[POP_SIZE][2 * SENSORS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                double[] p1 = (coveragePercent(pop[a]) >= coveragePercent(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                double[] p2 = (coveragePercent(pop[a]) >= coveragePercent(pop[b])) ? pop[a] : pop[b];

                double[] child = new double[2 * SENSORS];
                for (int j = 0; j < 2 * SENSORS; j++) {
                    child[j] = 0.5 * (p1[j] + p2[j]);
                    if (rand.nextDouble() < 0.2) child[j] += (rand.nextDouble() - 0.5) * 2.0;
                    child[j] = Math.max(0.0, Math.min(GRID - 1.0, child[j]));
                }
                next[i] = child;
                double cov = coveragePercent(child);
                if (cov > bestCov) { bestCov = cov; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Wireless Sensor Network Placement (GA) ===");
        for (int s = 0; s < SENSORS; s++) {
            System.out.printf("  Sensor %d -> (%.2f, %.2f)%n", s + 1, best[2 * s], best[2 * s + 1]);
        }
        System.out.printf("Optimized Area Coverage: %.2f%%%n", bestCov);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 5 sensors, M = 100 grid cells.
 * 1. Best/Average/Worst Time Complexity: O(G * P * M * S)
 * 2. Space Complexity                  : O(P * S)
 * ============================================================================
 */
