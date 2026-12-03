/*
 * ============================================================================
 * AI Practical 44: Feature Selection using Binary PSO (BPSO)
 * ============================================================================
 * Problem Statement:
 *   20 features in an ML dataset. Use Binary PSO (sigmoid velocity transfer)
 *   to select the optimal subset maximizing accuracy and minimizing features.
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


    const int FEATURES = 20, SWARM = 25, ITERS = 50;
    vector<double> importance = {
        8.5, 0.2, 7.0, 0.1, 9.0, 0.0, 6.5, 0.3, 8.0, 0.1,
        7.5, 0.0, 0.2, 8.8, 0.1, 6.0, 0.0, 7.2, 0.3, 0.1
    };

    double fitness(vector<int>& bin) {
        double score = 0; int cnt = 0;
        for (int f = 0; f < FEATURES; f++) {
            if (bin[f] == 1) { score += importance[f]; cnt++; }
        }
        if (cnt == 0) return 0;
        return min(98.0, 50.0 + score * 0.75) - 0.4 * cnt;
    }

    int main() {
        vector<vector<int>> pos(SWARM, vector<int>(FEATURES));
        vector<vector<double>> vel(SWARM, vector<double>(FEATURES));
        vector<vector<int>> pBest(SWARM, vector<int>(FEATURES));
        vector<double> pBestVal(SWARM);
        vector<int> gBest(FEATURES);
        double gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            for (int f = 0; f < FEATURES; f++) {
                pos[i][f] = (rand() % (2));
                vel[i][f] = (((double)rand() / RAND_MAX) - 0.5) * 2.0;
                pBest[i][f] = pos[i][f];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int f = 0; f < FEATURES; f++) {
                    vel[i][f] = 0.7 * vel[i][f] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][f] - pos[i][f])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[f] - pos[i][f]);
                    // Sigmoid transfer function maps velocity to probability in (0, 1).
                    double sig = 1.0 / (1.0 + exp(-vel[i][f]));
                    pos[i][f] = (((double)rand() / RAND_MAX) < sig) ? 1 : 0;
                }
                double val = fitness(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        int cnt = 0;
        cout << "=== Feature Selection (Binary PSO) ===" << endl;
        cout << "Selected Features: ";
        for (int f = 0; f < FEATURES; f++) if (gBest[f] == 1) { cout << f << " "; cnt++; }
        printf("\nCount: %d / %d | Fitness Score: %.2f\n", cnt, FEATURES, gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, F = 20 features.
 * 1. Best/Average/Worst Time Complexity: O(T * S * F)
 * 2. Space Complexity                  : O(S * F)
 * ============================================================================
 */
