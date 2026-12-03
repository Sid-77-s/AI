/*
 * ============================================================================
 * AI Practical 16: Hospital Employee Shift Scheduling using CSP
 * ============================================================================
 * Problem Statement:
 *   A hospital needs to assign employees to Morning, Afternoon, and Night
 *   shifts for a particular day. Each employee has availability constraints,
 *   and every shift requires a minimum number of employees.
 *
 * CSP Formulation:
 *   - Variables: Employees `0..5` (6 employees).
 *   - Domains  : Shifts { 0: Morning, 1: Afternoon, 2: Night }.
 *   - Constraints:
 *       1. Each employee can only be assigned to a shift they are available for.
 *       2. Minimum staffing per shift: Morning >= 2, Afternoon >= 2, Night >= 1.
 *
 * Sample Output:
 *   Valid Employee Shift Schedule:
 *   Employee 1 -> Morning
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


    const int NUM_EMPLOYEES = 6;
    const int NUM_SHIFTS = 3;

    vector<string> shiftNames = { "Morning", "Afternoon", "Night" };

    // Availability matrix: available[emp][shift] = true if employee can work that shift.
    vector<vector<bool>> available = {
        { true,  true,  false }, // Emp 1: Morning, Afternoon
        { true,  false, true  }, // Emp 2: Morning, Night
        { false, true,  true  }, // Emp 3: Afternoon, Night
        { true,  true,  true  }, // Emp 4: All shifts
        { false, true,  false }, // Emp 5: Afternoon only
        { true,  false, true  }  // Emp 6: Morning, Night
    };

    // Minimum required employees for { Morning, Afternoon, Night }.
    vector<int> minRequired = { 2, 2, 1 };

    // Checks if final shift counts satisfy minimum staffing requirements.
    bool meetsMinimumStaffing(vector<int>& assignedShift) {
        vector<int> counts(NUM_SHIFTS);
        for (int e = 0; e < NUM_EMPLOYEES; e++) {
            counts[assignedShift[e]]++;
        }
        for (int s = 0; s < NUM_SHIFTS; s++) {
            if (counts[s] < minRequired[s]) {
                return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for employee shift assignment.
    bool solveShiftCSP(int empIdx, vector<int>& assignedShift) {
        if (empIdx == NUM_EMPLOYEES) {
            return meetsMinimumStaffing(assignedShift);
        }

        // Try each shift in domain {0, 1, 2}.
        for (int s = 0; s < NUM_SHIFTS; s++) {
            // Constraint 1: Employee must be available for shift s.
            if (available[empIdx][s]) {
                assignedShift[empIdx] = s;
                if (solveShiftCSP(empIdx + 1, assignedShift)) {
                    return true;
                }
                assignedShift[empIdx] = -1; // Backtrack
            }
        }
        return false;
    }

    int main() {
        vector<int> assignedShift(NUM_EMPLOYEES);
        for (int i = 0; i < NUM_EMPLOYEES; i++) {
            assignedShift[i] = -1;
        }

        cout << "=== Hospital Employee Shift Scheduling (CSP) ===" << endl;
        if (solveShiftCSP(0, assignedShift)) {
            cout << "Valid Shift Schedule Generated:" << endl;
            vector<int> counts(NUM_SHIFTS);
            for (int e = 0; e < NUM_EMPLOYEES; e++) {
                int s = assignedShift[e];
                counts[s]++;
                cout << "  Employee " << (e << 1) << " -> " << shiftNames[s] << endl;
            }
            cout << "\nStaffing Summary:" << endl;
            for (int s = 0; s < NUM_SHIFTS; s++) {
                cout << "  " << shiftNames[s] << ": " << counts[s]
                        << " employee(s) (Min required: " << minRequired[s] << ")" << endl;
            }
        } else {
            cout << "No valid shift schedule satisfies all constraints." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let E = number of employees (6) and S = number of shifts (3).
 *
 * 1. Best-case Time Complexity: O(E * S) (constant O(1) for fixed E=6, S=3)
 *    Explanation: If the first available shift choices satisfy minimum staffing
 *    immediately, only one root-to-leaf path is explored.
 *
 * 2. Average-case Time Complexity: O(S^E) (pruned by availability matrix)
 *    Explanation: Unavailable shifts are skipped immediately without recursing.
 *
 * 3. Worst-case Time Complexity: O(E * S^E)
 *    Explanation: In the worst case, all valid availability combinations are
 *    checked against `meetsMinimumStaffing` (which takes O(E) time).
 *
 * 4. Space Complexity: O(E) (plus O(E * S) for the availability table)
 *    Explanation: `assignedShift[]` and recursion stack depth are O(E).
 * ============================================================================
 */
