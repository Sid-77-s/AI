/*
 * ============================================================================
 * AI Practical 37: Cloud VM Resource Allocation using PSO
 * ============================================================================
 * Problem Statement:
 *   10 VMs and 20 tasks. Distribute tasks to minimize load imbalance and
 *   respect VM CPU capacities using PSO.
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


    const int VMS = 10, TASKS = 20, CAP = 100, SWARM = 25, ITERS = 60;
    vector<int> taskCpu(TASKS);

    double fitness(vector<double>& pos) {
        vector<int> used(VMS);
        for (int t = 0; t < TASKS; t++) {
            int vm = max(0, min(VMS - 1, (int) llround(pos[t])));
            used[vm] += taskCpu[t];
        }
        double avg = 0, penalty = 0;
        for (int v = 0; v < VMS; v++) {
            avg += used[v];
            if (used[v] > CAP) penalty += (used[v] - CAP) * 100.0;
        }
        avg /= VMS;
        double imb = 0;
        for (int v = 0; v < VMS; v++) imb += abs(used[v] - avg);
        return imb + penalty;
    }

    int main() {
        for (int t = 0; t < TASKS; t++) taskCpu[t] = 15 + (rand() % (25));

        vector<vector<double>> pos(SWARM, vector<double>(TASKS));
        vector<vector<double>> vel(SWARM, vector<double>(TASKS));
        vector<vector<double>> pBest(SWARM, vector<double>(TASKS));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(TASKS);
        double gBestVal = 1e9;

        for (int i = 0; i < SWARM; i++) {
            for (int t = 0; t < TASKS; t++) {
                pos[i][t] = ((double)rand() / RAND_MAX) * (VMS - 1);
                vel[i][t] = (((double)rand() / RAND_MAX) - 0.5) * 2.0;
                pBest[i][t] = pos[i][t];
            }
            pBestVal[i] = fitness(pos[i]);
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int t = 0; t < TASKS; t++) {
                    vel[i][t] = 0.7 * vel[i][t] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][t] - pos[i][t])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[t] - pos[i][t]);
                    pos[i][t] = max(0.0, min((double)(VMS - 1), pos[i][t] + vel[i][t]));
                }
                double val = fitness(pos[i]);
                if (val < pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val < gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Cloud VM Resource Allocation (PSO) ===" << endl;
        vector<int> used(VMS);
        for (int t = 0; t < TASKS; t++) used[max(0, min(VMS - 1, (int) llround(gBest[t])))] += taskCpu[t];
        for (int v = 0; v < VMS; v++) cout << "  VM " << (v << 1) << " -> CPU Load: " << used[v] << " / " << CAP << endl;
        printf("Optimized Imbalance Score: %.2f\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, K = 20 tasks, V = 10 VMs.
 * 1. Best/Average/Worst Time Complexity: O(T * S * (K + V))
 * 2. Space Complexity                  : O(S * K)
 * ============================================================================
 */
