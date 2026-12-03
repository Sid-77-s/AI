import java.util.Scanner;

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

public class P04_HospitalRobotBFSDFS {

    // Reconstructs and prints the final route from start to goal using parent[].
    public static void printRoute(int[] parent, String[] locations, int start, int goal, String algoName) {
        if (start != goal && parent[goal] == -1) {
            System.out.println(algoName + " Final Route: No route available.");
            return;
        }

        int[] route = new int[locations.length];
        int len = 0;
        int curr = goal;

        while (curr != -1) {
            route[len] = curr;
            len++;
            curr = parent[curr];
        }

        System.out.print(algoName + " Final Route: ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print(locations[route[i]]);
            if (i > 0) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }

    // Runs BFS from pharmacy to patientRoom and returns the number of nodes explored.
    public static int runBFS(int[][] graph, String[] locations, int n, int start, int goal) {
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        int[] queue = new int[n];
        int front = 0, rear = 0;

        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        visited[start] = true;
        queue[rear++] = start;

        int exploredCount = 0;
        boolean found = false;

        System.out.print("BFS Visited Locations: ");
        while (front < rear) {
            int u = queue[front++];
            exploredCount++;

            System.out.print(locations[u]);
            if (u == goal) {
                found = true;
                break;
            }
            System.out.print(" -> ");

            // Enqueue all unvisited neighboring hospital locations.
            for (int v = 0; v < n; v++) {
                if (graph[u][v] == 1 && !visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue[rear++] = v;
                }
            }
        }
        System.out.println();

        if (!found) {
            parent[goal] = -1;
        }
        printRoute(parent, locations, start, goal, "BFS");
        System.out.println("Nodes explored by BFS: " + exploredCount);
        return exploredCount;
    }

    // Recursive DFS helper; updates exploredCount[0] each time a node is visited.
    public static boolean dfsHelper(int[][] graph, String[] locations, boolean[] visited,
                                    int[] parent, int curr, int goal, int n, int[] exploredCount) {
        visited[curr] = true;
        exploredCount[0]++;

        if (exploredCount[0] > 1) {
            System.out.print(" -> ");
        }
        System.out.print(locations[curr]);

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
    public static int runDFS(int[][] graph, String[] locations, int n, int start, int goal) {
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        int[] exploredCount = { 0 };
        System.out.print("DFS Visited Locations: ");
        boolean found = dfsHelper(graph, locations, visited, parent, start, goal, n, exploredCount);
        System.out.println();

        if (!found) {
            parent[goal] = -1;
        }
        printRoute(parent, locations, start, goal, "DFS");
        System.out.println("Nodes explored by DFS: " + exploredCount[0]);
        return exploredCount[0];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter number of hospital locations: ");
        int n = sc.nextInt();

        String[] locations = new String[n];
        System.out.println("Enter location names (one word each):");
        for (int i = 0; i < n; i++) {
            locations[i] = sc.next();
        }

        int[][] graph = new int[n][n];
        System.out.println("Enter number of connections: ");
        int e = sc.nextInt();

        System.out.println("Enter each connection (locIndex1 locIndex2):");
        for (int i = 0; i < e; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            graph[u][v] = 1;
            graph[v][u] = 1;
        }

        System.out.println("Enter Pharmacy index (0 to " + (n - 1) + "): ");
        int pharmacy = sc.nextInt();
        System.out.println("Enter Patient Room index (0 to " + (n - 1) + "): ");
        int patientRoom = sc.nextInt();

        System.out.println("\n--- Hospital Delivery Robot Navigation ---");
        int bfsNodes = runBFS(graph, locations, n, pharmacy, patientRoom);
        System.out.println();
        int dfsNodes = runDFS(graph, locations, n, pharmacy, patientRoom);

        // Compare nodes explored by BFS vs DFS.
        System.out.println("\n--- Exploration Comparison ---");
        System.out.println("BFS explored " + bfsNodes + " node(s), DFS explored " + dfsNodes + " node(s).");
        if (bfsNodes < dfsNodes) {
            System.out.println("BFS explored fewer nodes for this hospital layout.");
        } else if (dfsNodes < bfsNodes) {
            System.out.println("DFS explored fewer nodes for this hospital layout.");
        } else {
            System.out.println("Both BFS and DFS explored the same number of nodes.");
        }

        sc.close();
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
