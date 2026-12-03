/*
 * ============================================================================
 * AI Practical 40: Manufacturing Production Allocation using PSO
 * ============================================================================
 * Problem Statement:
 *   Allocate 5 products across 3 machines to minimize total production cost
 *   and processing time while respecting machine capacities.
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


    const int PRODUCTS = 5, MACHINES = 3, SWARM = 20, ITERS = 50;
    vector<int> procTime = { 4, 6, 3, 5, 4 };
    vector<int> machineCap = { 8, 9, 8 };
    vector<double> machineCostRate = { 10.0, 12.0, 9.0 };

    double fitness(vector<double>& pos) {
        vector<int> used(MACHINES);
        double cost = 0;
        for (int p = 0; p < PRODUCTS; p++) {
            int m = max(0, min(MACHINES - 1, (int) llround(pos[p])));
            used[m] += procTime[p];
            cost += procTime[p] * machineCostRate[m];
        }
        int maxTime = 0;
        double penalty = 0;
        for (int m = 0; m < MACHINES; m++) {
            if (used[m] > maxTime) maxTime = used[m];
            if (used[m] > machineCap[m]) penalty += (used[m] - machineCap[m]) * 100.0;
        }
        return cost + maxTime * 5.0 + penalty;
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(PRODUCTS));
        vector<vector<double>> vel(SWARM, vector<double>(PRODUCTS));
        vector<vector<double>> pBest(SWARM, vector<double>(PRODUCTS));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(PRODUCTS);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int p = 0; p < PRODUCTS; p++) {
                pos[i][p] = ((double)rand() / RAND_MAX) * (MACHINES - 1);
                vel[i][p] = (((double)rand() / RAND_MAX) - 0.5);
                pBest[i][p] = pos[i][p];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int p = 0; p < PRODUCTS; p++) {
                    vel[i][p] = 0.7 * vel[i][p] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][p] - pos[i][p])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[p] - pos[i][p]);
                    pos[i][p] = max(0.0, min((double)(MACHINES - 1), pos[i][p] + vel[i][p]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Manufacturing Production Allocation (PSO) ===" << endl;
        for (int p = 0; p < PRODUCTS; p++) {
            int m = max(0, min(MACHINES - 1, (int) llround(gBest[p])));
            cout << "  Product " << (p << 1) << " (Time " << procTime[p] << ") -> Machine " << (m << 1) << endl;
        }
        printf("Optimized Cost+Time Score: %.2f\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, P = 5 products, M = 3 machines.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (P + M))
 * 2. Space Complexity                  : O(S * P)
 * ============================================================================
 */
