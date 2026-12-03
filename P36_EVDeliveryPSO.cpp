/*
 * ============================================================================
 * AI Practical 36: Electric Vehicle Delivery Fleet using PSO
 * ============================================================================
 * Problem Statement:
 *   10 EVs deliver packages to 30 customers. Minimize total energy consumption
 *   while respecting vehicle battery capacity using PSO.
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


    const int EVS = 10, CUSTOMERS = 30, CAP = 100, SWARM = 25, ITERS = 60;
    vector<int> energy(CUSTOMERS);

    double fitness(vector<double>& pos) {
        vector<int> load(EVS);
        double total = 0;
        for (int c = 0; c < CUSTOMERS; c++) {
            int ev = max(0, min(EVS - 1, (int) llround(pos[c])));
            load[ev] += energy[c];
            total += energy[c];
        }
        for (int e = 0; e < EVS; e++) {
            if (load[e] > CAP) total += (load[e] - CAP) * 50.0;
        }
        return total;
    }

    int main() {
        for (int c = 0; c < CUSTOMERS; c++) energy[c] = 10 + (rand() % (15));

        vector<vector<double>> pos(SWARM, vector<double>(CUSTOMERS));
        vector<vector<double>> vel(SWARM, vector<double>(CUSTOMERS));
        vector<vector<double>> pBest(SWARM, vector<double>(CUSTOMERS));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(CUSTOMERS);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int c = 0; c < CUSTOMERS; c++) {
                pos[i][c] = ((double)rand() / RAND_MAX) * (EVS - 1);
                vel[i][c] = (((double)rand() / RAND_MAX) - 0.5) * 2.0;
                pBest[i][c] = pos[i][c];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int c = 0; c < CUSTOMERS; c++) {
                    vel[i][c] = 0.7 * vel[i][c] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][c] - pos[i][c])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[c] - pos[i][c]);
                    pos[i][c] = max(0.0, min((double)(EVS - 1), pos[i][c] + vel[i][c]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== EV Delivery Fleet Optimization (PSO) ===" << endl;
        vector<int> load(EVS);
        for (int c = 0; c < CUSTOMERS; c++) load[max(0, min(EVS - 1, (int) llround(gBest[c])))] += energy[c];
        for (int e = 0; e < EVS; e++) cout << "  EV " << (e << 1) << " -> Energy: " << load[e] << " / " << CAP << endl;
        cout << "Total Fleet Energy Score: " << gBestVal << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, C = 30 customers, E = 10 EVs.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (C + E))
 * 2. Space Complexity                  : O(S * C)
 * ============================================================================
 */
