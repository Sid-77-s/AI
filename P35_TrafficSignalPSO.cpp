/*
 * ============================================================================
 * AI Practical 35: Traffic Signal Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   4 interconnected traffic signals. Optimize green signal durations (15-60s)
 *   to minimize average vehicle waiting time using Particle Swarm Optimization.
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


    const int DIM = 4, SWARM = 20, ITERS = 50;
    const double W = 0.7, C1 = 1.5, C2 = 1.5;
    const double MIN_G = 15, MAX_G = 60;
    vector<double> volume = { 45.0, 30.0, 60.0, 25.0 };

    double fitness(vector<double>& pos) {
        double cycle = 0;
        for (double p : pos) cycle += p;
        double wait = 0;
        for (int i = 0; i < DIM; i++) wait += ((cycle - pos[i]) / cycle) * volume[i];
        return wait / DIM;
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(DIM));
        vector<vector<double>> vel(SWARM, vector<double>(DIM));
        vector<vector<double>> pBest(SWARM, vector<double>(DIM));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(DIM);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int d = 0; d < DIM; d++) {
                pos[i][d] = MIN_G + ((double)rand() / RAND_MAX) * (MAX_G - MIN_G);
                vel[i][d] = (((double)rand() / RAND_MAX) - 0.5) * 5.0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    double r1 = ((double)rand() / RAND_MAX), r2 = ((double)rand() / RAND_MAX);
                    vel[i][d] = W * vel[i][d] + C1 * r1 * (pBest[i][d] - pos[i][d]) + C2 * r2 * (gBest[d] - pos[i][d]);
                    pos[i][d] = max(MIN_G, min(MAX_G, pos[i][d] + vel[i][d]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Traffic Signal Optimization (PSO) ===" << endl;
        for (int d = 0; d < DIM; d++) printf("  Signal %d Green Duration: %.2f sec\n", d + 1, gBest[d]);
        printf("Minimum Average Waiting Score: %.2f\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, D = 4 signals.
 * 1. Best/Average/Worst Time Complexity: O(T * S * D)
 * 2. Space Complexity                  : O(S * D)
 * ============================================================================
 */
