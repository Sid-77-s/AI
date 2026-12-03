/*
 * ============================================================================
 * AI Practical 54: Water Distribution Pipeline Network using ACO
 * ============================================================================
 * Problem Statement:
 *   Connect a central reservoir (0) to 5 residential areas (1..5) with
 *   minimum total pipeline installation cost using ACO.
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


    const int N = 6, ANTS = 15, ITERS = 30;
    vector<vector<int>> installCost = {
        { 0, 12, 18, 0,  0,  0 },
        { 12, 0, 10, 15, 0,  0 },
        { 18, 10, 0, 8,  14, 0 },
        { 0, 15, 8,  0,  9, 11 },
        { 0,  0, 14, 9,  0,  7 },
        { 0,  0,  0, 11, 7,  0 }
    };
    vector<vector<double>> pher(N, vector<double>(N));

    int main() {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        vector<int> bestU(N - 1), bestV(N - 1);
        int bestCost = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                vector<bool> inTree(N);
                inTree[0] = true;
                vector<int> eU(N - 1), eV(N - 1);
                int total = 0, edges = 0;

                // Ant grows a connected spanning tree starting from Reservoir 0.
                while (edges < N - 1) {
                    vector<int> candU(N * N), candV(N * N);
                    vector<double> w(N * N);
                    int cnt = 0; double sum = 0;
                    for (int u = 0; u < N; u++) {
                        if (!inTree[u]) continue;
                        for (int v = 0; v < N; v++) {
                            if (!inTree[v] && installCost[u][v] > 0) {
                                candU[cnt] = u; candV[cnt] = v;
                                w[cnt] = pher[u][v] / installCost[u][v];
                                sum += w[cnt]; cnt++;
                            }
                        }
                    }
                    if (cnt == 0) break;
                    double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                    int pick = cnt - 1;
                    for (int c = 0; c < cnt; c++) { acc += w[c]; if (acc >= r) { pick = c; break; } }
                    eU[edges] = candU[pick]; eV[edges] = candV[pick];
                    total += installCost[candU[pick]][candV[pick]];
                    inTree[candV[pick]] = true;
                    edges++;
                }

                if (edges == N - 1) {
                    if (total < bestCost) { bestCost = total; bestU = eU; bestV = eV; }
                    double dep = 50.0 / total;
                    for (int i = 0; i < N - 1; i++) pher[eU[i]][eV[i]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.6;
        }

        cout << "=== Water Distribution Pipeline Network (ACO) ===" << endl;
        for (int i = 0; i < N - 1; i++) {
            cout << "  Pipeline " << bestU[i] << " - " << bestV[i]
                    << " (Cost: " << installCost[bestU[i]][bestV[i]] << ")" << endl;
        }
        cout << "Total Installation Cost: " << bestCost << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 6 water points.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^3)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
