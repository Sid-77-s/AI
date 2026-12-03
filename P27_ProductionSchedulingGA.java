import java.util.Random;

/*
 * ============================================================================
 * AI Practical 27: Production Scheduling (Makespan) using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   A manufacturing company produces 5 products using 3 machines. Minimize
 *   the total production time (makespan) using a Genetic Algorithm.
 * ============================================================================
 */

public class P27_ProductionSchedulingGA {

    static final int PRODUCTS = 5;
    static final int MACHINES = 3;
    static final int POP_SIZE = 30;
    static final int GENERATIONS = 60;
    static Random rand = new Random(27);

    // Processing time: time[product][machine]
    static int[][] procTime = {
        { 4, 3, 2 },
        { 2, 5, 3 },
        { 3, 2, 4 },
        { 5, 3, 2 },
        { 2, 4, 3 }
    };

    // Computes flow-shop makespan for a given product sequence.
    static int makespan(int[] order) {
        int[] machineFree = new int[MACHINES];
        for (int idx = 0; idx < PRODUCTS; idx++) {
            int p = order[idx];
            int prevEnd = 0;
            for (int m = 0; m < MACHINES; m++) {
                int start = Math.max(machineFree[m], prevEnd);
                int end = start + procTime[p][m];
                machineFree[m] = end;
                prevEnd = end;
            }
        }
        return machineFree[MACHINES - 1];
    }

    static int[] randomOrder() {
        int[] o = new int[PRODUCTS];
        for (int i = 0; i < PRODUCTS; i++) o[i] = i;
        for (int i = PRODUCTS - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int t = o[i]; o[i] = o[j]; o[j] = t;
        }
        return o;
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][PRODUCTS];
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomOrder();

        int[] best = pop[0].clone();
        int bestSpan = makespan(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][PRODUCTS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] parent = (makespan(pop[a]) <= makespan(pop[b])) ? pop[a] : pop[b];
                int[] child = parent.clone();
                if (rand.nextDouble() < 0.4) {
                    int x = rand.nextInt(PRODUCTS), y = rand.nextInt(PRODUCTS);
                    int t = child[x]; child[x] = child[y]; child[y] = t;
                }
                next[i] = child;
                int span = makespan(child);
                if (span < bestSpan) { bestSpan = span; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Production Scheduling (Genetic Algorithm) ===");
        System.out.print("Optimal Product Sequence: ");
        for (int p : best) System.out.print("P" + (p + 1) + " ");
        System.out.println("\nMinimum Makespan: " + bestSpan + " units");
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 5 products, M = 3 machines.
 * 1. Best/Average/Worst Time Complexity: O(G * P * N * M)
 * 2. Space Complexity                  : O(P * N)
 * ============================================================================
 */
