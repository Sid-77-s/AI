/*
 * ============================================================================
 * AI Practical 27: Production Scheduling (Makespan) using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   A manufacturing company produces 5 products using 3 machines. Minimize
 *   the total production time (makespan) using a Genetic Algorithm.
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


    const int PRODUCTS = 5;
    const int MACHINES = 3;
    const int POP_SIZE = 30;
    const int GENERATIONS = 60;
    // Processing time: time[product][machine]
    vector<vector<int>> procTime = {
        { 4, 3, 2 },
        { 2, 5, 3 },
        { 3, 2, 4 },
        { 5, 3, 2 },
        { 2, 4, 3 }
    };

    // Computes flow-shop makespan for a given product sequence.
    int makespan(vector<int>& order) {
        vector<int> machineFree(MACHINES);
        for (int idx = 0; idx < PRODUCTS; idx++) {
            int p = order[idx];
            int prevEnd = 0;
            for (int m = 0; m < MACHINES; m++) {
                int start = max(machineFree[m], prevEnd);
                int end = start + procTime[p][m];
                machineFree[m] = end;
                prevEnd = end;
            }
        }
        return machineFree[MACHINES - 1];
    }

    vector<int> randomOrder() {
        vector<int> o(PRODUCTS);
        for (int i = 0; i < PRODUCTS; i++) o[i] = i;
        for (int i = PRODUCTS - 1; i > 0; i--) {
            int j = (rand() % (i + 1));
            int t = o[i]; o[i] = o[j]; o[j] = t;
        }
        return o;
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(PRODUCTS));
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomOrder();

        vector<int> best = pop[0];
        int bestSpan = makespan(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(PRODUCTS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> parent = (makespan(pop[a]) <= makespan(pop[b])) ? pop[a] : pop[b];
                vector<int> child = parent;
                if (((double)rand() / RAND_MAX) < 0.4) {
                    int x = (rand() % (PRODUCTS)), y = (rand() % (PRODUCTS));
                    int t = child[x]; child[x] = child[y]; child[y] = t;
                }
                next[i] = child;
                int span = makespan(child);
                if (span < bestSpan) { bestSpan = span; best = child; }
            }
            pop = next;
        }

        cout << "=== Production Scheduling (Genetic Algorithm) ===" << endl;
        cout << "Optimal Product Sequence: ";
        for (int p : best) cout << "P" << (p << 1) << " ";
        cout << "\nMinimum Makespan: " << bestSpan << " units" << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 5 products, M = 3 machines.
 * 1. Best/Average/Worst Time Complexity: O(G * P * N * M)
 * 2. Space Complexity                  : O(P * N)
 * ============================================================================
 */
