/*
 * ============================================================================
 * AI Practical 51: Manufacturing Job Scheduling using ACO
 * ============================================================================
 * Problem Statement:
 *   5 machines and 10 production jobs. Find an efficient sequence of jobs
 *   to minimize total completion time (makespan) using ACO.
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


    const int JOBS = 10, MACHINES = 5, ANTS = 12, ITERS = 35;
    vector<vector<int>> proc = {
        { 3, 2, 4, 2, 3 }, { 2, 4, 3, 5, 2 }, { 4, 3, 2, 3, 4 }, { 5, 2, 4, 3, 2 }, { 2, 3, 5, 2, 4 },
        { 3, 5, 2, 4, 3 }, { 4, 2, 3, 2, 5 }, { 2, 4, 4, 3, 2 }, { 3, 3, 2, 5, 3 }, { 4, 2, 3, 4, 2 }
    };

    int makespan(vector<int>& seq) {
        vector<int> mFree(MACHINES);
        for (int jIdx = 0; jIdx < JOBS; jIdx++) {
            int j = seq[jIdx], prev = 0;
            for (int m = 0; m < MACHINES; m++) {
                int st = max(mFree[m], prev);
                int en = st + proc[j][m];
                mFree[m] = en;
                prev = en;
            }
        }
        return mFree[MACHINES - 1];
    }

    int main() {
        vector<vector<double>> pher(JOBS, vector<double>(JOBS));
        for (int i = 0; i < JOBS; i++) for (int j = 0; j < JOBS; j++) pher[i][j] = 1.0;

        vector<int> bestSeq(JOBS);
        int bestSpan = 999999;

        for (int it = 1; it <= ITERS; it++) {
            vector<vector<int>> seqs(ANTS, vector<int>(JOBS));
            vector<int> spans(ANTS);
            for (int k = 0; k < ANTS; k++) {
                vector<bool> used(JOBS);
                int curr = (rand() % (JOBS));
                seqs[k][0] = curr; used[curr] = true;
                for (int s = 1; s < JOBS; s++) {
                    double sum = 0;
                    for (int j = 0; j < JOBS; j++) if (!used[j]) sum += pher[curr][j];
                    double r = ((double)rand() / RAND_MAX) * sum, acc = 0;
                    int nxt = -1;
                    for (int j = 0; j < JOBS; j++) if (!used[j]) { acc += pher[curr][j]; if (acc >= r) { nxt = j; break; } }
                    if (nxt == -1) for (int j = 0; j < JOBS; j++) if (!used[j]) { nxt = j; break; }
                    curr = nxt; seqs[k][s] = curr; used[curr] = true;
                }
                spans[k] = makespan(seqs[k]);
                if (spans[k] < bestSpan) { bestSpan = spans[k]; bestSeq = seqs[k]; }
            }
            for (int i = 0; i < JOBS; i++) for (int j = 0; j < JOBS; j++) pher[i][j] *= 0.6;
            for (int k = 0; k < ANTS; k++) {
                double dep = 100.0 / spans[k];
                for (int s = 0; s < JOBS - 1; s++) pher[seqs[k][s]][seqs[k][s + 1]] += dep;
            }
        }

        cout << "=== Manufacturing Job Scheduling (ACO) ===" << endl;
        cout << "Optimal Job Sequence: ";
        for (int j : bestSeq) cout << "J" << (j << 1) << " ";
        cout << "\nMinimum Production Time (Makespan): " << bestSpan << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, J = 10 jobs, M = 5 machines.
 * 1. Best/Average/Worst Time Complexity: O(T * K * (J^2 + J * M))
 * 2. Space Complexity                  : O(J^2 + K * J)
 * ============================================================================
 */
