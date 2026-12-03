/*
 * ============================================================================
 * AI Practical 25: Examination Timetable Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   Schedule 10 subjects across 5 days with 3 time slots per day (15 slots).
 *   Minimize examination conflicts for subjects sharing common students.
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


    const int SUBJECTS = 10;
    const int SLOTS = 15; // 5 days x 3 slots/day
    const int POP_SIZE = 40;
    const int GENERATIONS = 100;
    // Pairs of subjects sharing common students.
    vector<vector<int>> conflicts = {
        {0,1}, {0,2}, {1,3}, {2,4}, {3,5}, {4,6}, {5,7}, {6,8}, {7,9}, {8,9}, {1,4}, {2,5}
    };

    int countConflicts(vector<int>& chrom) {
        int c = 0;
        for (vector<int>& pair : conflicts) {
            if (chrom[pair[0]] == chrom[pair[1]]) c++;
        }
        return c;
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE, vector<int>(SUBJECTS));
        for (int i = 0; i < POP_SIZE; i++) {
            for (int j = 0; j < SUBJECTS; j++) pop[i][j] = (rand() % (SLOTS));
        }

        vector<int> best = pop[0];
        int bestConf = countConflicts(best);

        for (int g = 1; g <= GENERATIONS && bestConf > 0; g++) {
            vector<vector<int>> next(POP_SIZE, vector<int>(SUBJECTS));
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                int a = (rand() % (POP_SIZE)), b = (rand() % (POP_SIZE));
                vector<int> p1 = (countConflicts(pop[a]) <= countConflicts(pop[b])) ? pop[a] : pop[b];
                a = (rand() % (POP_SIZE)); b = (rand() % (POP_SIZE));
                vector<int> p2 = (countConflicts(pop[a]) <= countConflicts(pop[b])) ? pop[a] : pop[b];

                int point = (rand() % (SUBJECTS));
                vector<int> child(SUBJECTS);
                for (int j = 0; j < SUBJECTS; j++) {
                    child[j] = (j < point) ? p1[j] : p2[j];
                    if (((double)rand() / RAND_MAX) < 0.15) child[j] = (rand() % (SLOTS));
                }
                next[i] = child;
                int c = countConflicts(child);
                if (c < bestConf) { bestConf = c; best = child; }
            }
            pop = next;
        }

        cout << "=== Examination Timetable Optimization (Genetic Algorithm) ===" << endl;
        for (int s = 0; s < SUBJECTS; s++) {
            int day = (best[s] / 3) + 1;
            int slot = (best[s] % 3) + 1;
            cout << "  Subject " << (s << 1) << " -> Day " << day << ", Slot " << slot << endl;
        }
        cout << "Total Conflicts: " << bestConf << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 10 subjects, C = conflict pairs.
 * 1. Best-case Time Complexity   : O(P * (S + C)) (if conflict-free in Gen 1)
 * 2. Average-case Time Complexity: O(G * P * (S + C))
 * 3. Worst-case Time Complexity  : O(G * P * (S + C))
 * 4. Space Complexity            : O(P * S)
 * ============================================================================
 */
