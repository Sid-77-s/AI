/*
 * ============================================================================
 * AI Practical 14: Examination Timetable Scheduling using CSP
 * ============================================================================
 * Problem Statement:
 *   Prepare an examination timetable for five subjects:
 *     0: Artificial Intelligence (AI)
 *     1: Computer Networks (CN)
 *     2: DBMS
 *     3: Operating Systems (OS)
 *     4: Machine Learning (ML)
 *   Examinations must be scheduled across 3 days with 4 time slots per day
 *   (total 12 slots). Subjects with common enrolled students cannot be
 *   scheduled in the same time slot.
 *
 * CSP Formulation:
 *   - Variables: 5 subjects (`assignedSlot[0..4]`).
 *   - Domain   : 12 slots (`Day 1 Slot 1` .. `Day 3 Slot 4`, indexed 0..11).
 *   - Constraints: If `conflict[i][j] == 1` (common students), then
 *       `assignedSlot[i] != assignedSlot[j]`.
 *
 * Sample Output:
 *   Subject               | Day   | Slot
 *   --------------------------------------
 *   Artificial Intelligence | Day 1 | Slot 1
 *   Computer Networks       | Day 1 | Slot 2
 *   ...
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


    const int NUM_SUBJECTS = 5;
    const int DAYS = 3;
    const int SLOTS_PER_DAY = 4;
    const int TOTAL_SLOTS = DAYS * SLOTS_PER_DAY;

    vector<string> subjects = {
        "Artificial Intelligence",
        "Computer Networks",
        "DBMS",
        "Operating Systems",
        "Machine Learning"
    };

    // Conflict matrix: conflict[i][j] = 1 means subjects i and j share students.
    vector<vector<int>> conflict = {
        // AI  CN  DB  OS  ML
        {  0,  1,  1,  0,  1 }, // AI shares students with CN, DBMS, ML
        {  1,  0,  0,  1,  1 }, // CN shares students with AI, OS, ML
        {  1,  0,  0,  1,  0 }, // DBMS shares students with AI, OS
        {  0,  1,  1,  0,  1 }, // OS shares students with CN, DBMS, ML
        {  1,  1,  0,  1,  0 }  // ML shares students with AI, CN, OS
    };

    // Checks if assigning `slot` to `subjectIdx` violates any common-student conflict.
    bool isConsistent(int subjectIdx, int slot, vector<int>& assignedSlot) {
        for (int prev = 0; prev < subjectIdx; prev++) {
            if (conflict[subjectIdx][prev] == 1 && assignedSlot[prev] == slot) {
                return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for examination timetabling.
    bool solveCSP(int subjectIdx, vector<int>& assignedSlot) {
        if (subjectIdx == NUM_SUBJECTS) {
            return true;
        }

        // Try each slot from 0 to 11.
        for (int slot = 0; slot < TOTAL_SLOTS; slot++) {
            if (isConsistent(subjectIdx, slot, assignedSlot)) {
                assignedSlot[subjectIdx] = slot;
                if (solveCSP(subjectIdx + 1, assignedSlot)) {
                    return true;
                }
                assignedSlot[subjectIdx] = -1; // Backtrack
            }
        }
        return false;
    }

    int main() {
        vector<int> assignedSlot(NUM_SUBJECTS);
        for (int i = 0; i < NUM_SUBJECTS; i++) {
            assignedSlot[i] = -1;
        }

        cout << "=== Examination Timetable (CSP) ===" << endl;
        if (solveCSP(0, assignedSlot)) {
            cout << "Subject\t\t\t| Day\t| Time Slot" << endl;
            cout << "----------------------------------------------------" << endl;
            for (int i = 0; i < NUM_SUBJECTS; i++) {
                int day = (assignedSlot[i] / SLOTS_PER_DAY) + 1;
                int slot = (assignedSlot[i] % SLOTS_PER_DAY) + 1;
                printf("%-23s | Day %d | Slot %d\n", subjects[i], day, slot);
            }
        } else {
            cout << "No valid examination timetable exists." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let N = number of subjects (5) and D = domain size / total slots (12).
 *
 * 1. Best-case Time Complexity: O(N^2) (constant O(1) for fixed N=5, D=12)
 *    Explanation: When the first valid slot for each subject works without
 *    backtracking, each of N subjects checks up to N previous subjects.
 *
 * 2. Average-case Time Complexity: O(D^N) (heavily pruned by constraints)
 *    Explanation: Consistency checks prune conflicting slots immediately.
 *
 * 3. Worst-case Time Complexity: O(N * D^N)
 *    Explanation: Backtracking explores at most D^N assignments, each taking
 *    O(N) for constraint checking.
 *
 * 4. Space Complexity: O(N) (plus O(N^2) for the conflict matrix)
 *    Explanation: `assignedSlot[]` and recursion stack depth are O(N).
 * ============================================================================
 */
