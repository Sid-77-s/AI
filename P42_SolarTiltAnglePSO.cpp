/*
 * ============================================================================
 * AI Practical 42: Solar Panel Tilt Angle Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   Select optimal solar panel tilt angle (0 to 90 degrees) to maximize
 *   estimated solar energy generation under given sunlight conditions.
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


    const int SWARM = 15, ITERS = 40;
    const double SUN_ELEVATION = 58.0; // Optimal incidence at 90 - 58 = 32 deg
    // Estimated energy (kWh) peaks when panel is perpendicular to sun rays.
    double solarEnergy(double angle) {
        double rad = (3.14159265358979323846 / 180.0) * (angle + SUN_ELEVATION);
        return max(0.0, 100.0 * sin(rad));
    }

    int main() {
        vector<double> pos(SWARM);
        vector<double> vel(SWARM);
        vector<double> pBest(SWARM);
        vector<double> pBestVal(SWARM);
        double gBest = 0, gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            pos[i] = ((double)rand() / RAND_MAX) * 90.0;
            vel[i] = (((double)rand() / RAND_MAX) - 0.5) * 6.0;
            pBest[i] = pos[i];
            pBestVal[i] = solarEnergy(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }
        printf("Initial Best Energy: %.2f kWh at %.2f deg\n", gBestVal, gBest);

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                vel[i] = 0.7 * vel[i] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i] - pos[i])
                        + 1.5 * ((double)rand() / RAND_MAX) * (gBest - pos[i]);
                pos[i] = max(0.0, min(90.0, pos[i] + vel[i]));
                double val = solarEnergy(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Solar Panel Tilt Angle Optimization (PSO) ===" << endl;
        printf("Optimal Tilt Angle: %.2f deg\n", gBest);
        printf("Maximum Estimated Solar Energy: %.2f kWh\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size (1D search space).
 * 1. Best/Average/Worst Time Complexity: O(T * S)
 * 2. Space Complexity                  : O(S)
 * ============================================================================
 */
