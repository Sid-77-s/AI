/*
 * ============================================================================
 * AI Practical 38: Wireless Sensor Placement using PSO
 * ============================================================================
 * Problem Statement:
 *   Place 5 sensor nodes (fixed radius 3.0) in a 10x10 area to maximize
 *   geographical area coverage using PSO.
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


    const int SENSORS = 5, DIM = 2 * SENSORS, GRID = 10, SWARM = 25, ITERS = 50;
    const double RADIUS = 3.0;
    double coverage(vector<double>& pos) {
        int hit = 0;
        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                for (int s = 0; s < SENSORS; s++) {
                    if (hypot(x - pos[2 * s], y - pos[2 * s + 1]) <= RADIUS) { hit++; break; }
                }
            }
        }
        return (hit * 100.0) / (GRID * GRID);
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(DIM));
        vector<vector<double>> vel(SWARM, vector<double>(DIM));
        vector<vector<double>> pBest(SWARM, vector<double>(DIM));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(DIM);
        double gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            for (int d = 0; d < DIM; d++) {
                pos[i][d] = ((double)rand() / RAND_MAX) * (GRID - 1);
                vel[i][d] = (((double)rand() / RAND_MAX) - 0.5) * 2.0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = coverage(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    vel[i][d] = 0.7 * vel[i][d] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][d] - pos[i][d])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[d] - pos[i][d]);
                    pos[i][d] = max(0.0, min(GRID - 1.0, pos[i][d] + vel[i][d]));
                }
                double val = coverage(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Wireless Sensor Placement (PSO) ===" << endl;
        for (int s = 0; s < SENSORS; s++) printf("  Sensor %d -> (%.2f, %.2f)\n", s + 1, gBest[2 * s], gBest[2 * s + 1]);
        printf("Maximum Coverage: %.2f%%\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, N = 5 sensors, M = 100 grid cells.
 * 1. Best/Average/Worst Time Complexity: O(T * S * M * N)
 * 2. Space Complexity                  : O(S * N)
 * ============================================================================
 */
