/*
 * ============================================================================
 * AI Practical 12: Technical Symposium Planning (Partial Order Planning)
 * ============================================================================
 * Problem Statement:
 *   A university is organizing a technical symposium. Tasks include:
 *     0. Venue Booking
 *     1. Speaker Confirmation
 *     2. Invitation Distribution
 *     3. Equipment Installation
 *     4. Final Event Preparation
 *   Implement Partial Order Planning (POP) to generate an execution plan.
 *
 * Step-by-Step Algorithm (Partial Order Planning - POP):
 *   1. Define the set of tasks (steps) and partial ordering constraints (u < v):
 *        - Venue Booking < Equipment Installation
 *        - Venue Booking < Invitation Distribution
 *        - Speaker Confirmation < Invitation Distribution
 *        - Equipment Installation < Final Event Preparation
 *        - Invitation Distribution < Final Event Preparation
 *   2. Notice that tasks without a direct/indirect ordering constraint (like
 *      Venue Booking and Speaker Confirmation, or Equipment Installation and
 *      Invitation Distribution) can be executed in ANY order (concurrently).
 *   3. Display the Partial Order Plan (causal/ordering links).
 *   4. Compute a valid total-order linearization using Kahn's Topological Sort
 *      (`inDegree[]` + queue) to produce a concrete execution plan.
 *
 * Sample Output:
 *   Partial Ordering Constraints: ...
 *   Valid Linearized Execution Plan:
 *   1. Venue Booking
 *   2. Speaker Confirmation
 *   3. Equipment Installation
 *   4. Invitation Distribution
 *   5. Final Event Preparation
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


    const int N = 5;

    vector<string> tasks = {
        "Venue Booking",
        "Speaker Confirmation",
        "Invitation Distribution",
        "Equipment Installation",
        "Final Event Preparation"
    };

    int main() {
        // Adjacency matrix for ordering constraints: order[u][v] = 1 means task u must precede task v.
        vector<vector<int>> order(N, vector<int>(N));

        // Partial ordering constraints (causal dependencies):
        order[0][3] = 1; // Venue Booking < Equipment Installation
        order[0][2] = 1; // Venue Booking < Invitation Distribution
        order[1][2] = 1; // Speaker Confirmation < Invitation Distribution
        order[3][4] = 1; // Equipment Installation < Final Event Preparation
        order[2][4] = 1; // Invitation Distribution < Final Event Preparation

        cout << "=== Technical Symposium - Partial Order Planning (POP) ===" << endl;
        cout << "Ordering Constraints (u < v):" << endl;
        for (int u = 0; u < N; u++) {
            for (int v = 0; v < N; v++) {
                if (order[u][v] == 1) {
                    cout << "  " << tasks[u] << "  -->  " << tasks[v] << endl;
                }
            }
        }

        // Compute in-degree (number of prerequisites) for each task.
        vector<int> inDegree(N);
        for (int u = 0; u < N; u++) {
            for (int v = 0; v < N; v++) {
                if (order[u][v] == 1) {
                    inDegree[v]++;
                }
            }
        }

        // Use a simple array queue for topological linearization of the partial order.
        vector<int> queue(N);
        int front = 0, rear = 0;

        for (int i = 0; i < N; i++) {
            if (inDegree[i] == 0) {
                queue[rear++] = i;
            }
        }

        vector<int> plan(N);
        int count = 0;

        while (front < rear) {
            int u = queue[front++];
            plan[count++] = u;

            // Reduce in-degree of all tasks that depend on `u`.
            for (int v = 0; v < N; v++) {
                if (order[u][v] == 1) {
                    inDegree[v]--;
                    if (inDegree[v] == 0) {
                        queue[rear++] = v;
                    }
                }
            }
        }

        cout << "\nGenerated Linearized Execution Plan:" << endl;
        if (count != N) {
            cout << "Cycle detected in ordering constraints! No valid plan." << endl;
        } else {
            for (int i = 0; i < count; i++) {
                cout << (i << 1) << ". " << tasks[plan[i]] << endl;
            }
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of tasks (here V = 5) and E be the number of ordering
 * constraints.
 *
 * 1. Best-case Time Complexity: O(V^2) (constant O(1) for fixed 5 tasks)
 *    Explanation: Checking the V x V ordering matrix and computing in-degrees
 *    takes O(V^2) time.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Topological linearization processes V tasks and scans V
 *    columns per task in the adjacency matrix, taking O(V^2) time.
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: Regardless of the constraint density, scanning the V x V
 *    matrix takes O(V^2) time (or O(V + E) with an adjacency list).
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The ordering constraint matrix `order[V][V]` takes O(V^2)
 *    space, and `inDegree[]`, `queue[]`, and `plan[]` take O(V) space.
 * ============================================================================
 */
