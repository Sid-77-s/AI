import java.util.Random;

/*
 * ============================================================================
 * AI Practical 42: Solar Panel Tilt Angle Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   Select optimal solar panel tilt angle (0 to 90 degrees) to maximize
 *   estimated solar energy generation under given sunlight conditions.
 * ============================================================================
 */

public class P42_SolarTiltAnglePSO {

    static final int SWARM = 15, ITERS = 40;
    static final double SUN_ELEVATION = 58.0; // Optimal incidence at 90 - 58 = 32 deg
    static Random rand = new Random(42);

    // Estimated energy (kWh) peaks when panel is perpendicular to sun rays.
    static double solarEnergy(double angle) {
        double rad = Math.toRadians(angle + SUN_ELEVATION);
        return Math.max(0.0, 100.0 * Math.sin(rad));
    }

    public static void main(String[] args) {
        double[] pos = new double[SWARM];
        double[] vel = new double[SWARM];
        double[] pBest = new double[SWARM];
        double[] pBestVal = new double[SWARM];
        double gBest = 0, gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            pos[i] = rand.nextDouble() * 90.0;
            vel[i] = (rand.nextDouble() - 0.5) * 6.0;
            pBest[i] = pos[i];
            pBestVal[i] = solarEnergy(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }
        System.out.printf("Initial Best Energy: %.2f kWh at %.2f deg%n", gBestVal, gBest);

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                vel[i] = 0.7 * vel[i] + 1.5 * rand.nextDouble() * (pBest[i] - pos[i])
                        + 1.5 * rand.nextDouble() * (gBest - pos[i]);
                pos[i] = Math.max(0.0, Math.min(90.0, pos[i] + vel[i]));
                double val = solarEnergy(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        System.out.println("=== Solar Panel Tilt Angle Optimization (PSO) ===");
        System.out.printf("Optimal Tilt Angle: %.2f deg%n", gBest);
        System.out.printf("Maximum Estimated Solar Energy: %.2f kWh%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size (1D search space).
 * 1. Best/Average/Worst Time Complexity: O(T * S)
 * 2. Space Complexity                  : O(S)
 * ============================================================================
 */
