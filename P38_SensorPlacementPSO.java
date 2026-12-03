import java.util.Random;

/*
 * ============================================================================
 * AI Practical 38: Wireless Sensor Placement using PSO
 * ============================================================================
 * Problem Statement:
 *   Place 5 sensor nodes (fixed radius 3.0) in a 10x10 area to maximize
 *   geographical area coverage using PSO.
 * ============================================================================
 */

public class P38_SensorPlacementPSO {

    static final int SENSORS = 5, DIM = 2 * SENSORS, GRID = 10, SWARM = 25, ITERS = 50;
    static final double RADIUS = 3.0;
    static Random rand = new Random(38);

    static double coverage(double[] pos) {
        int hit = 0;
        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                for (int s = 0; s < SENSORS; s++) {
                    if (Math.hypot(x - pos[2 * s], y - pos[2 * s + 1]) <= RADIUS) { hit++; break; }
                }
            }
        }
        return (hit * 100.0) / (GRID * GRID);
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][DIM];
        double[][] vel = new double[SWARM][DIM];
        double[][] pBest = new double[SWARM][DIM];
        double[] pBestVal = new double[SWARM];
        double[] gBest = new double[DIM];
        double gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            for (int d = 0; d < DIM; d++) {
                pos[i][d] = rand.nextDouble() * (GRID - 1);
                vel[i][d] = (rand.nextDouble() - 0.5) * 2.0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = coverage(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    vel[i][d] = 0.7 * vel[i][d] + 1.5 * rand.nextDouble() * (pBest[i][d] - pos[i][d])
                            + 1.5 * rand.nextDouble() * (gBest[d] - pos[i][d]);
                    pos[i][d] = Math.max(0.0, Math.min(GRID - 1.0, pos[i][d] + vel[i][d]));
                }
                double val = coverage(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Wireless Sensor Placement (PSO) ===");
        for (int s = 0; s < SENSORS; s++) System.out.printf("  Sensor %d -> (%.2f, %.2f)%n", s + 1, gBest[2 * s], gBest[2 * s + 1]);
        System.out.printf("Maximum Coverage: %.2f%%%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, N = 5 sensors, M = 100 grid cells.
 * 1. Best/Average/Worst Time Complexity: O(T * S * M * N)
 * 2. Space Complexity                  : O(S * N)
 * ============================================================================
 */
