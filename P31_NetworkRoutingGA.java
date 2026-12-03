import java.util.Random;

/*
 * ============================================================================
 * AI Practical 31: Network Routing Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 routers interconnected with link transmission costs. Find a low-cost
 *   valid path from source router (0) to destination router (9) using GA.
 * ============================================================================
 */

public class P31_NetworkRoutingGA {

    static final int ROUTERS = 10;
    static final int SRC = 0, DEST = 9;
    static final int POP_SIZE = 35, GENERATIONS = 60;
    static Random rand = new Random(31);

    // Adjacency cost matrix (0 means no direct link).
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

    // Generates a random valid path from SRC to DEST using random walk without cycles.
    static int[] randomValidPath() {
        int[] path = new int[ROUTERS];
        boolean[] visited = new boolean[ROUTERS];
        int len = 0;
        int curr = SRC;
        path[len++] = curr;
        visited[curr] = true;

        while (curr != DEST && len < ROUTERS) {
            int[] nbrs = new int[ROUTERS];
            int cnt = 0;
            for (int v = 0; v < ROUTERS; v++) {
                if (cost[curr][v] > 0 && !visited[v]) nbrs[cnt++] = v;
            }
            if (cnt == 0) return randomValidPath(); // Restart if dead end
            curr = nbrs[rand.nextInt(cnt)];
            path[len++] = curr;
            visited[curr] = true;
        }
        int[] res = new int[len];
        for (int i = 0; i < len; i++) res[i] = path[i];
        return res;
    }

    static int pathCost(int[] path) {
        if (path[path.length - 1] != DEST) return 999999;
        int total = 0;
        for (int i = 0; i < path.length - 1; i++) {
            int w = cost[path[i]][path[i + 1]];
            if (w == 0) return 999999;
            total += w;
        }
        return total;
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][];
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomValidPath();

        int[] best = pop[0].clone();
        int bestCost = pathCost(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int[] cand = randomValidPath(); // Explore new valid connected routes
                int a = rand.nextInt(POP_SIZE);
                int[] parent = (pathCost(pop[a]) < pathCost(cand)) ? pop[a] : cand;
                next[i] = parent.clone();
                int c = pathCost(next[i]);
                if (c < bestCost) { bestCost = c; best = next[i].clone(); }
            }
            pop = next;
        }

        System.out.println("=== Network Routing Optimization (Genetic Algorithm) ===");
        System.out.print("Optimal Route: ");
        for (int i = 0; i < best.length; i++) {
            System.out.print("R" + best[i]);
            if (i < best.length - 1) System.out.print(" -> ");
        }
        System.out.println("\nMinimum Routing Cost: " + bestCost);
    }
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
