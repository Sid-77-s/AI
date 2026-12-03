/*
 * ============================================================================
 * AI Practical 49: Communication Network Routing using ACO
 * ============================================================================
 * Problem Statement:
 *   10 routers connected through communication links. Identify the minimum
 *   routing cost path from Router 0 to Router 9 using ACO.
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


    const int N = 10, SRC = 0, DEST = 9, ANTS = 15, ITERS = 35;
    vector<vector<int>> cost = {
        { 0, 4, 3, 0, 0, 0, 0, 0, 0, 0 },
        { 4, 0, 2, 5, 0, 0, 0, 0, 0, 0 },
        { 3, 2, 0, 3, 6, 0, 0, 0, 0, 0 },
        { 0, 5, 3, 0, 2, 4, 0, 0, 0, 0 },
        { 0, 0, 6, 2, 0, 3, 5, 0, 0, 0 },
        { 0, 0, 0, 4, 3, 0, 2, 6, 0, 0 },
        { 0, 0, 0, 0, 5, 2, 0, 3, 4, 0 },
        { 0, 0, 0, 0, 0, 6, 3, 0, 2, 4 },
        { 0, 0, 0, 0, 0, 0, 4, 2, 0, 3 },
        { 0, 0, 0, 0, 0, 0, 0, 4, 3, 0 }
    };
    vector<vector<double>> pher(N, vector<double>(N));

    int main() {
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] = 1.0;

        vector<int> bestPath;
        int bestCost = 999999;

        for (int it = 1; it <= ITERS; it++) {
            for (int k = 0; k < ANTS; k++) {
                vector<bool> vis(N);
                vector<int> path(N);
                int len = 0, curr = SRC, total = 0;
                path[len++] = curr; vis[curr] = true;

                while (curr != DEST && len < N) {
                    vector<double> probs(N);
                    double sum = 0;
                    for (int v = 0; v < N; v++) {
                        if (cost[curr][v] > 0 && !vis[v]) {
                            probs[v] = pher[curr][v] / cost[curr][v];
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
                    total += cost[curr][nxt];
                    curr = nxt; path[len++] = curr; vis[curr] = true;
                }

                if (curr == DEST) {
                    if (total < bestCost) {
                        bestCost = total;
                        bestPath.assign(len, 0);
                        for (int i = 0; i < len; i++) bestPath[i] = path[i];
                    }
                    double dep = 50.0 / total;
                    for (int i = 0; i < len - 1; i++) pher[path[i]][path[i + 1]] += dep;
                }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.6;
        }

        cout << "=== Communication Network Routing (ACO) ===" << endl;
        cout << "Optimized Path: ";
        for (int i = 0; i < (int)bestPath.size(); i++) cout << "R" << bestPath[i] << (i < (int)bestPath.size() - 1 ? " -> " : "");
        cout << "\nMinimum Routing Cost: " << bestCost << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 10 routers.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2)
 * ============================================================================
 */
