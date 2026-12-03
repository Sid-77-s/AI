/*
 * ============================================================================
 * AI Practical 32: ML Feature Selection using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   A dataset has 20 features. Represent each chromosome as a binary array
 *   of length 20 (1=selected, 0=excluded). Maximize classification accuracy
 *   while minimizing the number of selected features.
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


    const int FEATURES = 20;
    const int POP_SIZE = 30, GENERATIONS = 60;
    // Simulated importance weights for 20 features (some are irrelevant/0).
    vector<double> importance = {
        8.5, 0.2, 7.0, 0.1, 9.0, 0.0, 6.5, 0.3, 8.0, 0.1,
        7.5, 0.0, 0.2, 8.8, 0.1, 6.0, 0.0, 7.2, 0.3, 0.1
    };

    double evaluateFitness(vector<int>& chrom) {
        double score = 0;
        int count = 0;
        for (int i = 0; i < FEATURES; i++) {
            if (chrom[i] == 1) {
                score += importance[i];
                count++;
            }
        }
        if (count == 0) return 0;
        // Simulated accuracy (out of 100%) minus small penalty per extra feature.
        double accuracy = min(98.0, 50.0 + score * 0.75);
        return accuracy - (0.4 * count);
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(FEATURES));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int f = 0; f < FEATURES; f++) pop[i][f] = (rand() % (2));
        }

        vector<int> best = pop[0];
        double bestFit = evaluateFitness(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(FEATURES));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (evaluateFitness(pop[a]) >= evaluateFitness(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (evaluateFitness(pop[a]) >= evaluateFitness(pop[b])) ? pop[a] : pop[b];

                int pt = (rand() % (FEATURES));
                vector<int> child(FEATURES);
                for (int f = 0; f < FEATURES; f++) {
                    child[f] = (f < pt) ? p1[f] : p2[f];
                    if (((double)rand() / RAND_MAX) < 0.08) child[f] = 1 - child[f]; // Bit-flip mutation
                }
                next[i] = child;
                double fit = evaluateFitness(child);
                if (fit > bestFit) { bestFit = fit; best = child; }
            }
            pop = next;
        }

        int selectedCount = 0;
        cout << "=== Feature Selection (Genetic Algorithm) ===" << endl;
        cout << "Selected Feature Indices: ";
        for (int f = 0; f < FEATURES; f++) {
            if (best[f] == 1) { cout << f << " "; selectedCount++; }
        }
        printf("\nSelected Features: %d / %d | Fitness Score: %.2f\n", selectedCount, FEATURES, bestFit);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, F = 20 features.
 * 1. Best/Average/Worst Time Complexity: O(G * P * F)
 * 2. Space Complexity                  : O(P * F)
 * ============================================================================
 */
