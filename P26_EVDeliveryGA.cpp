/*
 * ============================================================================
 * AI Practical 26: Electric Vehicle Delivery Routing using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 electric vehicles deliver packages to 30 customers. Each EV has a
 *   limited battery capacity. Minimize total energy consumption.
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


    const int EVS = 10;
    const int CUSTOMERS = 30;
    const int BATTERY_CAP = 100;
    const int POP_SIZE = 40;
    const int GENERATIONS = 100;
    vector<int> energyCost(CUSTOMERS);

    double evaluateCost(vector<int>& assign) {
        vector<int> load(EVS);
        double total = 0;
        for (int c = 0; c < CUSTOMERS; c++) {
            int ev = assign[c];
            load[ev] += energyCost[c];
            total += energyCost[c];
        }
        // Penalize battery capacity violations.
        for (int e = 0; e < EVS; e++) {
            if (load[e] > BATTERY_CAP) total += (load[e] - BATTERY_CAP) * 50.0;
        }
        return total;
    }

    int main() {
        for (int c = 0; c < CUSTOMERS; c++) energyCost[c] = 10 + (rand() % (15));

        vector<vector<int>> pop(POP_SIZE, vector<int>(CUSTOMERS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int c = 0; c < CUSTOMERS; c++) pop[i][c] = (rand() % (EVS));
        }

        vector<int> best = pop[0];
        double bestCost = evaluateCost(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(CUSTOMERS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];

                int pt = (rand() % (CUSTOMERS));
                vector<int> child(CUSTOMERS);
                for (int c = 0; c < CUSTOMERS; c++) {
                    child[c] = (c < pt) ? p1[c] : p2[c];
                    if (((double)rand() / RAND_MAX) < 0.1) child[c] = (rand() % (EVS));
                }
                next[i] = child;
                double cost = evaluateCost(child);
                if (cost < bestCost) { bestCost = cost; best = child; }
            }
            pop = next;
        }

        cout << "=== Electric Vehicle Fleet Routing (Genetic Algorithm) ===" << endl;
        vector<int> evLoad(EVS);
        for (int c = 0; c < CUSTOMERS; c++) evLoad[best[c]] += energyCost[c];
        for (int e = 0; e < EVS; e++) {
            cout << "  EV " << (e << 1) << " -> Energy Used: " << evLoad[e] << " / " << BATTERY_CAP << endl;
        }
        cout << "Total Fleet Energy Score: " << bestCost << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, C = 30 customers, E = 10 EVs.
 * 1. Best/Average/Worst Time Complexity: O(G * P * (C + E))
 * 2. Space Complexity                  : O(P * C)
 * ============================================================================
 */
