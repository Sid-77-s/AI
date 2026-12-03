/*
 * ============================================================================
 * AI Practical 58: Examination Timetable Optimization using ACO
 * ============================================================================
 * Problem Statement:
 *   Schedule 8 subjects across 6 time slots while minimizing conflicts for
 *   subjects having common enrolled students using ACO.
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


    const int SUBJECTS = 8, SLOTS = 6, ANTS = 15, ITERS = 40;
    vector<vector<int>> conflicts = {
        {0,1}, {0,2}, {1,3}, {2,4}, {3,5}, {4,6}, {5,7}, {6,7}, {1,4}, {2,5}
    };

    int countConflicts(vector<int>& tt) {
        int c = 0;
        for (vector<int>& p : conflicts) if (tt[p[0]] == tt[p[1]]) c++;
        return c;
    }

    int main() {
        vector<vector<double>> pher(SUBJECTS, vector<double>(SLOTS));
        for (int s = 0; s < SUBJECTS; s++) for (int sl = 0; sl < SLOTS; sl++) pher[s][sl] = 1.0;

        vector<int> best(SUBJECTS);
        int bestConf = 999999;

        for (int it = 1; it <= ITERS && bestConf > 0; it++) {
            vector<vector<int>> sols(ANTS, vector<int>(SUBJECTS));
            vector<int> confs(ANTS);

            for (int k = 0; k < ANTS; k++) {
                for (int s = 0; s < SUBJECTS; s++) {
                    double sum = 0;
                    for (int sl = 0; sl < SLOTS; sl++) sum += pher[s][sl];
                    double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                    int chosen = 0;
                    for (int sl = 0; sl < SLOTS; sl++) {
                        acc += pher[s][sl];
                        if (acc >= r) { chosen = sl; break; }
                    }
                    sols[k][s] = chosen;
                }
                confs[k] = countConflicts(sols[k]);
                if (confs[k] < bestConf) { bestConf = confs[k]; best = sols[k]; }
            }
            for (int s = 0; s < SUBJECTS; s++) for (int sl = 0; sl < SLOTS; sl++) pher[s][sl] *= 0.6;
            for (int k = 0; k < ANTS; k++) {
                double dep = 10.0 / (1.0 + confs[k]);
                for (int s = 0; s < SUBJECTS; s++) pher[s][sols[k][s]] += dep;
            }
        }

        cout << "=== Examination Timetable Optimization (ACO) ===" << endl;
        for (int s = 0; s < SUBJECTS; s++) {
            cout << "  Subject " << (s << 1) << " -> Time Slot " << (best[s] << 1) << endl;
        }
        cout << "Total Conflicts: " << bestConf << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, S = 8 subjects, L = 6 slots, C = conflict pairs.
 * 1. Best-case Time Complexity   : O(K * (S * L + C)) (if 0 conflicts in Iter 1)
 * 2. Average/Worst Time Complexity: O(T * K * (S * L + C))
 * 3. Space Complexity            : O(S * L + K * S)
 * ============================================================================
 */
