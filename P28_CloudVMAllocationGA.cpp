/*
 * ============================================================================
 * AI Practical 28: Cloud VM Task Allocation using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 Virtual Machines and 20 incoming tasks (CPU & Memory requirements).
 *   Allocate tasks to VMs to minimize load imbalance and penalize overloads.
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


    const int VMS = 10;
    const int TASKS = 20;
    const int VM_CPU_CAP = 100;
    const int POP_SIZE = 40;
    const int GENERATIONS = 80;
    vector<int> taskCpu(TASKS);

    double evaluate(vector<int>& alloc) {
        vector<int> cpuUsed(VMS);
        for (int t = 0; t < TASKS; t++) cpuUsed[alloc[t]] += taskCpu[t];

        double avg = 0, penalty = 0;
        for (int v = 0; v < VMS; v++) {
            avg += cpuUsed[v];
            if (cpuUsed[v] > VM_CPU_CAP) penalty += (cpuUsed[v] - VM_CPU_CAP) * 100.0;
        }
        avg /= VMS;

        double imbalance = 0;
        for (int v = 0; v < VMS; v++) imbalance += abs(cpuUsed[v] - avg);
        return imbalance + penalty;
    }

    int main() {
        for (int t = 0; t < TASKS; t++) taskCpu[t] = 15 + (rand() % (25));

        vector<vector<int>> pop(POP_SIZE, vector<int>(TASKS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int t = 0; t < TASKS; t++) pop[i][t] = (rand() % (VMS));
        }

        vector<int> best = pop[0];
        double bestScore = evaluate(best);
        printf("Initial Random Imbalance Score: %.2f\n", bestScore);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(TASKS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (evaluate(pop[a]) <= evaluate(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (evaluate(pop[a]) <= evaluate(pop[b])) ? pop[a] : pop[b];

                int pt = (rand() % (TASKS));
                vector<int> child(TASKS);
                for (int t = 0; t < TASKS; t++) {
                    child[t] = (t < pt) ? p1[t] : p2[t];
                    if (((double)rand() / RAND_MAX) < 0.1) child[t] = (rand() % (VMS));
                }
                next[i] = child;
                double sc = evaluate(child);
                if (sc < bestScore) { bestScore = sc; best = child; }
            }
            pop = next;
        }

        cout << "=== Cloud VM Task Allocation (Genetic Algorithm) ===" << endl;
        vector<int> cpuUsed(VMS);
        for (int t = 0; t < TASKS; t++) cpuUsed[best[t]] += taskCpu[t];
        for (int v = 0; v < VMS; v++) {
            cout << "  VM " << (v << 1) << " -> CPU Load: " << cpuUsed[v] << " / " << VM_CPU_CAP << endl;
        }
        printf("Optimized Imbalance Score: %.2f\n", bestScore);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, T = 20 tasks, V = 10 VMs.
 * 1. Best/Average/Worst Time Complexity: O(G * P * (T + V))
 * 2. Space Complexity                  : O(P * T)
 * ============================================================================
 */
