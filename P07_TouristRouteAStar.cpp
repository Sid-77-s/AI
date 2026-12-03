/*
 * ============================================================================
 * AI Practical 7: Tourist Route Recommendation System using A* Search
 * ============================================================================
 * Problem Statement:
 *   A tourist wants to visit a destination in a city from their hotel. The
 *   city contains multiple tourist locations connected by roads with different
 *   distances, along with heuristic estimates to the destination.
 *   Develop a route recommendation system using A* Search and show Open and
 *   Closed lists after each iteration.
 *
 * Step-by-Step Algorithm (A* Search):
 *   1. Model tourist locations as graph nodes `0..n-1` with road distances
 *      `graph[u][v]` and heuristic values `h[i]` to the destination.
 *   2. Place `hotel` (start) into the Open List with `g = 0` and `f = h[hotel]`.
 *   3. In each iteration, pick `u` with minimum `f[u]` from Open List, move it
 *      to Closed List, and relax all unclosed neighbors `v`.
 *   4. Print Open List and Closed List after each iteration.
 *   5. When destination is reached, reconstruct and display the recommended route.
 *
 * Sample Input:
 *   Enter number of tourist locations: 5
 *   Enter location names: Hotel Museum Fort LakeView Palace
 *   Enter heuristic distance to destination for each location:
 *   12 8 5 4 0
 *   Enter number of connecting roads: 6
 *   0 1 4
 *   0 2 7
 *   1 3 5
 *   2 3 2
 *   2 4 6
 *   3 4 3
 *   Enter Hotel index: 0
 *   Enter Destination index: 4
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

    void printLists(vector<bool>& inOpen, vector<bool>& inClosed, vector<int>& f,
                                  vector<string>& places, int n, int iter) {
        cout << "Iteration " << iter << ":" << endl;
        cout << "  Open List   : ";
        bool anyOpen = false;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                cout << places[i] << "(f=" << f[i] << ") ";
                anyOpen = true;
            }
        }
        if (!anyOpen) cout << "Empty";
        cout << endl;

        cout << "  Closed List : ";
        bool anyClosed = false;
        for (int i = 0; i < n; i++) {
            if (inClosed[i]) {
                cout << places[i] << " ";
                anyClosed = true;
            }
        }
        if (!anyClosed) cout << "Empty";
        cout << endl;
    }

    void recommendRouteAStar(vector<vector<int>>& graph, vector<int>& h, vector<string>& places,
                                           int n, int hotel, int destination) {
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

        g[hotel] = 0;
        f[hotel] = h[hotel];
        inOpen[hotel] = true;

        int iter = 0;
        bool found = false;

        while (true) {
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

            if (u == destination) {
                printLists(inOpen, inClosed, f, places, n, iter);
                found = true;
                break;
            }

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

            printLists(inOpen, inClosed, f, places, n, iter);
        }

        if (!found) {
            cout << "\nNo route found from " << places[hotel] << " to " << places[destination] << "." << endl;
            return;
        }

        vector<int> path(n);
        int len = 0;
        int curr = destination;
        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        cout << "\nRecommended Tourist Route (A*): ";
        for (int i = len - 1; i >= 0; i--) {
            cout << places[path[i]];
            if (i > 0) cout << " -> ";
        }
        cout << "\nTotal Route Distance: " << g[destination] << endl;
    }

    int main() {
        cout << "Enter number of tourist locations: " << endl;
        int n; cin >> n;

        vector<string> places(n);
        cout << "Enter location names (one word each):" << endl;
        for (int i = 0; i < n; i++) {
            cin >> places[i];
        }

        vector<int> h(n);
        cout << "Enter heuristic distance to destination for each location:" << endl;
        for (int i = 0; i < n; i++) {
            cin >> h[i];
        }

        vector<vector<int>> graph(n, vector<int>(n));
        cout << "Enter number of connecting roads: " << endl;
        int e; cin >> e;

        cout << "Enter each road (u v distance):" << endl;
        for (int i = 0; i < e; i++) {
            int u; cin >> u;
            int v; cin >> v;
            int d; cin >> d;
            graph[u][v] = d;
            graph[v][u] = d;
        }

        cout << "Enter Hotel index (0 to " << (n - 1) << "): " << endl;
        int hotel; cin >> hotel;
        cout << "Enter Destination index (0 to " << (n - 1) << "): " << endl;
        int destination; cin >> destination;

        cout << "\n--- Tourist Route Recommendation (A* Search) ---" << endl;
        recommendRouteAStar(graph, h, places, n, hotel, destination);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of tourist locations and E be the number of roads.
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: If the hotel is the destination, A* stops in 1 iteration.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Selecting the minimum `f(n)` node and relaxing neighbors in
 *    an adjacency matrix each take O(V) per iteration.
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: Up to V iterations of O(V) work are performed, giving O(V^2).
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The adjacency matrix uses O(V^2) space, and the tracking
 *    arrays (`g`, `f`, `parent`, `inOpen`, `inClosed`) use O(V) space.
 * ============================================================================
 */
