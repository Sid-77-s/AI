/*
 * ============================================================================
 * AI Practical 31: Network Routing Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 routers interconnected with link transmission costs. Find a low-cost
 *   valid path from source router (0) to destination router (9) using GA.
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


    const int ROUTERS = 10;
    const int SRC = 0, DEST = 9;
    const int POP_SIZE = 35, GENERATIONS = 60;
    // Adjacency cost matrix (0 means no direct link).
    vector<vector<int>> cost = {
        { 0, 4, 3, 0, 0, 0, 0, 0, 0, 0 },
        { 4, 0, 2, 5, 0, 0, 0, 0, 0, 0 },
        { 3, 2, 0, 3, 6, 0, 0, 0, 0, 0 },
        { 0, 5, 3, 0, 2, 4, 0, 0, 0, 0 },
        { 0, 0, 6, 2, 0, 3, 5, 0, 0, 0 },
        { 0, 0, 0, 4, 3, 0, 2, 6, 0, 0 },
        { 0, 0, 0, 0, 5, 2, 0, 3, 4, 0 },
        { 0, 0, 0, 0, 0, 6, 3, 0, 2, 4 },
        { 0, 0, 0, 0, 0, 0, 4, 2, 0, 3 },
        { 0, 0, 0, 0, 0, 0, 0, 4, 3, 0 }
    };

    // Generates a random valid path from SRC to DEST using random walk without cycles.
    vector<int> randomValidPath() {
        vector<int> path(ROUTERS);
        vector<bool> visited(ROUTERS);
        int len = 0;
        int curr = SRC;
        path[len++] = curr;
        visited[curr] = true;

        while (curr != DEST && len < ROUTERS) {
            vector<int> nbrs(ROUTERS);
            int cnt = 0;
            for (int v = 0; v < ROUTERS; v++) {
                if (cost[curr][v] > 0 && !visited[v]) nbrs[cnt++] = v;
            }
            if (cnt == 0) return randomValidPath(); // Restart if dead end
            curr = nbrs[(rand() % (cnt))];
            path[len++] = curr;
            visited[curr] = true;
        }
        vector<int> res(len);
        for (int i = 0; i < len; i++) res[i] = path[i];
        return res;
    }

    int pathCost(vector<int>& path) {
        if (path[(int)path.size() - 1] != DEST) return 999999;
        int total = 0;
        for (int i = 0; i < (int)path.size() - 1; i++) {
            int w = cost[path[i]][path[i + 1]];
            if (w == 0) return 999999;
            total += w;
        }
        return total;
    }

    int main() {
        vector<vector<int>> pop(POP_SIZE);
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomValidPath();

        vector<int> best = pop[0];
        int bestCost = pathCost(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            vector<vector<int>> next(POP_SIZE);
            next[0] = best;
            for (int i = 1; i < POP_SIZE; i++) {
                vector<int> cand = randomValidPath(); // Explore new valid connected routes
                int a = (rand() % (POP_SIZE));
                vector<int> parent = (pathCost(pop[a]) < pathCost(cand)) ? pop[a] : cand;
                next[i] = parent;
                int c = pathCost(next[i]);
                if (c < bestCost) { bestCost = c; best = next[i]; }
            }
            pop = next;
        }

        cout << "=== Network Routing Optimization (Genetic Algorithm) ===" << endl;
        cout << "Optimal Route: ";
        for (int i = 0; i < (int)best.size(); i++) {
            cout << "R" << best[i];
            if (i < (int)best.size() - 1) cout << " -> ";
        }
        cout << "\nMinimum Routing Cost: " << bestCost << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, V = 10 routers.
 * 1. Best/Average/Worst Time Complexity: O(G * P * V^2)
 * 2. Space Complexity                  : O(P * V + V^2)
 * ============================================================================
 */
