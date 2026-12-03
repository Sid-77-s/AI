/*
 * ============================================================================
 * AI Practical 30: Economic Load Dispatch using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   5 power generators with different capacities and operating costs.
 *   Meet electricity demand (300 MW) while minimizing total generation cost.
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


    const int GENS = 5;
    const double DEMAND = 300.0;
    const int POP_SIZE = 40, GENERATIONS = 100;
    vector<double> minCap = { 20, 30, 25, 40, 20 };
    vector<double> maxCap = { 100, 120, 90, 130, 80 };
    vector<double> costPerMW = { 12.0, 10.5, 14.0, 9.8, 13.0 };

    double evaluateCost(vector<double>& out) {
        double totalPower = 0, cost = 0;
        for (int i = 0; i < GENS; i++) {
            totalPower += out[i];
            cost += out[i] * costPerMW[i];
        }
        // Penalize deviation from required demand.
        cost += abs(totalPower - DEMAND) * 100.0;
        return cost;
    }

    int main() {
        vector<vector<double>> pop(POP_SIZE, vector<double>(GENS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int g = 0; g < GENS; g++) {
                pop[i][g] = minCap[g] + ((double)rand() / RAND_MAX) * (maxCap[g] - minCap[g]);
            }
        }

        vector<double> best = pop[0];
        double bestCost = evaluateCost(best);

        for (int gen = 1; gen <= GENERATIONS; gen++) {
            vector<vector<double>> next(POP_SIZE, vector<double>(GENS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<double> p1 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<double> p2 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];

                vector<double> child(GENS);
                for (int g = 0; g < GENS; g++) {
                    child[g] = 0.5 * (p1[g] + p2[g]);
                    if (((double)rand() / RAND_MAX) < 0.2) {
                        child[g] += (((double)rand() / RAND_MAX) - 0.5) * 20.0;
                    }
                    child[g] = max(minCap[g], min(maxCap[g], child[g]));
                }
                next[i] = child;
                double c = evaluateCost(child);
                if (c < bestCost) { bestCost = c; best = child; }
            }
            pop = next;
        }

        cout << "=== Economic Load Dispatch (Genetic Algorithm) ===" << endl;
        double totalMW = 0, rawCost = 0;
        for (int g = 0; g < GENS; g++) {
            totalMW += best[g];
            rawCost += best[g] * costPerMW[g];
            printf("  Generator %d -> %.2f MW (Cost/MW: %.2f)\n", g + 1, best[g], costPerMW[g]);
        }
        printf("Total Generation: %.2f MW (Demand: %.2f MW) | Cost: %.2f\n", totalMW, DEMAND, rawCost);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 5 generators.
 * 1. Best/Average/Worst Time Complexity: O(G * P * N)
 * 2. Space Complexity                  : O(P * N)
 * ============================================================================
 */
