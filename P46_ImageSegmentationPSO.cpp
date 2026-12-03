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

#include <iostream>
#include <vector>
#include <string>
#include <cmath>
#include <cstdlib>
#include <cstdio>
#include <climits>
#include <algorithm>

using namespace std;


    const int SWARM = 15, ITERS = 40;
    // Sample 6x6 grayscale medical image (pixel intensities 0..255).
    vector<vector<int>> image = {
        {  20,  25,  30, 180, 190, 200 },
        {  22,  28,  35, 185, 210, 205 },
        {  18,  24,  40, 195, 220, 215 },
        {  30,  32, 175, 200, 225, 210 },
        {  25,  29, 180, 210, 230, 220 },
        {  15,  20,  35, 190, 205, 215 }
    };

    // Computes Otsu's between-class variance for threshold T.
    double otsuVariance(int T) {
        int cnt0 = 0, cnt1 = 0;
        double sum0 = 0, sum1 = 0;
        for (vector<int>& row : image) {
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

    int main() {
        vector<double> pos(SWARM);
        vector<double> vel(SWARM);
        vector<double> pBest(SWARM);
        vector<double> pBestVal(SWARM);
        double gBest = 128, gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            pos[i] = (rand() % (256));
            vel[i] = (((double)rand() / RAND_MAX) - 0.5) * 15.0;
            pBest[i] = pos[i];
            pBestVal[i] = otsuVariance((int) llround(pos[i]));
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                vel[i] = 0.7 * vel[i] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i] - pos[i])
                        + 1.5 * ((double)rand() / RAND_MAX) * (gBest - pos[i]);
                pos[i] = max(0.0, min(255.0, pos[i] + vel[i]));
                double val = otsuVariance((int) llround(pos[i]));
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        int optT = (int) llround(gBest);
        cout << "=== Medical Image Segmentation (PSO - Otsu) ===" << endl;
        printf("Optimal Threshold: %d (Between-Class Variance: %.2f)\n", optT, gBestVal);
        cout << "Segmented Image (0=Background, 1=Foreground):" << endl;
        for (vector<int>& row : image) {
            for (int px : row) cout << (px > optT ? "1 " : "0 ");
            cout << endl;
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
