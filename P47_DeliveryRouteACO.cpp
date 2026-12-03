/*
 * ============================================================================
 * AI Practical 47: Logistics Shortest Delivery Route using ACO (TSP)
 * ============================================================================
 * Problem Statement:
 *   Central warehouse (0) and 10 customer locations (1..10). Visit every
 *   customer once and return to warehouse with minimum distance using ACO.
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


    const int N = 11, ANTS = 15, ITERS = 40;
    const double ALPHA = 1.0, BETA = 2.0, EVAP = 0.5, Q = 100.0;
    vector<vector<double>> dist(N, vector<double>(N));
    vector<vector<double>> pher(N, vector<double>(N));

    void init() {
        vector<double> x = { 50, 10, 25, 40, 80, 90, 70, 30, 15, 60, 85 };
        vector<double> y = { 50, 20, 80, 15, 75, 30, 10, 45, 60, 90, 55 };
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                dist[i][j] = hypot(x[i] - x[j], y[i] - y[j]);
                pher[i][j] = 1.0;
            }
        }
    }

    int selectNext(int curr, vector<bool>& vis) {
        vector<double> probs(N);
        double sum = 0;
        for (int j = 0; j < N; j++) {
            if (!vis[j] && dist[curr][j] > 0) {
                probs[j] = pow(pher[curr][j], ALPHA) * pow(1.0 / dist[curr][j], BETA);
                sum += probs[j];
            }
        }
        double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
        for (int j = 0; j < N; j++) {
            if (!vis[j]) {
                acc += probs[j];
                if (acc >= r) return j;
            }
        }
        for (int j = 0; j < N; j++) if (!vis[j]) return j;
        return 0;
    }

    int main() {
        init();
        vector<int> bestTour(N);
        double bestDist = 1e9;

        for (int it = 1; it <= ITERS; it++) {
            vector<vector<int>> tours(ANTS, vector<int>(N));
            vector<double> tourDists(ANTS);

            for (int k = 0; k < ANTS; k++) {
                vector<bool> vis(N);
                int curr = 0;
                tours[k][0] = curr;
                vis[curr] = true;
                double d = 0;
                for (int step = 1; step < N; step++) {
                    int nxt = selectNext(curr, vis);
                    d += dist[curr][nxt];
                    curr = nxt;
                    tours[k][step] = curr;
                    vis[curr] = true;
                }
                d += dist[curr][0];
                tourDists[k] = d;
                if (d < bestDist) { bestDist = d; bestTour = tours[k]; }
            }

            // Pheromone evaporation & deposition
            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) pher[i][j] *= (1.0 - EVAP);
            for (int k = 0; k < ANTS; k++) {
                double dep = Q / tourDists[k];
                for (int s = 0; s < N - 1; s++) {
                    int u = tours[k][s], v = tours[k][s + 1];
                    pher[u][v] += dep; pher[v][u] += dep;
                }
                pher[tours[k][N - 1]][0] += dep; pher[0][tours[k][N - 1]] += dep;
            }
        }

        cout << "=== Logistics Delivery Route (ACO) ===" << endl;
        cout << "Optimal Route: ";
        for (int node : bestTour) cout << node << " -> ";
        printf("0\nMinimum Total Distance: %.2f\n", bestDist);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, N = 11 locations.
 * 1. Best/Average/Worst Time Complexity: O(T * K * N^2)
 * 2. Space Complexity                  : O(N^2 + K * N)
 * ============================================================================
 */
