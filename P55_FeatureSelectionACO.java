import java.util.Random;

/*
 * ============================================================================
 * AI Practical 55: ML Feature Selection using ACO
 * ============================================================================
 * Problem Statement:
 *   20 features in a dataset. Ants construct candidate feature subsets;
 *   pheromones are updated based on accuracy and feature count.
 * ============================================================================
 */

public class P55_FeatureSelectionACO {

    static final int FEATURES = 20, ANTS = 20, ITERS = 40;
    static Random rand = new Random(55);

    static double[] importance = {
        8.5, 0.2, 7.0, 0.1, 9.0, 0.0, 6.5, 0.3, 8.0, 0.1,
        7.5, 0.0, 0.2, 8.8, 0.1, 6.0, 0.0, 7.2, 0.3, 0.1
    };

    static double evaluate(boolean[] sel) {
        double score = 0; int cnt = 0;
        for (int f = 0; f < FEATURES; f++) if (sel[f]) { score += importance[f]; cnt++; }
        if (cnt == 0) return 0;
        return Math.min(98.0, 50.0 + score * 0.75) - 0.4 * cnt;
    }

    public static void main(String[] args) {
        double[] pher = new double[FEATURES];
        for (int f = 0; f < FEATURES; f++) pher[f] = 1.0;

        boolean[] bestSel = new boolean[FEATURES];
        double bestFit = -1;

        for (int it = 1; it <= ITERS; it++) {
            boolean[][] sols = new boolean[ANTS][FEATURES];
            double[] fits = new double[ANTS];

            for (int k = 0; k < ANTS; k++) {
                for (int f = 0; f < FEATURES; f++) {
                    double prob = pher[f] / (pher[f] + 1.0);
                    sols[k][f] = rand.nextDouble() < prob;
                }
                fits[k] = evaluate(sols[k]);
                if (fits[k] > bestFit) { bestFit = fits[k]; bestSel = sols[k].clone(); }
            }
            for (int f = 0; f < FEATURES; f++) pher[f] *= 0.7;
            for (int k = 0; k < ANTS; k++) {
                double dep = fits[k] / 50.0;
                for (int f = 0; f < FEATURES; f++) if (sols[k][f]) pher[f] += dep;
            }
        }

        int cnt = 0;
        System.out.println("=== ML Feature Selection (ACO) ===");
        System.out.print("Selected Features: ");
        for (int f = 0; f < FEATURES; f++) if (bestSel[f]) { System.out.print(f + " "); cnt++; }
        System.out.printf("%nCount: %d / %d | Fitness Score: %.2f%n", cnt, FEATURES, bestFit);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, F = 20 features.
 * 1. Best/Average/Worst Time Complexity: O(T * K * F)
 * 2. Space Complexity                  : O(K * F)
 * ============================================================================
 */
