import java.util.Scanner;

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

public class P07_TouristRouteAStar {

    static final int INF = 999999;

    public static void printLists(boolean[] inOpen, boolean[] inClosed, int[] f,
                                  String[] places, int n, int iter) {
        System.out.println("Iteration " + iter + ":");
        System.out.print("  Open List   : ");
        boolean anyOpen = false;
        for (int i = 0; i < n; i++) {
            if (inOpen[i]) {
                System.out.print(places[i] + "(f=" + f[i] + ") ");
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

    public static void recommendRouteAStar(int[][] graph, int[] h, String[] places,
                                           int n, int hotel, int destination) {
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

        g[hotel] = 0;
        f[hotel] = h[hotel];
        inOpen[hotel] = true;

        int iter = 0;
        boolean found = false;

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

        System.out.print("\nRecommended Tourist Route (A*): ");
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

        System.out.println("\n--- Tourist Route Recommendation (A* Search) ---");
        recommendRouteAStar(graph, h, places, n, hotel, destination);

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
