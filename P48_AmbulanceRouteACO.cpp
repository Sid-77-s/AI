/*
 * ============================================================================
 * AI Practical 48: Ambulance Emergency Route Optimization using ACO
 * ============================================================================
 * Problem Statement:
 *   Find the shortest-time path from Hospital (0) to Emergency Site (5)
 *   across city road intersections using Ant Colony Optimization.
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


    const int N = 6, SRC = 0, DEST = 5, ANTS = 12, ITERS = 30;
    const double EVAP = 0.4, Q = 50.0;
    // Travel times in minutes (0 means no direct road).
    vector<vector<double>> time = {
        { 0, 4, 6, 0, 0, 0 },
        { 4, 0, 2, 7, 0, 0 },
        { 6, 2, 0, 3, 8, 0 },
        { 0, 7, 3, 0, 2, 5 },
        { 0, 0, 8, 2, 0, 3 },
        { 0, 0, 0, 5, 3, 0 }
    };
    vector<vector<double>> pher(N, vector<double>(N));

    int main() {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        vector<int> bestPath;
        double bestTime = 1e9;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                vector<bool> vis(N);
                vector<int> path(N);
                int len = 0, curr = SRC;
                path[len++] = curr; vis[curr] = true;
                double totalT = 0;

                while (curr != DEST && len < N) {
                    vector<double> probs(N);
                    double sum = 0;
                    for (int v = 0; v < N; v++) {
                        if (time[curr][v] > 0 && !vis[v]) {
                            probs[v] = pher[curr][v] * (1.0 / time[curr][v]);
                            sum += probs[v];
                        }
                    }
                    if (sum == 0) break;
                    double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                    int nxt = -1;
                    for (int v = 0; v < N; v++) {
                        if (probs[v] > 0) { acc += probs[v]; if (acc >= r) { nxt = v; break; } }
                    }
                    if (nxt == -1) break;
                    totalT += time[curr][nxt];
                    curr = nxt;
                    path[len++] = curr; vis[curr] = true;
                }

                if (curr == DEST) {
                    if (totalT < bestTime) {
                        bestTime = totalT;
                        bestPath.assign(len, 0);
                        for (int i = 0; i < len; i++) bestPath[i] = path[i];
                    }
                    double dep = Q / totalT;
                    for (int i = 0; i < len - 1; i++) pher[path[i]][path[i + 1]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= (1.0 - EVAP);
        }

        cout << "=== Ambulance Emergency Route (ACO) ===" << endl;
        cout << "Optimized Ambulance Route: ";
        for (int i = 0; i < (int)bestPath.size(); i++) {
            cout << bestPath[i] << (i < (int)bestPath.size() - 1 ? " -> " : "");
        }
        printf("\nEstimated Travel Time: %.2f minutes\n", bestTime);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 6 intersections.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
