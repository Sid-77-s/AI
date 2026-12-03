/*
 * ============================================================================
 * AI Practical 34: Wireless Sensor Network Placement using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   Place 5 sensor nodes (radius 3.0) in a 10x10 area to maximize coverage
 *   percentage while minimizing overlap.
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


    const int SENSORS = 5;
    const int GRID = 10;
    const double RADIUS = 3.0;
    const int POP_SIZE = 30, GENERATIONS = 60;
    double coveragePercent(vector<double>& pos) {
        int covered = 0;
        for (int gx = 0; gx < GRID; gx++) {
            for (int gy = 0; gy < GRID; gy++) {
                bool hit = false;
                for (int s = 0; s < SENSORS; s++) {
                    double dx = gx - pos[2 * s];
                    double dy = gy - pos[2 * s + 1];
                    if (hypot(dx, dy) <= RADIUS) { hit = true; break; }
                }
                if (hit) covered++;
            }
        }
        return (covered * 100.0) / (GRID * GRID);
    }

    int main() {
        vector<vector<double>> pop(POP_SIZE, vector<double>(2 * SENSORS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int j = 0; j < 2 * SENSORS; j++) pop[i][j] = ((double)rand() / RAND_MAX) * (GRID - 1);
        }

        vector<double> best = pop[0];
        double bestCov = coveragePercent(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<double>> next(POP_SIZE, vector<double>(2 * SENSORS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<double> p1 = (coveragePercent(pop[a]) >= coveragePercent(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<double> p2 = (coveragePercent(pop[a]) >= coveragePercent(pop[b])) ? pop[a] : pop[b];

                vector<double> child(2 * SENSORS);
                for (int j = 0; j < 2 * SENSORS; j++) {
                    child[j] = 0.5 * (p1[j] + p2[j]);
                    if (((double)rand() / RAND_MAX) < 0.2) child[j] += (((double)rand() / RAND_MAX) - 0.5) * 2.0;
                    child[j] = max(0.0, min(GRID - 1.0, child[j]));
                }
                next[i] = child;
                double cov = coveragePercent(child);
                if (cov > bestCov) { bestCov = cov; best = child; }
            }
            pop = next;
        }

        cout << "=== Wireless Sensor Network Placement (GA) ===" << endl;
        for (int s = 0; s < SENSORS; s++) {
            printf("  Sensor %d -> (%.2f, %.2f)\n", s + 1, best[2 * s], best[2 * s + 1]);
        }
        printf("Optimized Area Coverage: %.2f%%\n", bestCov);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 5 sensors, M = 100 grid cells.
 * 1. Best/Average/Worst Time Complexity: O(G * P * M * S)
 * 2. Space Complexity                  : O(P * S)
 * ============================================================================
 */
