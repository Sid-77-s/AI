/*
 * ============================================================================
 * AI Practical 6: Smart City Navigation System using A* Search
 * ============================================================================
 * Problem Statement:
 *   A smart city navigation system must find the optimal route between a
 *   source location and a destination. Roads connect locations with specific
 *   travel distances, and estimated straight-line distances h(n) from each
 *   location to the destination are given.
 *   Implement A* Search and show Open and Closed lists after each iteration.
 *
 * Step-by-Step Algorithm (A* Search):
 *   1. Read locations, road distances `graph[u][v]`, and straight-line
 *      heuristic estimates `h[i]` to the destination.
 *   2. Initialize `g[start] = 0`, `f[start] = h[start]`, and place `start`
 *      in the Open List.
 *   3. Repeat until Open List is empty:
 *        a. Select node `u` in Open List with the lowest `f[u] = g[u] + h[u]`.
 *        b. Move `u` to Closed List.
 *        c. If `u == destination`, print lists and reconstruct optimal route.
 *        d. For each neighbor `v` not in Closed List, compute `newG = g[u] + graph[u][v]`.
 *           If `v` is not in Open List or `newG < g[v]`, update `g[v]`, `f[v]`,
 *           `parent[v] = u`, and add `v` to Open List.
 *        e. Print Open List and Closed List after each iteration.
 *
 * Sample Input:
 *   Enter number of locations: 5
 *   Enter location names: Home Mall Station Park Airport
 *   Enter straight-line heuristic distance to destination for each location:
 *   10 7 4 3 0
 *   Enter number of roads: 6
 *   0 1 3
 *   0 2 6
 *   1 3 4
 *   2 3 2
 *   2 4 5
 *   3 4 3
 *   Enter source index: 0
 *   Enter destination index: 4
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


    const int INF = 999999;

    // Displays Open and Closed Lists after each iteration.
    void printOpenClosed(vector<bool>& inOpen, vector<bool>& inClosed, vector<int>& f,
                                       vector<string>& names, int n, int iter) {
        cout << "Iteration " << iter << ":" << endl;
        cout << "  Open List   : ";
        bool emptyOpen = true;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                cout << names[i] << "(f=" << f[i] << ") ";
                emptyOpen = false;
            }
        }
        if (emptyOpen) cout << "Empty";
        cout << endl;

        cout << "  Closed List : ";
        bool emptyClosed = true;
        for (int i = 0; i < n; i++) {
            if (inClosed[i]) {
                cout << names[i] << " ";
                emptyClosed = false;
            }
        }
        if (emptyClosed) cout << "Empty";
        cout << endl;
    }

    void runAStar(vector<vector<int>>& graph, vector<int>& h, vector<string>& names, int n, int start, int goal) {
        vector<int> g(n);
        vector<int> f(n);
        vector<int> parent(n);
        vector<bool> inOpen(n);
        vector<bool> inClosed(n);

        for (int i = 0; i < n; i++) {
            g[i] = INF;
            f[i] = INF;
            parent[i] = -1;
        }

        g[start] = 0;
        f[start] = h[start];
        inOpen[start] = true;

        int iter = 0;
        bool reached = false;

        while (true) {
            // Select node `u` in Open List with smallest f[u].
            int u = -1;
            int minF = INF;
            for (int i = 0; i < n; i++) {
                if (inOpen[i] && f[i] < minF) {
                    minF = f[i];
                    u = i;
                }
            }

            if (u == -1) break;

            inOpen[u] = false;
            inClosed[u] = true;
            iter++;

            if (u == goal) {
                printOpenClosed(inOpen, inClosed, f, names, n, iter);
                reached = true;
                break;
            }

            // Expand neighbors of u.
            for (int v = 0; v < n; v++) {
                if (graph[u][v] > 0 && !inClosed[v]) {
                    int newG = g[u] + graph[u][v];
                    if (!inOpen[v] || newG < g[v]) {
                        parent[v] = u;
                        g[v] = newG;
                        f[v] = g[v] + h[v];
                        inOpen[v] = true;
                    }
                }
            }

            printOpenClosed(inOpen, inClosed, f, names, n, iter);
        }

        if (!reached) {
            cout << "\nNo route exists from " << names[start] << " to " << names[goal] << "." << endl;
            return;
        }

        // Reconstruct optimal route.
        vector<int> path(n);
        int len = 0;
        int curr = goal;
        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        cout << "\nOptimal Smart City Route: ";
        for (int i = len - 1; i >= 0; i--) {
            cout << names[path[i]];
            if (i > 0) cout << " -> ";
        }
        cout << "\nTotal Distance: " << g[goal] << endl;
    }

    int main() {
        cout << "Enter number of city locations: " << endl;
        int n; cin >> n;

        vector<string> names(n);
        cout << "Enter location names (one word each):" << endl;
        for (int i = 0; i < n; i++) {
            cin >> names[i];
        }

        vector<int> h(n);
        cout << "Enter straight-line heuristic distance to destination for each location:" << endl;
        for (int i = 0; i < n; i++) {
            cin >> h[i];
        }

        vector<vector<int>> graph(n, vector<int>(n));
        cout << "Enter number of roads: " << endl;
        int e; cin >> e;

        cout << "Enter each road (u v distance):" << endl;
        for (int i = 0; i < e; i++) {
            int u; cin >> u;
            int v; cin >> v;
            int d; cin >> d;
            graph[u][v] = d;
            graph[v][u] = d;
        }

        cout << "Enter source location index (0 to " << (n - 1) << "): " << endl;
        int start; cin >> start;
        cout << "Enter destination location index (0 to " << (n - 1) << "): " << endl;
        int goal; cin >> goal;

        cout << "\n--- Smart City Navigation (A* Search) ---" << endl;
        runAStar(graph, h, names, n, start, goal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of city locations and E be the number of roads.
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: If source equals destination, A* terminates on iteration 1
 *    after scanning O(V) entries.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Finding the minimum `f(n)` node in the Open List takes O(V)
 *    per iteration, and relaxing neighbors in the adjacency matrix takes O(V).
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: At most V nodes are expanded, each doing O(V) work, giving O(V^2).
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: Adjacency matrix takes O(V^2) space; Open/Closed, g, h, f,
 *    and parent arrays take O(V) space.
 * ============================================================================
 */
