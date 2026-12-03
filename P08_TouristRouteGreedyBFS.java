import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 8: Tourist Route Recommendation (Greedy Best-First Search)
 * ============================================================================
 * Problem Statement:
 *   A tourist wants to visit a destination in a city from their hotel. The
 *   city contains multiple tourist locations connected by roads with different
 *   distances, along with heuristic straight-line distances h(n).
 *   Develop a route recommendation system using Greedy Best-First Search.
 *
 * Step-by-Step Algorithm (Greedy Best-First Search):
 *   1. Unlike A* which uses f(n) = g(n) + h(n), Greedy Best-First Search uses
 *      ONLY the heuristic: f(n) = h(n) (always expands the node closest to goal).
 *   2. Add `hotel` (start) to Open List and set `g[hotel] = 0`.
 *   3. In each iteration while Open List is not empty:
 *        a. Pick node `u` in Open List with the minimum `h[u]`.
 *        b. Move `u` to Closed List.
 *        c. If `u == destination`, print the recommended route and total distance.
 *        d. For each neighbor `v` of `u` not in Open or Closed List:
 *             - Set `parent[v] = u`, `g[v] = g[u] + graph[u][v]`, and add `v` to Open List.
 *        e. Print Open and Closed lists after each iteration.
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

public class P08_TouristRouteGreedyBFS {

    static final int INF = 999999;

    public static void printLists(boolean[] inOpen, boolean[] inClosed, int[] h,
                                  String[] places, int n, int iter) {
        System.out.println("Iteration " + iter + ":");
        System.out.print("  Open List   : ");
        boolean anyOpen = false;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                System.out.print(places[i] + "(h=" + h[i] + ") ");
                anyOpen = true;
            }
        }
        if (!anyOpen) System.out.print("Empty");
        System.out.println();

        System.out.print("  Closed List : ");
        boolean anyClosed = false;
        for (int i = 0; i < n; i++) {
            if (inClosed[i]) {
                System.out.print(places[i] + " ");
                anyClosed = true;
            }
        }
        if (!anyClosed) System.out.print("Empty");
        System.out.println();
    }

    public static void recommendRouteGreedy(int[][] graph, int[] h, String[] places,
                                            int n, int hotel, int destination) {
        int[] g = new int[n];
        int[] parent = new int[n];
        boolean[] inOpen = new boolean[n];
        boolean[] inClosed = new boolean[n];

        for (int i = 0; i < n; i++) {
            g[i] = 0;
            parent[i] = -1;
        }

        inOpen[hotel] = true;
        int iter = 0;
        boolean found = false;

        while (true) {
            // Greedy choice: pick node `u` in Open List with smallest heuristic h[u].
            int u = -1;
            int minH = INF;
            for (int i = 0; i < n; i++) {
                if (inOpen[i] && h[i] < minH) {
                    minH = h[i];
                    u = i;
                }
            }

            if (u == -1) break;

            inOpen[u] = false;
            inClosed[u] = true;
            iter++;

            if (u == destination) {
                printLists(inOpen, inClosed, h, places, n, iter);
                found = true;
                break;
            }

            // Add unvisited neighbors of `u` to the Open List.
            for (int v = 0; v < n; v++) {
                if (graph[u][v] > 0 && !inClosed[v] && !inOpen[v]) {
                    parent[v] = u;
                    g[v] = g[u] + graph[u][v];
                    inOpen[v] = true;
                }
            }

            printLists(inOpen, inClosed, h, places, n, iter);
        }

        if (!found) {
            System.out.println("\nNo route found from " + places[hotel] + " to " + places[destination] + ".");
            return;
        }

        int[] path = new int[n];
        int len = 0;
        int curr = destination;
        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        System.out.print("\nRecommended Tourist Route (Greedy BFS): ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print(places[path[i]]);
            if (i > 0) System.out.print(" -> ");
        }
        System.out.println("\nTotal Route Distance: " + g[destination]);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter number of tourist locations: ");
        int n = sc.nextInt();

        String[] places = new String[n];
        System.out.println("Enter location names (one word each):");
        for (int i = 0; i < n; i++) {
            places[i] = sc.next();
        }

        int[] h = new int[n];
        System.out.println("Enter heuristic distance to destination for each location:");
        for (int i = 0; i < n; i++) {
            h[i] = sc.nextInt();
        }

        int[][] graph = new int[n][n];
        System.out.println("Enter number of connecting roads: ");
        int e = sc.nextInt();

        System.out.println("Enter each road (u v distance):");
        for (int i = 0; i < e; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int d = sc.nextInt();
            graph[u][v] = d;
            graph[v][u] = d;
        }

        System.out.println("Enter Hotel index (0 to " + (n - 1) + "): ");
        int hotel = sc.nextInt();
        System.out.println("Enter Destination index (0 to " + (n - 1) + "): ");
        int destination = sc.nextInt();

        System.out.println("\n--- Tourist Route Recommendation (Greedy Best-First Search) ---");
        recommendRouteGreedy(graph, h, places, n, hotel, destination);

        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of tourist locations and E be the number of roads.
 *
 * 1. Best-case Time Complexity: O(V)
 *    Explanation: If the heuristic leads directly along the shortest path to the
 *    destination, only a few nodes are expanded.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Selecting the minimum `h(n)` node from the array-based Open
 *    List takes O(V) per iteration, and scanning the adjacency matrix row
 *    takes O(V), giving O(V^2).
 *
 * 3. Worst-case Time Complexity: O(V^2) (or O(b^m) in implicit graphs)
 *    Explanation: In the worst case, a misleading heuristic causes all V nodes
 *    to be explored before reaching the destination, taking O(V^2) time.
 *    (Note: Greedy BFS is not guaranteed to find the shortest path.)
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The adjacency matrix takes O(V^2) space, and the `inOpen`,
 *    `inClosed`, `parent`, `g`, and `h` arrays take O(V) space.
 * ============================================================================
 */
