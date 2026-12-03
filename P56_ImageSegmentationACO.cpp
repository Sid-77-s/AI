/*
 * ============================================================================
 * AI Practical 56: Medical Image Segmentation using ACO
 * ============================================================================
 * Problem Statement:
 *   Identify optimal pixel intensity threshold for medical image segmentation
 *   using Ant Colony Optimization maximizing Otsu's between-class variance.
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


    const int ANTS = 15, ITERS = 30;
    vector<vector<int>> image = {
        {  20,  25,  30, 180, 190, 200 },
        {  22,  28,  35, 185, 210, 205 },
        {  18,  24,  40, 195, 220, 215 },
        {  30,  32, 175, 200, 225, 210 },
        {  25,  29, 180, 210, 230, 220 },
        {  15,  20,  35, 190, 205, 215 }
    };

    double otsu(int T) {
        int c0 = 0, c1 = 0; double s0 = 0, s1 = 0;
        for (vector<int>& row : image) for (int px : row) {
            if (px <= T) { c0++; s0 += px; } else { c1++; s1 += px; }
        }
        if (c0 == 0 || c1 == 0) return 0;
        double w0 = (double) c0 / (c0 + c1), w1 = (double) c1 / (c0 + c1);
        double m0 = s0 / c0, m1 = s1 / c1;
        return w0 * w1 * (m0 - m1) * (m0 - m1);
    }

    int main() {
        vector<double> pher(256);
        for (int i = 0; i < 256; i++) pher[i] = 1.0;

        int bestT = 128;
        double bestVar = -1;

        for (int it = 1; it <= ITERS; it++) {
            double sum = 0;
            for (double p : pher) sum += p;

            vector<int> antT(ANTS);
            vector<double> antVar(ANTS);
            for (int k = 0; k < ANTS; k++) {
                double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                int t = 128;
                for (int i = 0; i < 256; i++) { acc += pher[i]; if (acc >= r) { t = i; break; } }
                antT[k] = t;
                antVar[k] = otsu(t);
                if (antVar[k] > bestVar) { bestVar = antVar[k]; bestT = t; }
            }
            for (int i = 0; i < 256; i++) pher[i] *= 0.7;
            for (int k = 0; k < ANTS; k++) pher[antT[k]] += antVar[k] / 1000.0;
        }

        cout << "=== Medical Image Segmentation (ACO) ===" << endl;
        printf("Optimal Intensity Threshold: %d (Variance: %.2f)\n", bestT, bestVar);
        cout << "Segmented Image:" << endl;
        for (vector<int>& row : image) {
            for (int px : row) cout << (px > bestT ? "1 " : "0 ");
            cout << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, L = 256 intensity levels, P = 36 pixels.
 * 1. Best/Average/Worst Time Complexity: O(T * K * (L + P))
 * 2. Space Complexity                  : O(L + P)
 * ============================================================================
 */
