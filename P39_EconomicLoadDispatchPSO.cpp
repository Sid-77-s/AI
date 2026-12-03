/*
 * ============================================================================
 * AI Practical 39: Economic Load Dispatch using PSO
 * ============================================================================
 * Problem Statement:
 *   5 generators with min/max capacities and operating costs. Meet 300 MW
 *   electricity demand while minimizing total generation cost using PSO.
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


    const int GENS = 5, SWARM = 25, ITERS = 80;
    const double DEMAND = 300.0;
    vector<double> minCap = { 20, 30, 25, 40, 20 };
    vector<double> maxCap = { 100, 120, 90, 130, 80 };
    vector<double> costPerMW = { 12.0, 10.5, 14.0, 9.8, 13.0 };

    double fitness(vector<double>& p) {
        double sum = 0, cost = 0;
        for (int g = 0; g < GENS; g++) { sum += p[g]; cost += p[g] * costPerMW[g]; }
        return cost + abs(sum - DEMAND) * 100.0;
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(GENS));
        vector<vector<double>> vel(SWARM, vector<double>(GENS));
        vector<vector<double>> pBest(SWARM, vector<double>(GENS));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(GENS);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int g = 0; g < GENS; g++) {
                pos[i][g] = minCap[g] + ((double)rand() / RAND_MAX) * (maxCap[g] - minCap[g]);
                vel[i][g] = (((double)rand() / RAND_MAX) - 0.5) * 10.0;
                pBest[i][g] = pos[i][g];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int g = 0; g < GENS; g++) {
                    vel[i][g] = 0.7 * vel[i][g] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][g] - pos[i][g])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[g] - pos[i][g]);
                    pos[i][g] = max(minCap[g], min(maxCap[g], pos[i][g] + vel[i][g]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Economic Load Dispatch (PSO) ===" << endl;
        double total = 0, rawCost = 0;
        for (int g = 0; g < GENS; g++) {
            total += gBest[g]; rawCost += gBest[g] * costPerMW[g];
            printf("  Generator %d -> %.2f MW\n", g + 1, gBest[g]);
        }
        printf("Total: %.2f MW (Demand: %.2f MW) | Cost: %.2f\n", total, DEMAND, rawCost);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, G = 5 generators.
 * 1. Best/Average/Worst Time Complexity: O(T * S * G)
 * 2. Space Complexity                  : O(S * G)
 * ============================================================================
 */
