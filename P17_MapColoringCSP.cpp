/*
 * ============================================================================
 * AI Practical 17: Map Coloring (7 Neighboring States, 4 Colors) using CSP
 * ============================================================================
 * Problem Statement:
 *   A government wants to color a map containing seven neighboring states
 *   using four colors: Red, Green, Blue, and Yellow.
 *   No two adjacent states should have the same color.
 *   Develop and implement a CSP-based map coloring application.
 *
 * CSP Formulation:
 *   - Variables: 7 states (WA, NT, SA, Q, NSW, V, T).
 *   - Domain   : 4 colors { Red, Green, Blue, Yellow }.
 *   - Constraints: For every adjacent pair (u, v), `color[u] != color[v]`.
 *
 * Sample Output:
 *   Map Coloring Solution:
 *   State 0 (WA)  -> Red
 *   State 1 (NT)  -> Green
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


    const int NUM_STATES = 7;
    const int NUM_COLORS = 4;

    vector<string> states = { "WA", "NT", "SA", "Q", "NSW", "V", "T" };
    vector<string> colorNames = { "Red", "Green", "Blue", "Yellow" };

    // Adjacency matrix for the 7 states (Australia map model).
    vector<vector<int>> adj = {
        // WA NT SA  Q NSW V  T
        {  0, 1, 1, 0,  0, 0, 0 }, // WA
        {  1, 0, 1, 1,  0, 0, 0 }, // NT
        {  1, 1, 0, 1,  1, 1, 0 }, // SA
        {  0, 1, 1, 0,  1, 0, 0 }, // Q
        {  0, 0, 1, 1,  0, 1, 0 }, // NSW
        {  0, 0, 1, 0,  1, 0, 0 }, // V
        {  0, 0, 0, 0,  0, 0, 0 }  // T
    };

    // Checks if assigning `color` to `state` conflicts with any adjacent state.
    bool isSafe(int state, int color, vector<int>& assignedColor) {
        for (int neighbor = 0; neighbor < NUM_STATES; neighbor++) {
            if (adj[state][neighbor] == 1 && assignedColor[neighbor] == color) {
                return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for 7-state map coloring.
    bool solveMapColoring(int state, vector<int>& assignedColor) {
        if (state == NUM_STATES) {
            return true;
        }

        for (int c = 0; c < NUM_COLORS; c++) {
            if (isSafe(state, c, assignedColor)) {
                assignedColor[state] = c;
                if (solveMapColoring(state + 1, assignedColor)) {
                    return true;
                }
                assignedColor[state] = -1; // Backtrack
            }
        }
        return false;
    }

    int main() {
        vector<int> assignedColor(NUM_STATES);
        for (int i = 0; i < NUM_STATES; i++) {
            assignedColor[i] = -1;
        }

        cout << "=== 7-State Map Coloring (CSP, 4 Colors) ===" << endl;
        if (solveMapColoring(0, assignedColor)) {
            cout << "Valid Map Coloring Solution:" << endl;
            for (int i = 0; i < NUM_STATES; i++) {
                cout << "  State " << states[i] << "\t-> " << colorNames[assignedColor[i]] << endl;
            }
        } else {
            cout << "No valid 4-coloring exists." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V = number of states (7) and C = number of colors (4).
 *
 * 1. Best-case Time Complexity: O(V^2) (constant O(1) for fixed V=7, C=4)
 *    Explanation: If each state takes the first non-conflicting color without
 *    backtracking, each of V states checks V neighbors.
 *
 * 2. Average-case Time Complexity: O(C^V) (heavily pruned by adjacency checks)
 *    Explanation: Adjacent color conflicts prune invalid branches immediately.
 *
 * 3. Worst-case Time Complexity: O(V * C^V)
 *    Explanation: In the worst case, up to C^V colorings are explored, each
 *    doing O(V) neighbor checks.
 *
 * 4. Space Complexity: O(V) (plus O(V^2) for the adjacency matrix)
 *    Explanation: `assignedColor[]` and recursion stack depth are O(V).
 * ============================================================================
 */
