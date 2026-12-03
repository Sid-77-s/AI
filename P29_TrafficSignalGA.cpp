/*
 * ============================================================================
 * AI Practical 29: Traffic Signal Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   4 interconnected traffic signals. Optimize green signal durations (15-60s)
 *   to minimize average waiting time of vehicles.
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


    const int SIGNALS = 4;
    const int MIN_GREEN = 15, MAX_GREEN = 60;
    const int POP_SIZE = 30, GENERATIONS = 60;
    vector<double> trafficVolume = { 45.0, 30.0, 60.0, 25.0 }; // vehicles/min

    double avgWaitTime(vector<int>& green) {
        int cycle = 0;
        for (int g : green) cycle += g;
        double wait = 0;
        for (int i = 0; i < SIGNALS; i++) {
            double redRatio = (double) (cycle - green[i]) / cycle;
            wait += redRatio * trafficVolume[i];
        }
        return wait / SIGNALS;
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(SIGNALS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int s = 0; s < SIGNALS; s++) {
                pop[i][s] = MIN_GREEN + (rand() % (MAX_GREEN - MIN_GREEN + 1));
            }
        }

        vector<int> best = pop[0];
        double bestWait = avgWaitTime(best);
        printf("Initial Waiting Score: %.2f\n", bestWait);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(SIGNALS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (avgWaitTime(pop[a]) <= avgWaitTime(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (avgWaitTime(pop[a]) <= avgWaitTime(pop[b])) ? pop[a] : pop[b];

                vector<int> child(SIGNALS);
                for (int s = 0; s < SIGNALS; s++) {
                    child[s] = ((rand() % 2 == 0)) ? p1[s] : p2[s];
                    if (((double)rand() / RAND_MAX) < 0.2) {
                        child[s] = MIN_GREEN + (rand() % (MAX_GREEN - MIN_GREEN + 1));
                    }
                }
                next[i] = child;
                double w = avgWaitTime(child);
                if (w < bestWait) { bestWait = w; best = child; }
            }
            pop = next;
        }

        cout << "=== Traffic Signal Timing Optimization (GA) ===" << endl;
        for (int s = 0; s < SIGNALS; s++) {
            cout << "  Signal " << (s << 1) << " Green Duration: " << best[s] << " sec" << endl;
        }
        printf("Optimized Average Waiting Score: %.2f\n", bestWait);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 4 signals.
 * 1. Best/Average/Worst Time Complexity: O(G * P * S)
 * 2. Space Complexity                  : O(P * S)
 * ============================================================================
 */
