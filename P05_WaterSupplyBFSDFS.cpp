/*
 * ============================================================================
 * AI Practical 5: Municipal Water Supply Network Connectivity (DFS & BFS)
 * ============================================================================
 * Problem Statement:
 *   A municipal water supply network consists of several interconnected
 *   junctions. The municipality wants to determine whether water can reach
 *   a particular residential area from the main water reservoir.
 *
 * Requirements:
 *   - Represent junctions and pipelines as a graph.
 *   - Check whether a path exists.
 *   - Display the path and visited junctions.
 *   - Identify unreachable junctions.
 *
 * Step-by-Step Algorithm:
 *   1. Model junctions `0 to n-1` and pipelines as an adjacency matrix `graph[n][n]`.
 *   2. Run DFS starting from `reservoir`:
 *        - Record visited junctions and `parent[]` pointers.
 *        - Check if `target` junction was reached.
 *        - Print the DFS path (if reachable) and all visited junctions.
 *   3. Run BFS starting from `reservoir`:
 *        - Explore all reachable junctions using a queue.
 *        - Print BFS visited junctions and path to `target` (if reachable).
 *   4. Scan `visited[]` after full traversal: any junction with `visited[i] == false`
 *      is unreachable from the main water reservoir.
 *
 * Sample Input:
 *   Enter number of junctions: 6
 *   Enter junction names: Reservoir J1 J2 ResidentialArea J4 J5
 *   Enter number of pipelines: 4
 *   0 1
 *   1 2
 *   2 3
 *   4 5
 *   Enter Reservoir index: 0
 *   Enter Target Residential Junction index: 3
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


    // Prints the water flow path from reservoir to target using parent[].
    void printPath(vector<int>& parent, vector<string>& junctions, int start, int target, string algo) {
        if (start != target && parent[target] == -1) {
            cout << algo << ": Water CANNOT reach " << junctions[target] << " from " << junctions[start] << "." << endl;
            return;
        }

        vector<int> path((int)junctions.size());
        int len = 0;
        int curr = target;

        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        cout << algo << ": Water CAN reach " << junctions[target] << " from " << junctions[start] << "." << endl;
        cout << algo << " Path: ";
        for (int i = len - 1; i >= 0; i--) {
            cout << junctions[path[i]];
            if (i > 0) {
                cout << " -> ";
            }
        }
        cout << endl;
    }

    // Recursive DFS that visits all junctions reachable from `curr` (full component traversal).
    void dfsTraverse(vector<vector<int>>& graph, vector<string>& junctions, vector<bool>& visited,
                                   vector<int>& parent, int curr, int n, vector<bool>& isFirst) {
        visited[curr] = true;

        if (!isFirst[0]) {
            cout << " -> ";
        }
        cout << junctions[curr];
        isFirst[0] = false;

        for (int v = 0; v < n; v++) {
            if (graph[curr][v] == 1 && !visited[v]) {
                parent[v] = curr;
                dfsTraverse(graph, junctions, visited, parent, v, n, isFirst);
            }
        }
    }

    // Runs DFS from reservoir to check connectivity and display visited junctions.
    void runDFS(vector<vector<int>>& graph, vector<string>& junctions, int n, int reservoir, int target) {
        vector<bool> visited(n);
        vector<int> parent(n);
        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        vector<bool> isFirst = { true };
        cout << "DFS Visited Junctions: ";
        dfsTraverse(graph, junctions, visited, parent, reservoir, n, isFirst);
        cout << endl;

        printPath(parent, junctions, reservoir, target, "DFS");
    }

    // Runs BFS from reservoir across all reachable junctions and identifies unreachable ones.
    void runBFS(vector<vector<int>>& graph, vector<string>& junctions, int n, int reservoir, int target) {
        vector<bool> visited(n);
        vector<int> parent(n);
        vector<int> queue(n);
        int front = 0, rear = 0;

        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        visited[reservoir] = true;
        queue[rear++] = reservoir;

        cout << "BFS Visited Junctions: ";
        bool first = true;

        // Traverse the entire connected component reachable from the reservoir.
        while (front < rear) {
            int u = queue[front++];

            if (!first) {
                cout << " -> ";
            }
            cout << junctions[u];
            first = false;

            for (int v = 0; v < n; v++) {
                if (graph[u][v] == 1 && !visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue[rear++] = v;
                }
            }
        }
        cout << endl;

        printPath(parent, junctions, reservoir, target, "BFS");

        // Identify all junctions that were never visited from the reservoir.
        cout << "Unreachable Junctions from " << junctions[reservoir] << ": ";
        bool anyUnreachable = false;
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                cout << junctions[i] << " ";
                anyUnreachable = true;
            }
        }
        if (!anyUnreachable) {
            cout << "None (all junctions are reachable)";
        }
        cout << endl;
    }

    int main() {
        cout << "Enter number of junctions: " << endl;
        int n; cin >> n;

        vector<string> junctions(n);
        cout << "Enter junction names (one word each):" << endl;
        for (int i = 0; i < n; i++) {
            cin >> junctions[i];
        }

        vector<vector<int>> graph(n, vector<int>(n));
        cout << "Enter number of pipelines: " << endl;
        int e; cin >> e;

        cout << "Enter each pipeline connection (junctionIndex1 junctionIndex2):" << endl;
        for (int i = 0; i < e; i++) {
            int u; cin >> u;
            int v; cin >> v;
            graph[u][v] = 1;
            graph[v][u] = 1;
        }

        cout << "Enter Reservoir index (0 to " << (n - 1) << "): " << endl;
        int reservoir; cin >> reservoir;
        cout << "Enter Target Residential Junction index (0 to " << (n - 1) << "): " << endl;
        int target; cin >> target;

        cout << "\n--- Municipal Water Supply Analysis ---" << endl;
        runDFS(graph, junctions, n, reservoir, target);
        cout << endl;
        runBFS(graph, junctions, n, reservoir, target);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of junctions and E be the number of pipelines.
 *
 * 1. Best-case Time Complexity: O(V^2)
 *    Explanation: To identify all unreachable junctions, both DFS and BFS
 *    traverse the entire reachable component from the reservoir, scanning rows
 *    of the V x V adjacency matrix in O(V^2) time.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Each reachable junction checks all V columns in its matrix
 *    row, taking O(V^2) time overall (or O(V + E) with an adjacency list).
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: When all V junctions are connected, all V rows of length V
 *    are scanned, giving O(V^2) time.
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The V x V adjacency matrix takes O(V^2) space, and the
 *    `visited[]`, `parent[]`, `queue[]`, and DFS recursion stack take O(V).
 * ============================================================================
 */
