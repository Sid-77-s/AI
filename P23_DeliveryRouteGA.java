import java.util.Random;

/*
 * ============================================================================
 * AI Practical 23: Delivery Route Optimization using Genetic Algorithm (TSP)
 * ============================================================================
 * Problem Statement:
 *   A logistics company delivers packages to 10 customer locations from a
 *   central warehouse (0) and returns to the warehouse. Minimize total distance.
 *   - Chromosome: Permutation of customer locations 1..10.
 *   - Operators : Tournament Selection, Order Crossover (OX), Swap Mutation.
 * ============================================================================
 */

public class P23_DeliveryRouteGA {

    static final int NUM_CUSTOMERS = 10;
    static final int POP_SIZE = 40;
    static final int GENERATIONS = 100;
    static final double MUTATION_RATE = 0.2;
    static Random rand = new Random(42);

    static double[][] dist = new double[NUM_CUSTOMERS + 1][NUM_CUSTOMERS + 1];

    // Initializes coordinates for warehouse (0) and 10 customers (1..10) and builds distance matrix.
    static void initDistances() {
        double[] x = { 50, 10, 25, 40, 80, 90, 70, 30, 15, 60, 85 };
        double[] y = { 50, 20, 80, 15, 75, 30, 10, 45, 60, 90, 55 };
        for (int i = 0; i <= NUM_CUSTOMERS; i++) {
            for (int j = 0; j <= NUM_CUSTOMERS; j++) {
                dist[i][j] = Math.hypot(x[i] - x[j], y[i] - y[j]);
            }
        }
    }

    // Computes total round-trip distance: Warehouse(0) -> route -> Warehouse(0).
    static double routeDistance(int[] route) {
        double total = dist[0][route[0]];
        for (int i = 0; i < NUM_CUSTOMERS - 1; i++) {
            total += dist[route[i]][route[i + 1]];
        }
        total += dist[route[NUM_CUSTOMERS - 1]][0];
        return total;
    }

    // Creates a random permutation of customers 1..10.
    static int[] randomRoute() {
        int[] r = new int[NUM_CUSTOMERS];
        for (int i = 0; i < NUM_CUSTOMERS; i++) r[i] = i + 1;
        for (int i = NUM_CUSTOMERS - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int tmp = r[i]; r[i] = r[j]; r[j] = tmp;
        }
        return r;
    }

    // Order Crossover (OX) preserving permutation validity.
    static int[] orderCrossover(int[] p1, int[] p2) {
        int[] child = new int[NUM_CUSTOMERS];
        boolean[] used = new boolean[NUM_CUSTOMERS + 1];
        int start = rand.nextInt(NUM_CUSTOMERS);
        int end = rand.nextInt(NUM_CUSTOMERS);
        if (start > end) { int t = start; start = end; end = t; }

        for (int i = start; i <= end; i++) {
            child[i] = p1[i];
            used[p1[i]] = true;
        }
        int idx = 0;
        for (int i = 0; i < NUM_CUSTOMERS; i++) {
            if (!used[p2[i]]) {
                while (idx >= start && idx <= end) idx++;
                child[idx++] = p2[i];
            }
        }
        return child;
    }

    // Swap mutation exchanges two random customer positions.
    static void mutate(int[] route) {
        if (rand.nextDouble() < MUTATION_RATE) {
            int a = rand.nextInt(NUM_CUSTOMERS);
            int b = rand.nextInt(NUM_CUSTOMERS);
            int tmp = route[a]; route[a] = route[b]; route[b] = tmp;
        }
    }

    static int[] tournamentSelect(int[][] pop, double[] fit) {
        int a = rand.nextInt(POP_SIZE);
        int b = rand.nextInt(POP_SIZE);
        return (fit[a] > fit[b]) ? pop[a] : pop[b];
    }

    public static void main(String[] args) {
        initDistances();
        int[][] pop = new int[POP_SIZE][NUM_CUSTOMERS];
        double[] fit = new double[POP_SIZE];
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomRoute();

        int[] bestRoute = pop[0].clone();
        double bestDist = routeDistance(bestRoute);

        System.out.println("=== Delivery Route Optimization (Genetic Algorithm) ===");
        for (int gen = 1; gen <= GENERATIONS; gen++) {
            for (int i = 0; i < POP_SIZE; i++) {
                double d = routeDistance(pop[i]);
                fit[i] = 1.0 / d;
                if (d < bestDist) {
                    bestDist = d;
                    bestRoute = pop[i].clone();
                }
            }
            if (gen == 1 || gen % 25 == 0) {
                System.out.printf("Generation %3d -> Best Distance: %.2f%n", gen, bestDist);
            }

            int[][] nextPop = new int[POP_SIZE][NUM_CUSTOMERS];
            nextPop[0] = bestRoute.clone(); // Elitism
            for (int i = 1; i < POP_SIZE; i++) {
                int[] p1 = tournamentSelect(pop, fit);
                int[] p2 = tournamentSelect(pop, fit);
                int[] child = orderCrossover(p1, p2);
                mutate(child);
                nextPop[i] = child;
            }
            pop = nextPop;
        }

        System.out.print("\nOptimal Route: Warehouse(0)");
        for (int c : bestRoute) System.out.print(" -> " + c);
        System.out.printf(" -> Warehouse(0)%nMinimum Total Distance: %.2f%n", bestDist);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = number of customers (10).
 * 1. Best-case Time Complexity   : O(G * P * N)
 * 2. Average-case Time Complexity: O(G * P * N)
 * 3. Worst-case Time Complexity  : O(G * P * N)
 *    Explanation: Each generation evaluates P routes of length N and performs
 *    Order Crossover and mutation in O(N) per individual.
 * 4. Space Complexity            : O(P * N)
 *    Explanation: Storing the population of P chromosomes of length N plus
 *    distance matrix O(N^2).
 * ============================================================================
 */
