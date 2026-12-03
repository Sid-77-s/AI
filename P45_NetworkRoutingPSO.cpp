/*
 * ============================================================================
 * AI Practical 45: Computer Network Routing using PSO
 * ============================================================================
 * Problem Statement:
 *   10 routers interconnected with link transmission costs and delays.
 *   Find an efficient valid path from Router 0 to Router 9 using PSO.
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


    const int ROUTERS = 10, SRC = 0, DEST = 9, SWARM = 25, ITERS = 50;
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

    // Priority-based path decoding: particle priorities guide next-hop selection.
    vector<int> decodePath(vector<double>& priority, vector<int>& outCost) {
        vector<bool> vis(ROUTERS);
        vector<int> path(ROUTERS);
        int len = 0, curr = SRC, total = 0;
        path[len++] = curr;
        vis[curr] = true;

        while (curr != DEST && len < ROUTERS) {
            int bestNext = -1;
            double bestPrio = -1e9;
            for (int v = 0; v < ROUTERS; v++) {
                if (cost[curr][v] > 0 && !vis[v] && priority[v] > bestPrio) {
                    bestPrio = priority[v];
                    bestNext = v;
                }
            }
            if (bestNext == -1) { outCost[0] = 999999; return path; }
            total += cost[curr][bestNext];
            curr = bestNext;
            path[len++] = curr;
            vis[curr] = true;
        }
        outCost[0] = (curr == DEST) ? total : 999999;
        vector<int> res(len);
        for (int i = 0; i < len; i++) res[i] = path[i];
        return res;
    }

    int main() {
        vector<vector<double>> pos(SWARM, vector<double>(ROUTERS));
        vector<vector<double>> vel(SWARM, vector<double>(ROUTERS));
        vector<vector<double>> pBest(SWARM, vector<double>(ROUTERS));
        vector<int> pBestVal(SWARM);
        vector<double> gBest(ROUTERS);
        int gBestVal = 999999;
        vector<int> tmpCost(1);

        for (int i = 0; i < SWARM; i++) {
            for (int r = 0; r < ROUTERS; r++) {
                pos[i][r] = ((double)rand() / RAND_MAX) * 10.0;
                vel[i][r] = (((double)rand() / RAND_MAX) - 0.5);
                pBest[i][r] = pos[i][r];
            }
            decodePath(pos[i], tmpCost);
            pBestVal[i] = tmpCost[0];
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i]; }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int r = 0; r < ROUTERS; r++) {
                    vel[i][r] = 0.7 * vel[i][r] + 1.5 * ((double)rand() / RAND_MAX) * (pBest[i][r] - pos[i][r])
                            + 1.5 * ((double)rand() / RAND_MAX) * (gBest[r] - pos[i][r]);
                    pos[i][r] += vel[i][r];
                }
                decodePath(pos[i], tmpCost);
                if (tmpCost[0] < pBestVal[i]) { pBestVal[i] = tmpCost[0]; pBest[i] = pos[i]; }
                if (tmpCost[0] < gBestVal) { gBestVal = tmpCost[0]; gBest = pos[i]; }
            }
        }

        vector<int> bestPath = decodePath(gBest, tmpCost);
        cout << "=== Network Routing Optimization (PSO) ===" << endl;
        cout << "Optimal Path: ";
        for (int i = 0; i < (int)bestPath.size(); i++) {
            cout << "R" << bestPath[i] << (i < (int)bestPath.size() - 1 ? " -> " : "");
        }
        cout << "\nMinimum Routing Cost: " << gBestVal << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, S = swarm size, V = 10 routers.
 * 1. Best/Average/Worst Time Complexity: O(T * S * V^2)
 * 2. Space Complexity                  : O(S * V + V^2)
 * ============================================================================
 */
