/*
 * ============================================================================
 * AI Practical 55: ML Feature Selection using ACO
 * ============================================================================
 * Problem Statement:
 *   20 features in a dataset. Ants construct candidate feature subsets;
 *   pheromones are updated based on accuracy and feature count.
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


    const int FEATURES = 20, ANTS = 20, ITERS = 40;
    vector<double> importance = {
        8.5, 0.2, 7.0, 0.1, 9.0, 0.0, 6.5, 0.3, 8.0, 0.1,
        7.5, 0.0, 0.2, 8.8, 0.1, 6.0, 0.0, 7.2, 0.3, 0.1
    };

    double evaluate(vector<bool>& sel) {
        double score = 0; int cnt = 0;
        for (int f = 0; f < FEATURES; f++) if (sel[f]) { score += importance[f]; cnt++; }
        if (cnt == 0) return 0;
        return min(98.0, 50.0 + score * 0.75) - 0.4 * cnt;
    }

    int main() {
        vector<double> pher(FEATURES);
        for (int f = 0; f < FEATURES; f++) pher[f] = 1.0;

        vector<bool> bestSel(FEATURES);
        double bestFit = -1;

        for (int it = 1; it <= ITERS; it++) {
            vector<vector<bool>> sols(ANTS, vector<bool>(FEATURES));
            vector<double> fits(ANTS);

            for (int k = 0; k < ANTS; k++) {
                for (int f = 0; f < FEATURES; f++) {
                    double prob = pher[f] / (pher[f] + 1.0);
                    sols[k][f] = ((double)rand() / RAND_MAX) < prob;
                }
                fits[k] = evaluate(sols[k]);
                if (fits[k] > bestFit) { bestFit = fits[k]; bestSel = sols[k]; }
            }
            for (int f = 0; f < FEATURES; f++) pher[f] *= 0.7;
            for (int k = 0; k < ANTS; k++) {
                double dep = fits[k] / 50.0;
                for (int f = 0; f < FEATURES; f++) if (sols[k][f]) pher[f] += dep;
            }
        }

        int cnt = 0;
        cout << "=== ML Feature Selection (ACO) ===" << endl;
        cout << "Selected Features: ";
        for (int f = 0; f < FEATURES; f++) if (bestSel[f]) { cout << f << " "; cnt++; }
        printf("\nCount: %d / %d | Fitness Score: %.2f\n", cnt, FEATURES, bestFit);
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
