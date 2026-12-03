/*
 * ============================================================================
 * AI Practical 1: Emergency Ambulance Dispatch using A* Search
 * ============================================================================
 * Problem Statement:
 *   A city road network is represented as a weighted, undirected graph G = (V, E),
 *   where vertices represent intersections with 2D GPS coordinates (xi, yi) and
 *   edges represent roads with travel times w(u, v) in minutes.
 *   An ambulance stationed at node S must reach an accident site at node G as
 *   quickly as possible. Implement A* Search and show Open and Closed lists
 *   after each iteration.
 *
 * Step-by-Step Algorithm (A* Search):
 *   1. For each intersection `i`, compute heuristic `h[i]` = Euclidean distance
 *      between `(x[i], y[i])` and `(x[G], y[G])`.
 *   2. Maintain:
 *        - `g[i]`: best known travel time from S to `i` (init `INF`, `g[S] = 0`).
 *        - `f[i] = g[i] + h[i]`: estimated total cost through `i`.
 *        - `inOpen[i]`: true if node `i` is in the Open List.
 *        - `inClosed[i]`: true if node `i` is in the Closed List.
 *        - `parent[i]`: previous intersection on the optimal path.
 *   3. Add start node S to Open List.
 *   4. In each iteration while Open List is not empty:
 *        a. Pick node `u` from Open List with the minimum `f[u]`.
 *        b. Move `u` from Open List to Closed List.
 *        c. Print Open List and Closed List after this iteration.
 *        d. If `u == G`, reconstruct and print the optimal path and total time.
 *        e. For each neighbor `v` of `u` (with road travel time `w(u, v) > 0`):
 *             - Skip if `v` is already in Closed List.
 *             - Compute `tentativeG = g[u] + w(u, v)`.
 *             - If `v` is not in Open List or `tentativeG < g[v]`:
 *                 `parent[v] = u`, `g[v] = tentativeG`, `f[v] = g[v] + h[v]`,
 *                 and add `v` to Open List.
 *
 * Sample Input:
 *   Enter number of intersections: 5
 *   Enter GPS coordinates (x y) for each intersection (0 to 4):
 *   0 0
 *   2 1
 *   1 3
 *   4 2
 *   5 4
 *   Enter number of roads: 6
 *   Enter each road (u v travelTime):
 *   0 1 3
 *   0 2 4
 *   1 3 4
 *   2 3 3
 *   1 4 9
 *   3 4 3
 *   Enter Ambulance start node (S): 0
 *   Enter Accident site node (G): 4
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


    const double INF = 1e9;

    // Prints the current contents of the Open List and Closed List.
    void printLists(vector<bool>& inOpen, vector<bool>& inClosed, vector<double>& f, int n, int iter) {
        cout << "Iteration " << iter << ":" << endl;
        cout << "  Open List   : ";
        bool anyOpen = false;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                cout << i << "(f=" << to_string(f[i]) << ") ";
                anyOpen = true;
            }
        }
        if (!anyOpen) cout << "Empty";
        cout << endl;

        cout << "  Closed List : ";
        bool anyClosed = false;
        for (int i = 0; i < n; i++) {
            if (inClosed[i]) {
                cout << i << " ";
                anyClosed = true;
            }
        }
        if (!anyClosed) cout << "Empty";
        cout << endl;
    }

    // Runs A* Search from start node S to accident site G.
    void aStarDispatch(vector<vector<double>>& graph, vector<double>& x, vector<double>& y, int n, int start, int goal) {
        vector<double> g(n);
        vector<double> h(n);
        vector<double> f(n);
        vector<int> parent(n);
        vector<bool> inOpen(n);
        vector<bool> inClosed(n);

        // Step 1: Compute Euclidean distance heuristic h[i] to goal for every intersection.
        for (int i = 0; i < n; i++) {
            double dx = x[i] - x[goal];
            double dy = y[i] - y[goal];
            h[i] = sqrt(dx * dx + dy * dy);
            g[i] = INF;
            f[i] = INF;
            parent[i] = -1;
        }

        // Step 2: Initialize start node S in Open List.
        g[start] = 0;
        f[start] = h[start];
        inOpen[start] = true;

        int iteration = 0;
        bool found = false;

        // Step 3: Main A* loop.
        while (true) {
            // Find the node `u` in Open List with the smallest f[u].
            int u = -1;
            double minF = INF;
            for (int i = 0; i < n; i++) {
                if (inOpen[i] && f[i] < minF) {
                    minF = f[i];
                    u = i;
                }
            }

            // If Open List is empty, no path exists.
            if (u == -1) {
                break;
            }

            // Move `u` from Open List to Closed List.
            inOpen[u] = false;
            inClosed[u] = true;
            iteration++;

            // If accident site G is reached, print final lists and stop.
            if (u == goal) {
                printLists(inOpen, inClosed, f, n, iteration);
                found = true;
                break;
            }

            // Relax all neighboring intersections of `u`.
            for (int v = 0; v < n; v++) {
                if (graph[u][v] > 0 && !inClosed[v]) {
                    double tentativeG = g[u] + graph[u][v];
                    if (!inOpen[v] || tentativeG < g[v]) {
                        parent[v] = u;
                        g[v] = tentativeG;
                        f[v] = g[v] + h[v];
                        inOpen[v] = true;
                    }
                }
            }

            // Display Open and Closed Lists after this iteration.
            printLists(inOpen, inClosed, f, n, iteration);
        }

        // Step 4: Display optimal ambulance route and total travel time.
        if (!found) {
            cout << "\nNo route found from intersection " << start << " to " << goal << "." << endl;
            return;
        }

        vector<int> path(n);
        int len = 0;
        int curr = goal;
        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        cout << "\nOptimal Ambulance Route: ";
        for (int i = len - 1; i >= 0; i--) {
            cout << path[i];
            if (i > 0) cout << " -> ";
        }
        cout << "\nTotal Travel Time: " << g[goal] << " minutes" << endl;
    }

    int main() {
        cout << "Enter number of intersections (V): " << endl;
        int n; cin >> n;

        vector<double> x(n);
        vector<double> y(n);
        cout << "Enter GPS coordinates (x y) for each intersection (0 to " << (n - 1) << "):" << endl;
        for (int i = 0; i < n; i++) {
            cin >> x[i];
            cin >> y[i];
        }

        vector<vector<double>> graph(n, vector<double>(n));
        cout << "Enter number of roads (E): " << endl;
        int e; cin >> e;

        cout << "Enter each road (u v travelTimeInMinutes):" << endl;
        for (int i = 0; i < e; i++) {
            int u; cin >> u;
            int v; cin >> v;
            double w; cin >> w;
            graph[u][v] = w;
            graph[v][u] = w;
        }

        cout << "Enter Ambulance start node (S): " << endl;
        int start; cin >> start;
        cout << "Enter Accident site node (G): " << endl;
        int goal; cin >> goal;

        cout << "\n--- A* Emergency Ambulance Dispatch ---" << endl;
        aStarDispatch(graph, x, y, n, start, goal);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of intersections and E be the number of roads.
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: If the start node S is the accident site G (or the heuristic
 *    guides directly to G in 1 step), only O(V) scan operations are performed.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Using an array-based Open List and adjacency matrix, each
 *    iteration scans V nodes to pick the minimum `f(n)` and V neighbors to
 *    relax edges, taking O(V^2) time.
 *
 * 3. Worst-case Time Complexity: O(V^2) (or O(b^d) in implicit state spaces)
 *    Explanation: In the worst case, all V intersections are expanded once,
 *    requiring V iterations of O(V) scans each, giving O(V^2) time.
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The V x V weighted adjacency matrix takes O(V^2) space, and
 *    the `g[]`, `h[]`, `f[]`, `parent[]`, `inOpen[]`, `inClosed[]` arrays
 *    take O(V) space.
 * ============================================================================
 */
