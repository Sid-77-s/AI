import java.util.Random;

/*
 * ============================================================================
 * AI Practical 43: Neural Network Hyperparameter Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   Optimize learning rate, hidden neurons, batch size, and hidden layers
 *   using PSO to maximize neural network validation accuracy.
 * ============================================================================
 */

public class P43_HyperparameterTuningPSO {

    static final int DIM = 4, SWARM = 20, ITERS = 40;
    static Random rand = new Random(43);

    static double[] minB = { 0.0005, 16, 16, 1 };
    static double[] maxB = { 0.05,   256, 128, 5 };

    static double accuracy(double[] p) {
        double lr = p[0];
        int neurons = (int) Math.round(p[1]);
        int batch = (int) Math.round(p[2]);
        int layers = (int) Math.round(p[3]);

        double score = 96.0
                - Math.abs(lr - 0.002) * 150.0
                - Math.abs(neurons - 128) * 0.04
                - Math.abs(batch - 32) * 0.05
                - Math.abs(layers - 3) * 1.5;
        return Math.max(50.0, Math.min(99.0, score));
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
                pos[i][d] = minB[d] + rand.nextDouble() * (maxB[d] - minB[d]);
                vel[i][d] = 0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = accuracy(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }
        System.out.printf("Initial Best Accuracy: %.2f%%%n", gBestVal);

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    vel[i][d] = 0.7 * vel[i][d] + 1.5 * rand.nextDouble() * (pBest[i][d] - pos[i][d])
                            + 1.5 * rand.nextDouble() * (gBest[d] - pos[i][d]);
                    pos[i][d] = Math.max(minB[d], Math.min(maxB[d], pos[i][d] + vel[i][d]));
                }
                double val = accuracy(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i].clone(); }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i].clone(); }
            }
        }

        System.out.println("=== Neural Network Hyperparameter Optimization (PSO) ===");
        System.out.printf("  Learning Rate : %.5f%n", gBest[0]);
        System.out.println("  Hidden Neurons: " + Math.round(gBest[1]));
        System.out.println("  Batch Size    : " + Math.round(gBest[2]));
        System.out.println("  Hidden Layers : " + Math.round(gBest[3]));
        System.out.printf("Optimized Validation Accuracy: %.2f%%%n", gBestVal);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, D = 4 hyperparameters.
 * 1. Best/Average/Worst Time Complexity: O(T * S * D)
 * 2. Space Complexity                  : O(S * D)
 * ============================================================================
 */
