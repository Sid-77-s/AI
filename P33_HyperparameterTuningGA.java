import java.util.Random;

/*
 * ============================================================================
 * AI Practical 33: Neural Network Hyperparameter Optimization using GA
 * ============================================================================
 * Problem Statement:
 *   Optimize neural network hyperparameters: learning rate, hidden layers,
 *   neurons per layer, and batch size using a Genetic Algorithm.
 * ============================================================================
 */

public class P33_HyperparameterTuningGA {

    static final int POP_SIZE = 20, GENERATIONS = 40;
    static Random rand = new Random(33);

    static double[] lrChoices = { 0.0005, 0.001, 0.005, 0.01, 0.05 };
    static int[] layerChoices = { 1, 2, 3, 4 };
    static int[] neuronChoices = { 32, 64, 128, 256 };
    static int[] batchChoices = { 16, 32, 64, 128 };

    // Simulated validation accuracy function for a hyperparameter tuple.
    static double validationAccuracy(int[] hp) {
        double lr = lrChoices[hp[0]];
        int layers = layerChoices[hp[1]];
        int neurons = neuronChoices[hp[2]];
        int batch = batchChoices[hp[3]];

        double acc = 82.0;
        if (lr == 0.001 || lr == 0.005) acc += 6.5;
        if (layers == 2 || layers == 3) acc += 4.0;
        if (neurons == 64 || neurons == 128) acc += 3.5;
        if (batch == 32 || batch == 64) acc += 2.0;
        return acc;
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][4];
        for (int i = 0; i < POP_SIZE; i++) {
            pop[i][0] = rand.nextInt(lrChoices.length);
            pop[i][1] = rand.nextInt(layerChoices.length);
            pop[i][2] = rand.nextInt(neuronChoices.length);
            pop[i][3] = rand.nextInt(batchChoices.length);
        }

        int[] best = pop[0].clone();
        double bestAcc = validationAccuracy(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][4];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (validationAccuracy(pop[a]) >= validationAccuracy(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (validationAccuracy(pop[a]) >= validationAccuracy(pop[b])) ? pop[a] : pop[b];

                int[] child = new int[4];
                for (int k = 0; k < 4; k++) child[k] = rand.nextBoolean() ? p1[k] : p2[k];
                if (rand.nextDouble() < 0.25) {
                    int idx = rand.nextInt(4);
                    if (idx == 0) child[0] = rand.nextInt(lrChoices.length);
                    if (idx == 1) child[1] = rand.nextInt(layerChoices.length);
                    if (idx == 2) child[2] = rand.nextInt(neuronChoices.length);
                    if (idx == 3) child[3] = rand.nextInt(batchChoices.length);
                }
                next[i] = child;
                double acc = validationAccuracy(child);
                if (acc > bestAcc) { bestAcc = acc; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Neural Network Hyperparameter Optimization (GA) ===");
        System.out.println("  Learning Rate : " + lrChoices[best[0]]);
        System.out.println("  Hidden Layers : " + layerChoices[best[1]]);
        System.out.println("  Neurons/Layer : " + neuronChoices[best[2]]);
        System.out.println("  Batch Size    : " + batchChoices[best[3]]);
        System.out.printf("Best Validation Accuracy: %.2f%%%n", bestAcc);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, H = 4 hyperparameters.
 * 1. Best/Average/Worst Time Complexity: O(G * P * H)
 * 2. Space Complexity                  : O(P * H)
 * ============================================================================
 */
