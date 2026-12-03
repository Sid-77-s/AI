/*
 * ============================================================================
 * AI Practical 24: Employee-Task Assignment using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   An IT company has 8 employees and 8 software development tasks. Assign
 *   exactly one task to each employee to maximize total productivity.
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


    const int N = 8;
    const int POP_SIZE = 30;
    const int GENERATIONS = 80;
    // Compatibility/productivity score: score[emp][task]
    vector<vector<int>> score = {
        { 9, 4, 6, 3, 7, 5, 8, 2 },
        { 5, 8, 4, 7, 6, 9, 3, 5 },
        { 6, 5, 9, 4, 8, 3, 7, 6 },
        { 4, 7, 5, 9, 3, 6, 8, 4 },
        { 8, 3, 7, 5, 9, 4, 6, 7 },
        { 3, 9, 6, 8, 4, 7, 5, 8 },
        { 7, 6, 8, 4, 5, 8, 9, 3 },
        { 5, 4, 3, 6, 7, 5, 4, 9 }
    };

    int fitness(vector<int>& chrom) {
        int total = 0;
        for (int emp = 0; emp < N; emp++) total += score[emp][chrom[emp]];
        return total;
    }

    vector<int> randomPerm() {
        vector<int> p(N);
        for (int i = 0; i < N; i++) p[i] = i;
        for (int i = N - 1; i > 0; i--) {
            int j = (rand() % (i + 1));
            int t = p[i]; p[i] = p[j]; p[j] = t;
        }
        return p;
    }

    vector<int> orderCrossover(vector<int>& p1, vector<int>& p2) {
        vector<int> child(N);
        vector<bool> used(N);
        int s = (rand() % (N)), e = (rand() % (N));
        if (s > e) { int t = s; s = e; e = t; }
        for (int i = s; i <= e; i++) { child[i] = p1[i]; used[p1[i]] = true; }
        int idx = 0;
        for (int i = 0; i < N; i++) {
            if (!used[p2[i]]) {
                while (idx >= s && idx <= e) idx++;
                child[idx++] = p2[i];
            }
        }
        return child;
    }

    void mutate(vector<int>& c) {
        if (((double)rand() / RAND_MAX) < 0.25) {
            int a = (rand() % (N)), b = (rand() % (N));
            int t = c[a]; c[a] = c[b]; c[b] = t;
        }
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(N));
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomPerm();

        vector<int> best = pop[0];
        int bestFit = fitness(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<int> fit(POP_SIZE);
            for (int i = 0; i < POP_SIZE; i++) {
                fit[i] = fitness(pop[i]);
                if (fit[i] > bestFit) { bestFit = fit[i]; best = pop[i]; }
            }
            vector<vector<int>> next(POP_SIZE, vector<int>(N));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (fit[a] > fit[b]) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (fit[a] > fit[b]) ? pop[a] : pop[b];
                vector<int> child = orderCrossover(p1, p2);
                mutate(child);
                next[i] = child;
            }
            pop = next;
        }

        cout << "=== Employee-Task Assignment (Genetic Algorithm) ===" << endl;
        for (int emp = 0; emp < N; emp++) {
            cout << "  Employee " << (emp << 1) << " -> Task " << (best[emp] << 1)
                    << " (Score: " << score[emp][best[emp]] << ")" << endl;
        }
        cout << "Maximum Total Productivity Score: " << bestFit << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 8 employees/tasks.
 * 1. Best-case Time Complexity   : O(G * P * N)
 * 2. Average-case Time Complexity: O(G * P * N)
 * 3. Worst-case Time Complexity  : O(G * P * N)
 * 4. Space Complexity            : O(P * N)
 * ============================================================================
 */
