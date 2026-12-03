import java.util.Random;

/*
 * ============================================================================
 * AI Practical 26: Electric Vehicle Delivery Routing using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   10 electric vehicles deliver packages to 30 customers. Each EV has a
 *   limited battery capacity. Minimize total energy consumption.
 * ============================================================================
 */

public class P26_EVDeliveryGA {

    static final int EVS = 10;
    static final int CUSTOMERS = 30;
    static final int BATTERY_CAP = 100;
    static final int POP_SIZE = 40;
    static final int GENERATIONS = 100;
    static Random rand = new Random(26);

    static int[] energyCost = new int[CUSTOMERS];

    static double evaluateCost(int[] assign) {
        int[] load = new int[EVS];
        double total = 0;
        for (int c = 0; c < CUSTOMERS; c++) {
            int ev = assign[c];
            load[ev] += energyCost[c];
            total += energyCost[c];
        }
        // Penalize battery capacity violations.
        for (int e = 0; e < EVS; e++) {
            if (load[e] > BATTERY_CAP) total += (load[e] - BATTERY_CAP) * 50.0;
        }
        return total;
    }

    public static void main(String[] args) {
        for (int c = 0; c < CUSTOMERS; c++) energyCost[c] = 10 + rand.nextInt(15);

        int[][] pop = new int[POP_SIZE][CUSTOMERS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int c = 0; c < CUSTOMERS; c++) pop[i][c] = rand.nextInt(EVS);
        }

        int[] best = pop[0].clone();
        double bestCost = evaluateCost(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[][] next = new int[POP_SIZE][CUSTOMERS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];

                int pt = rand.nextInt(CUSTOMERS);
                int[] child = new int[CUSTOMERS];
                for (int c = 0; c < CUSTOMERS; c++) {
                    child[c] = (c < pt) ? p1[c] : p2[c];
                    if (rand.nextDouble() < 0.1) child[c] = rand.nextInt(EVS);
                }
                next[i] = child;
                double cost = evaluateCost(child);
                if (cost < bestCost) { bestCost = cost; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Electric Vehicle Fleet Routing (Genetic Algorithm) ===");
        int[] evLoad = new int[EVS];
        for (int c = 0; c < CUSTOMERS; c++) evLoad[best[c]] += energyCost[c];
        for (int e = 0; e < EVS; e++) {
            System.out.println("  EV " + (e + 1) + " -> Energy Used: " + evLoad[e] + " / " + BATTERY_CAP);
        }
        System.out.println("Total Fleet Energy Score: " + bestCost);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, C = 30 customers, E = 10 EVs.
 * 1. Best/Average/Worst Time Complexity: O(G * P * (C + E))
 * 2. Space Complexity                  : O(P * C)
 * ============================================================================
 */
