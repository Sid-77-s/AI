import java.util.Random;

/*
 * ============================================================================
 * AI Practical 46: Medical Image Segmentation using PSO (Otsu Thresholding)
 * ============================================================================
 * Problem Statement:
 *   Segment a grayscale medical image into regions based on pixel intensity.
 *   Use PSO to find optimal intensity threshold maximizing Otsu's between-class
 *   variance.
 * ============================================================================
 */

public class P46_ImageSegmentationPSO {

    static final int SWARM = 15, ITERS = 40;
    static Random rand = new Random(46);

    // Sample 6x6 grayscale medical image (pixel intensities 0..255).
    static int[][] image = {
        {  20,  25,  30, 180, 190, 200 },
        {  22,  28,  35, 185, 210, 205 },
        {  18,  24,  40, 195, 220, 215 },
        {  30,  32, 175, 200, 225, 210 },
        {  25,  29, 180, 210, 230, 220 },
        {  15,  20,  35, 190, 205, 215 }
    };

    // Computes Otsu's between-class variance for threshold T.
    static double otsuVariance(int T) {
        int cnt0 = 0, cnt1 = 0;
        double sum0 = 0, sum1 = 0;
        for (int[] row : image) {
            for (int px : row) {
                if (px <= T) { cnt0++; sum0 += px; }
                else { cnt1++; sum1 += px; }
            }
        }
        if (cnt0 == 0 || cnt1 == 0) return 0;
        int total = cnt0 + cnt1;
        double w0 = (double) cnt0 / total, w1 = (double) cnt1 / total;
        double m0 = sum0 / cnt0, m1 = sum1 / cnt1;
        return w0 * w1 * (m0 - m1) * (m0 - m1);
    }

    public static void main(String[] args) {
        double[] pos = new double[SWARM];
        double[] vel = new double[SWARM];
        double[] pBest = new double[SWARM];
        double[] pBestVal = new double[SWARM];
        double gBest = 128, gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            pos[i] = rand.nextInt(256);
            vel[i] = (rand.nextDouble() - 0.5) * 15.0;
            pBest[i] = pos[i];
            pBestVal[i] = otsuVariance((int) Math.round(pos[i]));
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                vel[i] = 0.7 * vel[i] + 1.5 * rand.nextDouble() * (pBest[i] - pos[i])
                        + 1.5 * rand.nextDouble() * (gBest - pos[i]);
                pos[i] = Math.max(0, Math.min(255, pos[i] + vel[i]));
                double val = otsuVariance((int) Math.round(pos[i]));
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        int optT = (int) Math.round(gBest);
        System.out.println("=== Medical Image Segmentation (PSO - Otsu) ===");
        System.out.printf("Optimal Threshold: %d (Between-Class Variance: %.2f)%n", optT, gBestVal);
        System.out.println("Segmented Image (0=Background, 1=Foreground):");
        for (int[] row : image) {
            for (int px : row) System.out.print((px > optT ? "1 " : "0 "));
            System.out.println();
        }
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, P = total pixels (36).
 * 1. Best/Average/Worst Time Complexity: O(T * S * P)
 * 2. Space Complexity                  : O(S + P)
 * ============================================================================
 */
