/*
 * ============================================================================
 * AI Practical 33: Neural Network Hyperparameter Optimization using GA
 * ============================================================================
 * Problem Statement:
 *   Optimize neural network hyperparameters: learning rate, hidden layers,
 *   neurons per layer, and batch size using a Genetic Algorithm.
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


    const int POP_SIZE = 20, GENERATIONS = 40;
    vector<double> lrChoices = { 0.0005, 0.001, 0.005, 0.01, 0.05 };
    vector<int> layerChoices = { 1, 2, 3, 4 };
    vector<int> neuronChoices = { 32, 64, 128, 256 };
    vector<int> batchChoices = { 16, 32, 64, 128 };

    // Simulated validation accuracy function for a hyperparameter tuple.
    double validationAccuracy(vector<int>& hp) {
        double lr = lrChoices[hp[0]];
        int layers = layerChoices[hp[1]];
        int neurons = neuronChoices[hp[2]];
        int batch = batchChoices[hp[3]];

        double acc = 82.0;
        if (lr == 0.001 || lr == 0.005) acc += 6.5;
        if (layers == 2 || layers == 3) acc += 4.0;
        if (neurons == 64 || neurons == 128) acc += 3.5;
        if (batch == 32 || batch == 64) acc += 2.0;
        return acc;
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(4));
        for (int i = 0; i < POP_SIZE; i++) {
            pop[i][0] = (rand() % ((int)lrChoices.size()));
            pop[i][1] = (rand() % ((int)layerChoices.size()));
            pop[i][2] = (rand() % ((int)neuronChoices.size()));
            pop[i][3] = (rand() % ((int)batchChoices.size()));
        }

        vector<int> best = pop[0];
        double bestAcc = validationAccuracy(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(4));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (validationAccuracy(pop[a]) >= validationAccuracy(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (validationAccuracy(pop[a]) >= validationAccuracy(pop[b])) ? pop[a] : pop[b];

                vector<int> child(4);
                for (int k = 0; k < 4; k++) child[k] = (rand() % 2 == 0) ? p1[k] : p2[k];
                if (((double)rand() / RAND_MAX) < 0.25) {
                    int idx = (rand() % (4));
                    if (idx == 0) child[0] = (rand() % ((int)lrChoices.size()));
                    if (idx == 1) child[1] = (rand() % ((int)layerChoices.size()));
                    if (idx == 2) child[2] = (rand() % ((int)neuronChoices.size()));
                    if (idx == 3) child[3] = (rand() % ((int)batchChoices.size()));
                }
                next[i] = child;
                double acc = validationAccuracy(child);
                if (acc > bestAcc) { bestAcc = acc; best = child; }
            }
            pop = next;
        }

        cout << "=== Neural Network Hyperparameter Optimization (GA) ===" << endl;
        cout << "  Learning Rate : " << lrChoices[best[0]] << endl;
        cout << "  Hidden Layers : " << layerChoices[best[1]] << endl;
        cout << "  Neurons/Layer : " << neuronChoices[best[2]] << endl;
        cout << "  Batch Size    : " << batchChoices[best[3]] << endl;
        printf("Best Validation Accuracy: %.2f%%\n", bestAcc);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, H = 4 hyperparameters.
 * 1. Best/Average/Worst Time Complexity: O(G * P * H)
 * 2. Space Complexity                  : O(P * H)
 * ============================================================================
 */
