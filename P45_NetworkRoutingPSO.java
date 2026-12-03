import java.util.Random;

/*
 * ============================================================================
 * AI Practical 45: Computer Network Routing using PSO
 * ============================================================================
 * Problem Statement:
 *   10 routers interconnected with link transmission costs and delays.
 *   Find an efficient valid path from Router 0 to Router 9 using PSO.
 * ============================================================================
 */

public class P45_NetworkRoutingPSO {

    static final int ROUTERS = 10, SRC = 0, DEST = 9, SWARM = 25, ITERS = 50;
    static Random rand = new Random(45);

    static int[][] cost = {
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
    static int[] decodePath(double[] priority, int[] outCost) {
        boolean[] vis = new boolean[ROUTERS];
        int[] path = new int[ROUTERS];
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
        int[] res = new int[len];
        for (int i = 0; i < len; i++) res[i] = path[i];
        return res;
    }

    public static void main(String[] args) {
        double[][] pos = new double[SWARM][ROUTERS];
        double[][] vel = new double[SWARM][ROUTERS];
        double[][] pBest = new double[SWARM][ROUTERS];
        int[] pBestVal = new int[SWARM];
        double[] gBest = new double[ROUTERS];
        int gBestVal = 999999;
        int[] tmpCost = new int[1];

        for (int i = 0; i < SWARM; i++) {
            for (int r = 0; r < ROUTERS; r++) {
                pos[i][r] = rand.nextDouble() * 10.0;
                vel[i][r] = (rand.nextDouble() - 0.5);
                pBest[i][r] = pos[i][r];
            }
            decodePath(pos[i], tmpCost);
            pBestVal[i] = tmpCost[0];
            if (pBestVal[i] < gBestVal) { gBestVal = pBestVal[i]; gBest = pBest[i].clone(); }
        }

        for (int it = 1; it <= ITERS; it++) {
            for (int i = 0; i < SWARM; i++) {
                for (int r = 0; r < ROUTERS; r++) {
                    vel[i][r] = 0.7 * vel[i][r] + 1.5 * rand.nextDouble() * (pBest[i][r] - pos[i][r])
                            + 1.5 * rand.nextDouble() * (gBest[r] - pos[i][r]);
                    pos[i][r] += vel[i][r];
                }
                decodePath(pos[i], tmpCost);
                if (tmpCost[0] < pBestVal[i]) { pBestVal[i] = tmpCost[0]; pBest[i] = pos[i].clone(); }
                if (tmpCost[0] < gBestVal) { gBestVal = tmpCost[0]; gBest = pos[i].clone(); }
            }
        }

        int[] bestPath = decodePath(gBest, tmpCost);
        System.out.println("=== Network Routing Optimization (PSO) ===");
        System.out.print("Optimal Path: ");
        for (int i = 0; i < bestPath.length; i++) {
            System.out.print("R" + bestPath[i] + (i < bestPath.length - 1 ? " -> " : ""));
        }
        System.out.println("\nMinimum Routing Cost: " + gBestVal);
    }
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
