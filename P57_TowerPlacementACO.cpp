/*
 * ============================================================================
 * AI Practical 57: Telecom Tower Placement using ACO
 * ============================================================================
 * Problem Statement:
 *   Select optimal subset of candidate tower locations to maximize city
 *   coverage percentage at minimum installation cost using ACO.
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


    const int TOWERS = 6, ZONES = 8, ANTS = 15, ITERS = 35;
    vector<int> towerCost = { 30, 40, 25, 35, 20, 45 };
    vector<vector<bool>> covers = {
        { true,  true,  false, false, false, false, false, false }, // T1
        { false, true,  true,  true,  false, false, false, false }, // T2
        { false, false, false, true,  true,  false, false, false }, // T3
        { false, false, false, false, true,  true,  true,  false }, // T4
        { true,  false, false, false, false, false, true,  true  }, // T5
        { false, false, true,  false, false, true,  false, true  }  // T6
    };

    double fitness(vector<bool>& chosen, vector<double>& outCov, vector<int>& outCost) {
        vector<bool> zCov(ZONES);
        int cost = 0;
        for (int t = 0; t < TOWERS; t++) {
            if (chosen[t]) {
                cost += towerCost[t];
                for (int z = 0; z < ZONES; z++) if (covers[t][z]) zCov[z] = true;
            }
        }
        int cnt = 0;
        for (bool b : zCov) if (b) cnt++;
        outCov[0] = (cnt * 100.0) / ZONES;
        outCost[0] = cost;
        return outCov[0] * 2.0 - cost * 0.5;
    }

    int main() {
        vector<double> pher(TOWERS);
        for (int t = 0; t < TOWERS; t++) pher[t] = 1.0;

        vector<bool> best(TOWERS);
        double bestFit = -1e9, bestCov = 0;
        int bestCost = 0;
        vector<double> tmpCov(1);
        vector<int> tmpCost(1);

        for (int it = 1; it <= ITERS; it++) {
            vector<vector<bool>> sols(ANTS, vector<bool>(TOWERS));
            vector<double> fits(ANTS);
            for (int k = 0; k < ANTS; k++) {
                for (int t = 0; t < TOWERS; t++) sols[k][t] = ((double)rand() / RAND_MAX) < (pher[t] / (pher[t] + 1.0));
                fits[k] = fitness(sols[k], tmpCov, tmpCost);
                if (fits[k] > bestFit) {
                    bestFit = fits[k]; best = sols[k];
                    bestCov = tmpCov[0]; bestCost = tmpCost[0];
                }
            }
            for (int t = 0; t < TOWERS; t++) pher[t] *= 0.7;
            for (int k = 0; k < ANTS; k++) {
                if (fits[k] > 0) for (int t = 0; t < TOWERS; t++) if (sols[k][t]) pher[t] += fits[k] / 50.0;
            }
        }

        cout << "=== Telecom Tower Placement (ACO) ===" << endl;
        cout << "Selected Towers: ";
        for (int t = 0; t < TOWERS; t++) if (best[t]) cout << "T" << (t << 1) << " ";
        printf("\nCoverage: %.1f%% | Total Cost: %d\n", bestCov, bestCost);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 6 towers, Z = 8 zones.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N * Z)
 * 2. Space Complexity                  : O(K * N + N * Z)
 * ============================================================================
 */
