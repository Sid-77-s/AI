import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 5: Municipal Water Supply Network Connectivity (DFS & BFS)
 * ============================================================================
 * Problem Statement:
 *   A municipal water supply network consists of several interconnected
 *   junctions. The municipality wants to determine whether water can reach
 *   a particular residential area from the main water reservoir.
 *
 * Requirements:
 *   - Represent junctions and pipelines as a graph.
 *   - Check whether a path exists.
 *   - Display the path and visited junctions.
 *   - Identify unreachable junctions.
 *
 * Step-by-Step Algorithm:
 *   1. Model junctions `0 to n-1` and pipelines as an adjacency matrix `graph[n][n]`.
 *   2. Run DFS starting from `reservoir`:
 *        - Record visited junctions and `parent[]` pointers.
 *        - Check if `target` junction was reached.
 *        - Print the DFS path (if reachable) and all visited junctions.
 *   3. Run BFS starting from `reservoir`:
 *        - Explore all reachable junctions using a queue.
 *        - Print BFS visited junctions and path to `target` (if reachable).
 *   4. Scan `visited[]` after full traversal: any junction with `visited[i] == false`
 *      is unreachable from the main water reservoir.
 *
 * Sample Input:
 *   Enter number of junctions: 6
 *   Enter junction names: Reservoir J1 J2 ResidentialArea J4 J5
 *   Enter number of pipelines: 4
 *   0 1
 *   1 2
 *   2 3
 *   4 5
 *   Enter Reservoir index: 0
 *   Enter Target Residential Junction index: 3
 * ============================================================================
 */

public class P05_WaterSupplyBFSDFS {

    // Prints the water flow path from reservoir to target using parent[].
    public static void printPath(int[] parent, String[] junctions, int start, int target, String algo) {
        if (start != target && parent[target] == -1) {
            System.out.println(algo + ": Water CANNOT reach " + junctions[target] + " from " + junctions[start] + ".");
            return;
        }

        int[] path = new int[junctions.length];
        int len = 0;
        int curr = target;

        while (curr != -1) {
            path[len++] = curr;
            curr = parent[curr];
        }

        System.out.println(algo + ": Water CAN reach " + junctions[target] + " from " + junctions[start] + ".");
        System.out.print(algo + " Path: ");
        for (int i = len - 1; i >= 0; i--) {
            System.out.print(junctions[path[i]]);
            if (i > 0) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }

    // Recursive DFS that visits all junctions reachable from `curr` (full component traversal).
    public static void dfsTraverse(int[][] graph, String[] junctions, boolean[] visited,
                                   int[] parent, int curr, int n, boolean[] isFirst) {
        visited[curr] = true;

        if (!isFirst[0]) {
            System.out.print(" -> ");
        }
        System.out.print(junctions[curr]);
        isFirst[0] = false;

        for (int v = 0; v < n; v++) {
            if (graph[curr][v] == 1 && !visited[v]) {
                parent[v] = curr;
                dfsTraverse(graph, junctions, visited, parent, v, n, isFirst);
            }
        }
    }

    // Runs DFS from reservoir to check connectivity and display visited junctions.
    public static void runDFS(int[][] graph, String[] junctions, int n, int reservoir, int target) {
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        boolean[] isFirst = { true };
        System.out.print("DFS Visited Junctions: ");
        dfsTraverse(graph, junctions, visited, parent, reservoir, n, isFirst);
        System.out.println();

        printPath(parent, junctions, reservoir, target, "DFS");
    }

    // Runs BFS from reservoir across all reachable junctions and identifies unreachable ones.
    public static void runBFS(int[][] graph, String[] junctions, int n, int reservoir, int target) {
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        int[] queue = new int[n];
        int front = 0, rear = 0;

        for (int i = 0; i < n; i++) {
            parent[i] = -1;
        }

        visited[reservoir] = true;
        queue[rear++] = reservoir;

        System.out.print("BFS Visited Junctions: ");
        boolean first = true;

        // Traverse the entire connected component reachable from the reservoir.
        while (front < rear) {
            int u = queue[front++];

            if (!first) {
                System.out.print(" -> ");
            }
            System.out.print(junctions[u]);
            first = false;

            for (int v = 0; v < n; v++) {
                if (graph[u][v] == 1 && !visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue[rear++] = v;
                }
            }
        }
        System.out.println();

        printPath(parent, junctions, reservoir, target, "BFS");

        // Identify all junctions that were never visited from the reservoir.
        System.out.print("Unreachable Junctions from " + junctions[reservoir] + ": ");
        boolean anyUnreachable = false;
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                System.out.print(junctions[i] + " ");
                anyUnreachable = true;
            }
        }
        if (!anyUnreachable) {
            System.out.print("None (all junctions are reachable)");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter number of junctions: ");
        int n = sc.nextInt();

        String[] junctions = new String[n];
        System.out.println("Enter junction names (one word each):");
        for (int i = 0; i < n; i++) {
            junctions[i] = sc.next();
        }

        int[][] graph = new int[n][n];
        System.out.println("Enter number of pipelines: ");
        int e = sc.nextInt();

        System.out.println("Enter each pipeline connection (junctionIndex1 junctionIndex2):");
        for (int i = 0; i < e; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            graph[u][v] = 1;
            graph[v][u] = 1;
        }

        System.out.println("Enter Reservoir index (0 to " + (n - 1) + "): ");
        int reservoir = sc.nextInt();
        System.out.println("Enter Target Residential Junction index (0 to " + (n - 1) + "): ");
        int target = sc.nextInt();

        System.out.println("\n--- Municipal Water Supply Analysis ---");
        runDFS(graph, junctions, n, reservoir, target);
        System.out.println();
        runBFS(graph, junctions, n, reservoir, target);

        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let V be the number of junctions and E be the number of pipelines.
 *
 * 1. Best-case Time Complexity: O(V^2)
 *    Explanation: To identify all unreachable junctions, both DFS and BFS
 *    traverse the entire reachable component from the reservoir, scanning rows
 *    of the V x V adjacency matrix in O(V^2) time.
 *
 * 2. Average-case Time Complexity: O(V^2)
 *    Explanation: Each reachable junction checks all V columns in its matrix
 *    row, taking O(V^2) time overall (or O(V + E) with an adjacency list).
 *
 * 3. Worst-case Time Complexity: O(V^2)
 *    Explanation: When all V junctions are connected, all V rows of length V
 *    are scanned, giving O(V^2) time.
 *
 * 4. Space Complexity: O(V^2)
 *    Explanation: The V x V adjacency matrix takes O(V^2) space, and the
 *    `visited[]`, `parent[]`, `queue[]`, and DFS recursion stack take O(V).
 * ============================================================================
 */
