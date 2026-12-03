import java.util.Scanner;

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

public class P06_SmartCityAStar {

    static final int INF = 999999;

    // Displays Open and Closed Lists after each iteration.
    public static void printOpenClosed(boolean[] inOpen, boolean[] inClosed, int[] f,
                                       String[] names, int n, int iter) {
        System.out.println("Iteration " + iter + ":");
        System.out.print("  Open List   : ");
        boolean emptyOpen = true;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                System.out.print(names[i] + "(f=" + f[i] + ") ");
                emptyOpen = false;
            }
        }
        if (emptyOpen) System.out.print("Empty");
        System.out.println();

        System.out.print("  Closed List : ");
        boolean emptyClosed = true;
        for (int i = 0; i < n; i++) {
            if (inClosed[i]) {
                System.out.print(names[i] + " ");
                emptyClosed = false;
            }
        }
        if (emptyClosed) System.out.print("Empty");
        System.out.println();
    }

    public static void runAStar(int[][] graph, int[] h, String[] names, int n, int start, int goal) {
        int[] g = new int[n];
        int[] f = new int[n];
        int[] parent = new int[n];
        boolean[] inOpen = new boolean[n];
        boolean[] inClosed = new boolean[n];

        for (int i = 0; i < n; i++) {
            g[i] = INF;
            f[i] = INF;
            parent[i] = -1;
        }

        g[start] = 0;
        f[start] = h[start];
        inOpen[start] = true;

        int iter = 0;
        boolean reached = false;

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
            System.out.println("\nNo route exists from " + names[start] + " to " + names[goal] + ".");
            return;
        }

        // Reconstruct optimal route.
        int[] path = new int[n];
        int len = 0;
        int curr = goal;
        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        System.out.print("\nOptimal Smart City Route: ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print(names[path[i]]);
            if (i > 0) System.out.print(" -> ");
        }
        System.out.println("\nTotal Distance: " + g[goal]);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter number of city locations: ");
        int n = sc.nextInt();

        String[] names = new String[n];
        System.out.println("Enter location names (one word each):");
        for (int i = 0; i < n; i++) {
            names[i] = sc.next();
        }

        int[] h = new int[n];
        System.out.println("Enter straight-line heuristic distance to destination for each location:");
        for (int i = 0; i < n; i++) {
            h[i] = sc.nextInt();
        }

        int[][] graph = new int[n][n];
        System.out.println("Enter number of roads: ");
        int e = sc.nextInt();

        System.out.println("Enter each road (u v distance):");
        for (int i = 0; i < e; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int d = sc.nextInt();
            graph[u][v] = d;
            graph[v][u] = d;
        }

        System.out.println("Enter source location index (0 to " + (n - 1) + "): ");
        int start = sc.nextInt();
        System.out.println("Enter destination location index (0 to " + (n - 1) + "): ");
        int goal = sc.nextInt();

        System.out.println("\n--- Smart City Navigation (A* Search) ---");
        runAStar(graph, h, names, n, start, goal);

        sc.close();
    }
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
