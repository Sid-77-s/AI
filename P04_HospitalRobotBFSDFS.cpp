/*
 * ============================================================================
 * AI Practical 4: Hospital Medicine Delivery Robot (BFS & DFS)
 * ============================================================================
 * Problem Statement:
 *   A delivery robot operates inside a hospital and must transport medicines
 *   from the pharmacy to a patient's room. The hospital consists of
 *   interconnected locations (wards, corridors, lifts, reception, etc.).
 *
 * Requirements:
 *   - Model hospital locations as graph nodes.
 *   - Implement BFS and DFS.
 *   - Display the visited locations and final route.
 *   - Compare the number of nodes explored by both algorithms.
 *
 * Step-by-Step Algorithm:
 *   1. Represent hospital locations as nodes `0 to n-1` with names and an
 *      undirected adjacency matrix `graph[n][n]`.
 *   2. Run BFS from `pharmacy` to `patientRoom`:
 *        - Use a queue, `visited[]`, and `parent[]`.
 *        - Count `bfsExplored` as each node is dequeued and checked.
 *        - Print visited locations and reconstruct the final route.
 *   3. Run DFS from `pharmacy` to `patientRoom`:
 *        - Use recursion with `visited[]` and `parent[]`.
 *        - Count `dfsExplored` as each node is visited.
 *        - Print visited locations and reconstruct the final route.
 *   4. Compare `bfsExplored` and `dfsExplored`.
 *
 * Sample Input:
 *   Enter number of hospital locations: 6
 *   Enter location names: Pharmacy Reception Corridor1 Lift WardA PatientRoom
 *   Enter number of connections: 6
 *   0 1
 *   0 2
 *   1 3
 *   2 4
 *   3 5
 *   4 5
 *   Enter Pharmacy index: 0
 *   Enter Patient Room index: 5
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


    // Reconstructs and prints the final route from start to goal using parent[].
    void printRoute(vector<int>& parent, vector<string>& locations, int start, int goal, string algoName) {
        if (start != goal && parent[goal] == -1) {
            cout << algoName << " Final Route: No route available." << endl;
            return;
        }

        vector<int> route((int)locations.size());
        int len = 0;
        int curr = goal;

        while (curr != -1) {
            route[len] = curr;
            len++;
            curr = parent[curr];
        }

        cout << algoName << " Final Route: ";
        for (int i = len - 1; i >= 0; i--) {
            cout << locations[route[i]];
            if (i > 0) {
                cout << " -> ";
            }
        }
        cout << endl;
    }

    // Runs BFS from pharmacy to patientRoom and returns the number of nodes explored.
    int runBFS(vector<vector<int>>& graph, vector<string>& locations, int n, int start, int goal) {
        vector<bool> visited(n);
        vector<int> parent(n);
        vector<int> queue(n);
        int front = 0, rear = 0;

        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        visited[start] = true;
        queue[rear++] = start;

        int exploredCount = 0;
        bool found = false;

        cout << "BFS Visited Locations: ";
        while (front < rear) {
            int u = queue[front++];
            exploredCount++;

            cout << locations[u];
            if (u == goal) {
                found = true;
                break;
            }
            cout << " -> ";

            // Enqueue all unvisited neighboring hospital locations.
            for (int v = 0; v < n; v++) {
                if (graph[u][v] == 1 && !visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue[rear++] = v;
                }
            }
        }
        cout << endl;

        if (!found) {
            parent[goal] = -1;
        }
        printRoute(parent, locations, start, goal, "BFS");
        cout << "Nodes explored by BFS: " << exploredCount << endl;
        return exploredCount;
    }

    // Recursive DFS helper; updates exploredCount[0] each time a node is visited.
    bool dfsHelper(vector<vector<int>>& graph, vector<string>& locations, vector<bool>& visited,
                                    vector<int>& parent, int curr, int goal, int n, vector<int>& exploredCount) {
        visited[curr] = true;
        exploredCount[0]++;

        if (exploredCount[0] > 1) {
            cout << " -> ";
        }
        cout << locations[curr];

        if (curr == goal) {
            return true;
        }

        for (int v = 0; v < n; v++) {
            if (graph[curr][v] == 1 && !visited[v]) {
                parent[v] = curr;
                if (dfsHelper(graph, locations, visited, parent, v, goal, n, exploredCount)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Runs DFS from pharmacy to patientRoom and returns the number of nodes explored.
    int runDFS(vector<vector<int>>& graph, vector<string>& locations, int n, int start, int goal) {
        vector<bool> visited(n);
        vector<int> parent(n);
        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        vector<int> exploredCount = { 0 };
        cout << "DFS Visited Locations: ";
        bool found = dfsHelper(graph, locations, visited, parent, start, goal, n, exploredCount);
        cout << endl;

        if (!found) {
            parent[goal] = -1;
        }
        printRoute(parent, locations, start, goal, "DFS");
        cout << "Nodes explored by DFS: " << exploredCount[0] << endl;
        return exploredCount[0];
    }

    int main() {
        cout << "Enter number of hospital locations: " << endl;
        int n; cin >> n;

        vector<string> locations(n);
        cout << "Enter location names (one word each):" << endl;
        for (int i = 0; i < n; i++) {
            cin >> locations[i];
        }

        vector<vector<int>> graph(n, vector<int>(n));
        cout << "Enter number of connections: " << endl;
        int e; cin >> e;

        cout << "Enter each connection (locIndex1 locIndex2):" << endl;
        for (int i = 0; i < e; i++) {
            int u; cin >> u;
            int v; cin >> v;
            graph[u][v] = 1;
            graph[v][u] = 1;
        }

        cout << "Enter Pharmacy index (0 to " << (n - 1) << "): " << endl;
        int pharmacy; cin >> pharmacy;
        cout << "Enter Patient Room index (0 to " << (n - 1) << "): " << endl;
        int patientRoom; cin >> patientRoom;

        cout << "\n--- Hospital Delivery Robot Navigation ---" << endl;
        int bfsNodes = runBFS(graph, locations, n, pharmacy, patientRoom);
        cout << endl;
        int dfsNodes = runDFS(graph, locations, n, pharmacy, patientRoom);

        // Compare nodes explored by BFS vs DFS.
        cout << "\n--- Exploration Comparison ---" << endl;
        cout << "BFS explored " << bfsNodes << " node(s), DFS explored " << dfsNodes << " node(s)." << endl;
        if (bfsNodes < dfsNodes) {
            cout << "BFS explored fewer nodes for this hospital layout." << endl;
        } else if (dfsNodes < bfsNodes) {
            cout << "DFS explored fewer nodes for this hospital layout." << endl;
        } else {
            cout << "Both BFS and DFS explored the same number of nodes." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of hospital locations and E be the number of connections.
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: If the patient's room is at or directly connected to the
 *    pharmacy, the search terminates after inspecting O(V) matrix entries.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: With an adjacency matrix representation, each explored node
 *    scans a row of size V, leading to O(V^2) time.
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: In the worst case, all V locations are explored before
 *    reaching the patient's room (or confirming no path exists), taking O(V^2).
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The V x V adjacency matrix takes O(V^2) space, while the
 *    `visited`, `parent`, `queue`, and recursion stack take O(V) space.
 * ============================================================================
 */
