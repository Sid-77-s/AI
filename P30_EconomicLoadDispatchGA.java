import java.util.Random;

/*
 * ============================================================================
 * AI Practical 30: Economic Load Dispatch using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   5 power generators with different capacities and operating costs.
 *   Meet electricity demand (300 MW) while minimizing total generation cost.
 * ============================================================================
 */

public class P30_EconomicLoadDispatchGA {

    static final int GENS = 5;
    static final double DEMAND = 300.0;
    static final int POP_SIZE = 40, GENERATIONS = 100;
    static Random rand = new Random(30);

    static double[] minCap = { 20, 30, 25, 40, 20 };
    static double[] maxCap = { 100, 120, 90, 130, 80 };
    static double[] costPerMW = { 12.0, 10.5, 14.0, 9.8, 13.0 };

    static double evaluateCost(double[] out) {
        double totalPower = 0, cost = 0;
        for (int i = 0; i < GENS; i++) {
            totalPower += out[i];
            cost += out[i] * costPerMW[i];
        }
        // Penalize deviation from required demand.
        cost += Math.abs(totalPower - DEMAND) * 100.0;
        return cost;
    }

    public static void main(String[] args) {
        double[][] pop = new double[POP_SIZE][GENS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int g = 0; g < GENS; g++) {
                pop[i][g] = minCap[g] + rand.nextDouble() * (maxCap[g] - minCap[g]);
            }
        }

        double[] best = pop[0].clone();
        double bestCost = evaluateCost(best);

        for (int gen = 1; gen <= GENERATIONS; gen++) {
            double[][] next = new double[POP_SIZE][GENS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                double[] p1 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                double[] p2 = (evaluateCost(pop[a]) <= evaluateCost(pop[b])) ? pop[a] : pop[b];

                double[] child = new double[GENS];
                for (int g = 0; g < GENS; g++) {
                    child[g] = 0.5 * (p1[g] + p2[g]);
                    if (rand.nextDouble() < 0.2) {
                        child[g] += (rand.nextDouble() - 0.5) * 20.0;
                    }
                    child[g] = Math.max(minCap[g], Math.min(maxCap[g], child[g]));
                }
                next[i] = child;
                double c = evaluateCost(child);
                if (c < bestCost) { bestCost = c; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Economic Load Dispatch (Genetic Algorithm) ===");
        double totalMW = 0, rawCost = 0;
        for (int g = 0; g < GENS; g++) {
            totalMW += best[g];
            rawCost += best[g] * costPerMW[g];
            System.out.printf("  Generator %d -> %.2f MW (Cost/MW: %.2f)%n", g + 1, best[g], costPerMW[g]);
        }
        System.out.printf("Total Generation: %.2f MW (Demand: %.2f MW) | Cost: %.2f%n", totalMW, DEMAND, rawCost);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 5 generators.
 * 1. Best/Average/Worst Time Complexity: O(G * P * N)
 * 2. Space Complexity                  : O(P * N)
 * ============================================================================
 */
