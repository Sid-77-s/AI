/*
 * ============================================================================
 * AI Practical 43: Neural Network Hyperparameter Optimization using PSO
 * ============================================================================
 * Problem Statement:
 *   Optimize learning rate, hidden neurons, batch size, and hidden layers
 *   using PSO to maximize neural network validation accuracy.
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


    const int DIM = 4, SWARM = 20, ITERS = 40;
    vector<double> minB = { 0.0005, 16, 16, 1 };
    vector<double> maxB = { 0.05,   256, 128, 5 };

    double accuracy(vector<double>& p) {
        double lr = p[0];
        int neurons = (int) llround(p[1]);
        int batch = (int) llround(p[2]);
        int layers = (int) llround(p[3]);

        double score = 96.0
                - abs(lr - 0.002) * 150.0
                - abs(neurons - 128) * 0.04
                - abs(batch - 32) * 0.05
                - abs(layers - 3) * 1.5;
        return max(50.0, min(99.0, score));
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(DIM));
        vector<vector<double>> vel(SWARM, vector<double>(DIM));
        vector<vector<double>> pBest(SWARM, vector<double>(DIM));
        vector<double> pBestVal(SWARM);
        vector<double> gBest(DIM);
        double gBestVal = -1;

        for (int i = 0; i < SWARM; i++) {
            for (int d = 0; d < DIM; d++) {
                pos[i][d] = minB[d] + ((double)rand() / RAND_MAX) * (maxB[d] - minB[d]);
                vel[i][d] = 0;
                pBest[i][d] = pos[i][d];
            }
            pBestVal[i] = accuracy(pos[i]);
            if (pBestVal[i] > gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }
        printf("Initial Best Accuracy: %.2f%%\n", gBestVal);

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int d = 0; d < DIM; d++) {
                    vel[i][d] = 0.7 * vel[i][d] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][d] - pos[i][d])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[d] - pos[i][d]);
                    pos[i][d] = max(minB[d], min(maxB[d], pos[i][d] + vel[i][d]));
                }
                double val = accuracy(pos[i]);
                if (val > pBestVal[i]) { pBestVal[i] = val; pBest[i] = pos[i]; }
                if (val > gBestVal) { gBestVal = val; gBest = pos[i]; }
            }
        }

        cout << "=== Neural Network Hyperparameter Optimization (PSO) ===" << endl;
        printf("  Learning Rate : %.5f\n", gBest[0]);
        cout << "  Hidden Neurons: " << llround(gBest[1]) << endl;
        cout << "  Batch Size    : " << llround(gBest[2]) << endl;
        cout << "  Hidden Layers : " << llround(gBest[3]) << endl;
        printf("Optimized Validation Accuracy: %.2f%%\n", gBestVal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, D = 4 hyperparameters.
 * 1. Best/Average/Worst Time Complexity: O(T * S * D)
 * 2. Space Complexity                  : O(S * D)
 * ============================================================================
 */
