/*
 * ============================================================================
 * AI Practical 50: Tourist Route Recommendation using ACO
 * ============================================================================
 * Problem Statement:
 *   A tourist visits 8 attractions starting and ending at the hotel (0).
 *   Minimize total travelling distance using Ant Colony Optimization.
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


    const int N = 9, ANTS = 15, ITERS = 40;
    vector<string> names = { "Hotel", "Fort", "Museum", "Lake", "Garden", "Temple", "Palace", "Market", "Zoo" };
    vector<vector<double>> dist(N, vector<double>(N));
    vector<vector<double>> pher(N, vector<double>(N));

    void init() {
        vector<double> x = { 0, 10, 20, 35, 50, 45, 25, 15, 5 };
        vector<double> y = { 0, 15, 5,  20, 10, 35, 40, 30, 20 };
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                dist[i][j] = hypot(x[i] - x[j], y[i] - y[j]);
                pher[i][j] = 1.0;
            }
        }
    }

    int main() {
        init();
        vector<int> bestTour(N);
        double bestDist = 1e9;

        for (int it = 1; it <= ITERS; it++) {
            vector<vector<int>> tours(ANTS, vector<int>(N));
            vector<double> dArr(ANTS);

            for (int k = 0; k < ANTS; k++) {
                vector<bool> vis(N);
                int curr = 0;
                tours[k][0] = 0; vis[0] = true;
                double d = 0;
                for (int s = 1; s < N; s++) {
                    vector<double> p(N);
                    double sum = 0;
                    for (int j = 0; j < N; j++) {
                        if (!vis[j]) { p[j] = pher[curr][j] / (dist[curr][j] * dist[curr][j]); sum += p[j]; }
                    }
                    double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                    int nxt = -1;
                    for (int j = 0; j < N; j++) if (!vis[j]) { acc += p[j]; if (acc >= r) { nxt = j; break; } }
                    if (nxt == -1) for (int j = 0; j < N; j++) if (!vis[j]) { nxt = j; break; }
                    d += dist[curr][nxt];
                    curr = nxt; tours[k][s] = curr; vis[curr] = true;
                }
                d += dist[curr][0];
                dArr[k] = d;
                if (d < bestDist) { bestDist = d; bestTour = tours[k]; }
            }
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= 0.5;
            for (int k = 0; k < ANTS; k++) {
                double dep = 100.0 / dArr[k];
                for (int s = 0; s < N - 1; s++) pher[tours[k][s]][tours[k][s + 1]] += dep;
                pher[tours[k][N - 1]][0] += dep;
            }
        }

        cout << "=== Tourist Route Recommendation (ACO) ===" << endl;
        cout << "Optimized Itinerary: ";
        for (int idx : bestTour) cout << names[idx] << " -> ";
        printf("Hotel\nTotal Travelling Distance: %.2f\n", bestDist);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 9 locations.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2 + K * N)
 * ============================================================================
 */
