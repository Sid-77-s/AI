/*
 * ============================================================================
 * AI Practical 41: Municipal Water Distribution using PSO
 * ============================================================================
 * Problem Statement:
 *   Supply water to 5 residential areas through pipelines/pumps. Minimize
 *   pumping energy while satisfying minimum water demand and pipe capacities.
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


    const int AREAS = 5, SWARM = 25, ITERS = 60;
    vector<double> minDemand = { 20, 35, 25, 40, 30 };
    vector<double> maxPipeCap = { 50, 60, 45, 70, 55 };
    vector<double> energyFactor = { 1.2, 1.5, 1.1, 1.8, 1.3 };

    double fitness(vector<double>& flow) {
        double energy = 0, penalty = 0;
        for (int a = 0; a < AREAS; a++) {
            energy += flow[a] * energyFactor[a];
            if (flow[a] < minDemand[a]) penalty += (minDemand[a] - flow[a]) * 100.0;
        }
        return energy + penalty;
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(AREAS));
        vector<vector<double>> vel(SWARM, vector<double>(AREAS));
        vector<vector<double>> pBest(SWARM, vector<double>(AREAS));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(AREAS);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int a = 0; a < AREAS; a++) {
                pos[i][a] = minDemand[a] + ((double)rand() / RAND_MAX) * (maxPipeCap[a] - minDemand[a]);
                vel[i][a] = (((double)rand() / RAND_MAX) - 0.5) * 4.0;
                pBest[i][a] = pos[i][a];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int a = 0; a < AREAS; a++) {
                    vel[i][a] = 0.7 * vel[i][a] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][a] - pos[i][a])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[a] - pos[i][a]);
                    pos[i][a] = max(0.0, min(maxPipeCap[a], pos[i][a] + vel[i][a]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Municipal Water Distribution (PSO) ===" << endl;
        for (int a = 0; a < AREAS; a++) {
            printf("  Area %d -> Flow: %.2f (Min Demand: %.0f, Max Cap: %.0f)\n",
                    a + 1, gBest[a], minDemand[a], maxPipeCap[a]);
        }
        printf("Minimum Pumping Energy: %.2f\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, A = 5 residential areas.
 * 1. Best/Average/Worst Time Complexity: O(T * S * A)
 * 2. Space Complexity                  : O(S * A)
 * ============================================================================
 */
